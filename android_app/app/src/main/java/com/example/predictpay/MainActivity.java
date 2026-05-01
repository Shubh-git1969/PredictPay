package com.example.predictpay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.predictpay.model.ExpenseRequest;
import com.example.predictpay.model.ExpenseResponse;
import com.example.predictpay.network.ExpenseApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private EditText etAmount, etDescription;
    private Spinner spinnerCategory;
    private TextView tvStatus;
    private DatabaseHelper db;
    private ExpenseApi expenseApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        // 1. Initialize Retrofit

                Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.1.2:8000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        expenseApi = retrofit.create(ExpenseApi.class);

        // 2. Link Views
        etAmount = findViewById(R.id.etAmount);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvStatus = findViewById(R.id.tvStatus);

        Button btnSave = findViewById(R.id.btnSaveExpense);
        Button btnDashboard = findViewById(R.id.btnViewDashboard);
        Button btnReset = findViewById(R.id.btnReset);

        // 3. Setup Category Spinner (Added "Auto" for AI detection)
        String[] categories = {"Auto", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // 4. SAVE BUTTON LOGIC
        btnSave.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();

            if (amountStr.isEmpty() || desc.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter both amount and description.", Toast.LENGTH_SHORT).show();
                return;
            }

            float amount;
            try {
                amount = Float.parseFloat(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity.this, "Invalid amount number.", Toast.LENGTH_SHORT).show();
                return;
            }

            tvStatus.setText("Status: Connecting to AI...");

            // Create Request for FastAPI
            ExpenseRequest request = new ExpenseRequest(amount, desc, "user_shubham", category);

            expenseApi.addExpense(request).enqueue(new Callback<ExpenseResponse>() {
                @Override
                public void onResponse(Call<ExpenseResponse> call, Response<ExpenseResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String finalCategory = response.body().getCategory();

                        // Save the AI-approved category to local SQLite
                        boolean isInserted = db.addExpense(amount, desc, finalCategory);

                        if (isInserted) {
                            tvStatus.setText("Status: AI categorized as " + finalCategory);
                            etAmount.setText("");
                            etDescription.setText("");
                            Toast.makeText(MainActivity.this, "Saved to " + finalCategory, Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        tvStatus.setText("Status: Server Error. Saving locally.");
                        saveLocallyFallback(amount, desc, category);
                    }
                }

                @Override
                public void onFailure(Call<ExpenseResponse> call, Throwable t) {
                    tvStatus.setText("Error: " + t.getMessage());
                    saveLocallyFallback(amount, desc, category);
                }
            });
        });

        // 5. DASHBOARD BUTTON
        btnDashboard.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, DashboardActivity.class));
        });

        // 6. RESET BUTTON
        btnReset.setOnClickListener(v -> {
            db.clearAllExpenses();
            expenseApi.resetData().enqueue(new Callback<ExpenseResponse>() {
                @Override
                public void onResponse(Call<ExpenseResponse> call, Response<ExpenseResponse> response) {
                    Toast.makeText(MainActivity.this, "Local & Cloud Data Cleared!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(Call<ExpenseResponse> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Local cleared, but Server was unreachable.", Toast.LENGTH_SHORT).show();
                }
            });
            tvStatus.setText("Status: Data Reset");
        });
    }

    // Helper to handle saving when the server is down
    private void saveLocallyFallback(float amount, String desc, String category) {
        String finalCat = category.equals("Auto") ? "Other" : category;
        db.addExpense(amount, desc, finalCat);
        etAmount.setText("");
        etDescription.setText("");
        Toast.makeText(this, "Saved Offline", Toast.LENGTH_SHORT).show();
    }
}