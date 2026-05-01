package com.example.predictpay.network;

import com.example.predictpay.model.ExpenseRequest;
import com.example.predictpay.model.ExpenseResponse;
import com.example.predictpay.model.PredictionResponse; // <--- IMPORT THIS

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ExpenseApi {

    // 1. Add Expense
    @POST("add_expense")
    Call<ExpenseResponse> addExpense(@Body ExpenseRequest request);

    // 2. Get Prediction
    @GET("predict_next_month/{monthIndex}")
    Call<PredictionResponse> getPrediction(@Path("monthIndex") int monthIndex);

    // 3. Get All Expense
    @GET("expenses")
    Call<List<Map<String, Object>>> getAllExpenses();

    // 4. Retrain AI
    @POST("retrain")
    Call<ExpenseResponse> retrainAI();

    // 5. Reset Data
    @POST("reset_data")
    Call<ExpenseResponse> resetData();
}