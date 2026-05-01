package com.example.predictpay.model;

import com.google.gson.annotations.SerializedName;

public class PredictionResponse {
    @SerializedName("predicted_amount")
    private float predictedAmount;

    public float getPredictedAmount() {
        return predictedAmount;
    }
}