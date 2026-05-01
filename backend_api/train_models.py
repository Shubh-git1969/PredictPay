import pandas as pd
from sklearn.feature_extraction.text import CountVectorizer
from sklearn.naive_bayes import MultinomialNB
from sklearn.linear_model import LinearRegression
import joblib

# --- PART 1: NLP Model (Categorization) ---
print("Training NLP Model...")

# 1. Dummy Training Data (Text -> Category)
nlp_data = [
    ("uber trip to college", "Travel"),
    ("rapido ride home", "Travel"),
    ("zomato burger order", "Food"),
    ("dominos pizza", "Food"),
    ("starbucks coffee", "Food"),
    ("electricity bill payment", "Bills"),
    ("jio mobile recharge", "Bills"),
    ("house rent for march", "Rent"),
    ("monthly house rent", "Rent"),
    ("movie tickets inox", "Entertainment"),
    ("netflix subscription", "Entertainment"),
    ("grocery shopping mart", "Food"),
    ("indigo flight ticket", "Travel")
]
df_nlp = pd.DataFrame(nlp_data, columns=['text', 'category'])

# 2. Convert Text to Numbers (Vectorization)
vectorizer = CountVectorizer(stop_words='english')
X_nlp = vectorizer.fit_transform(df_nlp['text'])
y_nlp = df_nlp['category']

# 3. Train the Classifier
nlp_model = MultinomialNB()
nlp_model.fit(X_nlp, y_nlp)

# --- PART 2: Regression Model (Expense Prediction) ---
print("Training Prediction Model...")

# 1. Dummy Data (Month Index -> Total Expense)
# Month 1 = 5000, Month 2 = 5200, etc.
reg_data = {
    'month_index': [1, 2, 3, 4, 5, 6],
    'total_expense': [5000, 5200, 5800, 6000, 6500, 7000]
}
df_reg = pd.DataFrame(reg_data)

X_reg = df_reg[['month_index']]
y_reg = df_reg['total_expense']

# 2. Train the Regressor
reg_model = LinearRegression()
reg_model.fit(X_reg, y_reg)

# --- PART 3: Save the Models ---
joblib.dump(nlp_model, 'expense_classifier.pkl')
joblib.dump(vectorizer, 'vectorizer.pkl')
joblib.dump(reg_model, 'expense_predictor.pkl')

print("Success! Models have been trained and saved as .pkl files.")