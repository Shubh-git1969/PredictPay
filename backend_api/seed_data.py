import firebase_admin
from firebase_admin import credentials, firestore
from datetime import datetime

# 1. Login to Firebase
if not firebase_admin._apps:
    cred = credentials.Certificate("serviceAccountKey.json")
    firebase_admin.initialize_app(cred)

db = firestore.client()

# 2. THE MEGA LIST (60+ Common Indian Expenses)
common_expenses = [
    # --- FOOD ---
    {"description": "McDonalds Burger", "category": "Food"},
    {"description": "KFC Chicken Bucket", "category": "Food"},
    {"description": "Dominos Pizza", "category": "Food"},
    {"description": "Pizza Hut", "category": "Food"},
    {"description": "Subway Sandwich", "category": "Food"},
    {"description": "Starbucks Coffee", "category": "Food"},
    {"description": "Chai Tea Stall", "category": "Food"},
    {"description": "Vegetables Sabzi Market", "category": "Food"},
    {"description": "Groceries Rice Dal", "category": "Food"},
    {"description": "Milk and Bread", "category": "Food"},
    {"description": "Ice Cream Parlour", "category": "Food"},
    {"description": "Restaurant Dinner", "category": "Food"},
    {"description": "Zomato Order", "category": "Food"},
    {"description": "Swiggy Order", "category": "Food"},
    {"description": "Lays Chips and Coke", "category": "Food"},

    # --- TRAVEL ---
    {"description": "Uber Ride", "category": "Travel"},
    {"description": "Ola Cab", "category": "Travel"},
    {"description": "Rapido Bike Taxi", "category": "Travel"},
    {"description": "Petrol Pump Fuel", "category": "Travel"},
    {"description": "Diesel for Car", "category": "Travel"},
    {"description": "Bus Ticket", "category": "Travel"},
    {"description": "Metro Card Recharge", "category": "Travel"},
    {"description": "Train Ticket IRCTC", "category": "Travel"},
    {"description": "Flight Booking Indigo", "category": "Travel"},
    {"description": "Auto Rickshaw Fare", "category": "Travel"},
    {"description": "Toll Plaza Tax", "category": "Travel"},
    {"description": "Parking Fee", "category": "Travel"},

    # --- ENTERTAINMENT ---
    {"description": "Netflix Subscription", "category": "Entertainment"},
    {"description": "Amazon Prime Video", "category": "Entertainment"},
    {"description": "Disney Hotstar", "category": "Entertainment"},
    {"description": "Spotify Premium", "category": "Entertainment"},
    {"description": "YouTube Premium", "category": "Entertainment"},
    {"description": "Cinema Movie Ticket", "category": "Entertainment"},
    {"description": "PVR Cinemas", "category": "Entertainment"},
    {"description": "BookMyShow Ticket", "category": "Entertainment"},
    {"description": "Video Game Steam", "category": "Entertainment"},
    {"description": "PlayStation Game", "category": "Entertainment"},
    {"description": "Concert Ticket", "category": "Entertainment"},
    {"description": "Pub and Bar", "category": "Entertainment"},

    # --- HEALTH ---
    {"description": "Doctor Consultation Fee", "category": "Health"},
    {"description": "Dentist Checkup", "category": "Health"},
    {"description": "Pharmacy Medicine", "category": "Health"},
    {"description": "Paracetamol and Antibiotics", "category": "Health"},
    {"description": "Blood Test Lab", "category": "Health"},
    {"description": "Apollo Pharmacy", "category": "Health"},
    {"description": "Gym Membership", "category": "Health"},
    {"description": "Protein Powder", "category": "Health"},
    {"description": "Yoga Class", "category": "Health"},
    {"description": "Hospital Bill", "category": "Health"},

    # --- UTILITIES ---
    {"description": "Electricity Bill", "category": "Utilities"},
    {"description": "Water Bill", "category": "Utilities"},
    {"description": "House Rent", "category": "Utilities"},
    {"description": "Maintenance Charge", "category": "Utilities"},
    {"description": "Mobile Recharge Jio", "category": "Utilities"},
    {"description": "Airtel Postpaid Bill", "category": "Utilities"},
    {"description": "Internet Wifi Bill", "category": "Utilities"},
    {"description": "Gas Cylinder Booking", "category": "Utilities"},
    {"description": "Maid Salary", "category": "Utilities"},
    {"description": "Newspaper Bill", "category": "Utilities"}
]

print(f"Uploading {len(common_expenses)} items to Firebase...")

# 3. Upload Loop
for item in common_expenses:
    doc_data = {
        "amount": 0.0,
        "description": item["description"],
        "category": item["category"],
        "date": datetime.now(),
        "user_id": "system_seed"
    }
    db.collection("expenses").add(doc_data)

print("✅ MEGA Data Injection Complete!")
print("👉 NOW: Restart Server & Click 'Retrain AI' in the App.")