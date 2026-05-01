package com.example.predictpay;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private PieChart pieChart;
    private TextView tvPrediction;
    private DatabaseHelper db;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageView imgMenu;
    private ImageView imgProfile;
    private ImageView imgMenuSmall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = new DatabaseHelper(this);

        pieChart = findViewById(R.id.pieChart);
        tvPrediction = findViewById(R.id.tvPrediction);
        Button btnBack = findViewById(R.id.btnBack);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        imgMenu = findViewById(R.id.imgMenu);
        imgMenuSmall = findViewById(R.id.imgMenu);

        imgMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);
        TextView txtName = headerView.findViewById(R.id.txt_username);
        TextView txtEmail = headerView.findViewById(R.id.txt_email);
        imgProfile = headerView.findViewById(R.id.img_profile);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            txtEmail.setText(user.getEmail());
            txtName.setText(user.getDisplayName() != null ? user.getDisplayName() : "User");
            if (user.getPhotoUrl() != null) {
                Glide.with(this).load(user.getPhotoUrl()).circleCrop().into(imgProfile);
                Glide.with(this).load(user.getPhotoUrl()).circleCrop().into(imgMenuSmall);
            }
        }

        ImageView imgEditName = headerView.findViewById(R.id.img_edit_name);
        imgEditName.setOnClickListener(v -> {
            final EditText input = new EditText(DashboardActivity.this);
            input.setHint("Enter your name");

            new AlertDialog.Builder(DashboardActivity.this)
                    .setTitle("Update Name")
                    .setView(input)
                    .setPositiveButton("Save", (dialog, which) -> {
                        String newName = input.getText().toString().trim();
                        if (!newName.isEmpty()) {
                            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                            if (currentUser != null) {
                                UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                        .setDisplayName(newName)
                                        .build();

                                currentUser.updateProfile(profileUpdates)
                                        .addOnCompleteListener(task -> {
                                            if (task.isSuccessful()) {
                                                txtName.setText(newName);
                                                Toast.makeText(DashboardActivity.this, "Name Updated!", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnBack.setOnClickListener(v -> finish());

        loadChartData();
        calculatePrediction();
    }

    private void calculatePrediction() {
        Calendar calendar = Calendar.getInstance();
        int dayPassed = calendar.get(Calendar.DAY_OF_MONTH);
        int totalDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        if (dayPassed == 0) dayPassed = 1;

        double currentFixedSpent = db.getFixedSpentThisMonth();
        double lastMonthFixedSpent = db.getLastMonthFixedSpent();
        double variableSpent = db.getVariableSpentThisMonth();

        double expectedFixed = Math.max(currentFixedSpent, lastMonthFixedSpent);

        double predictedVariable = (variableSpent / dayPassed) * totalDays;
        double predictedAmount = expectedFixed + predictedVariable;

        if (currentFixedSpent == 0 && variableSpent == 0 && lastMonthFixedSpent == 0) {
            tvPrediction.setText("Add expenses to predict");
            tvPrediction.setTextSize(18f);
            tvPrediction.setTextColor(Color.LTGRAY);
        } else {
            tvPrediction.setText(String.format("₹ %.2f", predictedAmount));
            tvPrediction.setTextSize(28f);
            tvPrediction.setTextColor(Color.WHITE);
        }
    }

    private void loadChartData() {
        Map<String, Float> categoryTotals = db.getCategoryTotals();

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> entry : categoryTotals.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        if (entries.isEmpty()) {
            pieChart.setNoDataText("Add your first expense to see your chart");
            pieChart.setNoDataTextColor(Color.LTGRAY);
            pieChart.setCenterText("No Data");
            pieChart.setData(null);
            pieChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Expenses");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(16f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Spending");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.nav_logout) {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}