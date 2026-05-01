import os
import pandas as pd
import numpy as np
import joblib
import firebase_admin
from fastapi import FastAPI
from pydantic import BaseModel
from datetime import datetime
from sklearn.feature_extraction.text import CountVectorizer
from sklearn.naive_bayes import MultinomialNB
from sklearn.linear_model import LinearRegression
from firebase_admin import credentials, firestore

# --- CONFIGURATION ---
CRED_PATH = "serviceAccountKey.json"
MODEL_FILES = {
    "vectorizer": "vectorizer.pkl",
    "classifier": "expense_classifier.pkl",
    "forecaster": "expense_predictor.pkl"
}

# --- INITIALIZATION ---
app = FastAPI(title="PredictPay API", version="1.0")

if not firebase_admin._apps:
    cred = credentials.Certificate(CRED_PATH)
    firebase_admin.initialize_app(cred)

db = firestore.client()

# --- GLOBAL MODEL VARIABLES ---
nlp_model = None
vectorizer = None
forecaster = None


# --- HELPER FUNCTIONS ---

def create_baseline_model():
    """Creates a basic model so the API doesn't crash on first run."""
    global nlp_model, vectorizer

    dummy_X = ["food", "travel", "movie", "medicine", "bill"]
    dummy_y = ["Food", "Travel", "Entertainment", "Health", "Utilities"]

    vectorizer = CountVectorizer()
    X_vec = vectorizer.fit_transform(dummy_X)

    nlp_model = MultinomialNB()
    nlp_model.fit(X_vec, dummy_y)

    joblib.dump(vectorizer, MODEL_FILES["vectorizer"])
    joblib.dump(nlp_model, MODEL_FILES["classifier"])
    print("INFO: Baseline AI created and saved.")


def load_models():
    """Attempts to load ML models. Creates a fresh baseline if missing."""
    global nlp_model, vectorizer, forecaster

    # 1. Load NLP (Categorization) Models
    if os.path.exists(MODEL_FILES["classifier"]):
        try:
            nlp_model = joblib.load(MODEL_FILES["classifier"])
            vectorizer = joblib.load(MODEL_FILES["vectorizer"])
            print("INFO: Category Brain loaded successfully.")
        except Exception as e:
            print(f"WARNING: Brain corrupted ({e}). Rebuilding...")
            create_baseline_model()
    else:
        print("INFO: No AI found. Creating baseline models...")
        create_baseline_model()

    # 2. Load Forecaster (Prediction) Model
    if os.path.exists(MODEL_FILES["forecaster"]):
        try:
            forecaster = joblib.load(MODEL_FILES["forecaster"])
            print("INFO: Prediction Brain loaded successfully.")
        except Exception:
            print("WARNING: Forecaster corrupted. Will retrain on next update.")
            forecaster = None
    else:
        print("INFO: Forecaster model missing. (Predictions will match current month until trained)")


# Initial Load
load_models()


# --- DATA STRUCTURES ---

class ExpenseItem(BaseModel):
    amount: float
    description: str
    user_id: str
    category: str = "Auto"


# --- API ENDPOINTS ---

@app.get("/")
def home():
    return {"status": "online", "message": "PredictPay AI is ready."}


@app.post("/add_expense")
def add_expense(item: ExpenseItem):
    """Adds an expense to Firebase. Auto-categorizes if requested."""
    final_category = item.category

    # AI Auto-Detection Logic
    if item.category in ["Auto", "Auto-Detect"] and nlp_model:
        try:
            text_vector = vectorizer.transform([item.description])
            final_category = nlp_model.predict(text_vector)[0]
        except Exception as e:
            print(f"ERROR: Prediction failed: {e}")
            final_category = "Uncategorized"

    # Save to Database
    doc_data = {
        "amount": item.amount,
        "description": item.description,
        "category": final_category,
        "date": datetime.now(),
        "user_id": item.user_id
    }
    db.collection("expenses").add(doc_data)

    return {"status": "success", "category": final_category}


@app.get("/predict_next_month/{current_month_index}")
def predict_next_month(current_month_index: int):
    """Predicts next month's total spending using Linear Regression."""
    if forecaster is None:
        return {"predicted_amount": 0.0}

    try:
        # Predict for (Current Month + 1)
        next_month = [[current_month_index + 1]]
        prediction = forecaster.predict(next_month)[0]
        return {"predicted_amount": max(0, round(prediction, 2))}
    except Exception as e:
        print(f"ERROR: Forecasting failed: {e}")
        return {"predicted_amount": 0.0}


@app.get("/expenses")
def get_expenses():
    """Fetches all expenses (formatted for JSON)."""
    docs = db.collection("expenses").stream()
    # List comprehension for cleaner code
    return [{**doc.to_dict(), "date": str(doc.to_dict().get("date"))} for doc in docs]


@app.post("/retrain")
def retrain_ai():
    """Fetches all data, retrains NLP and Forecaster, and saves models."""
    global nlp_model, vectorizer, forecaster

    # 1. Fetch Data
    docs = db.collection("expenses").stream()
    data = []
    for doc in docs:
        d = doc.to_dict()
        if 'date' in d and hasattr(d['date'], 'timestamp'):
            d['date'] = d['date'].replace(tzinfo=None)
        data.append(d)

    if len(data) < 5:
        return {"status": "error", "message": "Insufficient data (need 5+ items)."}

    df = pd.DataFrame(data)

    # 2. Train NLP (Categorizer)
    try:
        new_vectorizer = CountVectorizer()
        X_vectors = new_vectorizer.fit_transform(df['description'])

        new_nlp_model = MultinomialNB()
        new_nlp_model.fit(X_vectors, df['category'])

        joblib.dump(new_vectorizer, MODEL_FILES["vectorizer"])
        joblib.dump(new_nlp_model, MODEL_FILES["classifier"])

        vectorizer = new_vectorizer
        nlp_model = new_nlp_model
    except Exception as e:
        return {"status": "error", "message": f"NLP Training failed: {str(e)}"}

    # 3. Train Forecaster (Linear Regression)
    try:
        df['date'] = pd.to_datetime(df['date'])
        df['month_index'] = df['date'].dt.month
        monthly_data = df.groupby('month_index')['amount'].sum().reset_index()

        if len(monthly_data) > 0:
            X = monthly_data['month_index'].values.reshape(-1, 1)
            y = monthly_data['amount'].values

            new_forecaster = LinearRegression()
            new_forecaster.fit(X, y)

            joblib.dump(new_forecaster, MODEL_FILES["forecaster"])
            forecaster = new_forecaster
    except Exception as e:
        print(f"WARNING: Forecast training skipped: {e}")

    return {"status": "success", "message": "AI successfully retrained."}


@app.post("/reset_data")
def reset_data():
    """Wipes all expense data from Firebase."""
    docs = db.collection("expenses").stream()
    count = 0
    for doc in docs:
        doc.reference.delete()
        count += 1
    return {"status": "success", "message": f"Deleted {count} records."}