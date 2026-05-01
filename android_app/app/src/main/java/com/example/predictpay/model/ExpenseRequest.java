package com.example.predictpay.model;

public class ExpenseRequest {
    private float amount;
    private String description;
    private String user_id;
    private String category;


    public ExpenseRequest(float amount, String description, String user_id, String category) {
        this.amount = amount;
        this.description = description;
        this.user_id = user_id;
        this.category = category;
    }


    public float getAmount() { return amount; }
    public void setAmount(float amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
