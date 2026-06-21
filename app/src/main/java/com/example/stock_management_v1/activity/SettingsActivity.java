package com.example.stock_management_v1.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.BackupDatabase;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.ActivitySettingsViewBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = SettingsActivity.class.getSimpleName();
    private DaoViewModel daoViewModel;
    private List<StockItem> allStockItemData;
    private List<ProductItem> allProductItemData;
    private List<StockRecord> allStockRecordData;
    private DatabaseReference databaseReference;
    private ActivitySettingsViewBinding activityBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activityBinding =
                DataBindingUtil.setContentView(this, R.layout.activity_settings_view);
        daoViewModel = new ViewModelProvider(this).get(DaoViewModel.class);

        try {
            // Enable Firebase Database logging to see connection issues in logcat
            FirebaseDatabase.getInstance().setLogLevel(com.google.firebase.database.Logger.Level.DEBUG);
        } catch (com.google.firebase.database.DatabaseException e) {
            Log.d(TAG, "Firebase log level already set or error: " + e.getMessage());
        }

        databaseReference = FirebaseDatabase
                .getInstance()
                .getReference()
                .child("StockManagementBackup");
        getAllDatabaseData();

        activityBinding.backupStorageButton.setOnClickListener(v -> backupData());
        activityBinding.restoreDataButton.setOnClickListener(v -> restoreData());
    }

    private void getAllDatabaseData (){
        daoViewModel.getStockItemList().observe(this, stockItems ->
                this.allStockItemData = stockItems);
        daoViewModel.getAllProductItems().observe(this, productItems ->
                this.allProductItemData = productItems);
        daoViewModel.getAllStockRecords().observe(this, stockRecords ->
                this.allStockRecordData = stockRecords);
    }

    private boolean isNetworkAvailable() {
        android.net.ConnectivityManager connectivityManager =
                (android.net.ConnectivityManager) getSystemService(android.content.Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            android.net.Network network = connectivityManager.getActiveNetwork();
            if (network != null) {
                android.net.NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
                return capabilities != null && (
                        capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)
                );
            }
        }
        return false;
    }

    private void backupData (){
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection. Please check your network.", Toast.LENGTH_LONG).show();
            return;
        }
        if (allStockItemData == null || allProductItemData == null || allStockRecordData == null) {
            Toast.makeText(this, "Local database is loading, please try again.", Toast.LENGTH_SHORT).show();
            getAllDatabaseData();
            return;
        }

        showProgressBar();
        Log.d(TAG, "backupData: Starting data backup...");
        Log.d(TAG, "backupData: " + getDataBackup().toString());
        databaseReference.setValue(getDataBackup()).addOnSuccessListener(onSuccess -> {
            hideProgressBar();
            Toast.makeText(SettingsActivity.this,
                    "Data backup was successful", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            hideProgressBar();
            Log.e(TAG, "failed to backup data: " + e.getMessage(), e);
            Toast.makeText(SettingsActivity.this, "Backup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }).addOnCanceledListener(() -> {
            hideProgressBar();
            Log.w(TAG, "failed to backup data: canceled");
            Toast.makeText(SettingsActivity.this, "Backup canceled", Toast.LENGTH_SHORT).show();
        });
    }

    private BackupDatabase getDataBackup (){
        return new BackupDatabase(allStockItemData, allProductItemData, allStockRecordData);
    }

    private void restoreData (){
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection. Please check your network.", Toast.LENGTH_LONG).show();
            return;
        }
        if (allStockItemData == null || allProductItemData == null || allStockRecordData == null) {
            Toast.makeText(this, "Loading local database, please try again in a moment.", Toast.LENGTH_SHORT).show();
            getAllDatabaseData();
            return;
        }

        showProgressBar();
        Log.d(TAG, "restoreData: Initializing Firebase listener...");

        // Use addListenerForSingleValueEvent to run it once
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "onDataChange: Data received from Firebase.");
                if (snapshot.exists()) {
                    BackupDatabase backupDatabase = snapshot.getValue(BackupDatabase.class);
                    if (backupDatabase != null) {
                        Log.d(TAG, "onDataChange: backupDatabase parsing succeeded.");
                        updateStockRecord(backupDatabase);
                        Toast.makeText(SettingsActivity.this, "Data restored successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        hideProgressBar();
                        Log.d(TAG, "onDataChange: Null backupDatabase object parsed.");
                        Toast.makeText(SettingsActivity.this, "Failed to parse restored data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    hideProgressBar();
                    Log.d(TAG, "onDataChange: Data doesn't exist on Firebase !!!");
                    Toast.makeText(SettingsActivity.this, "No backup data found on Firebase.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                hideProgressBar();
                Log.e(TAG, "onCancelled: Failed to retrieve data from Firebase: " + error.getMessage() + ", Details: " + error.getDetails());
                Toast.makeText(SettingsActivity.this, "Firebase error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateStockRecord (BackupDatabase backupDatabase){
        updateStockItem(backupDatabase);
    }

    private void updateStockItem (BackupDatabase backupDatabase){
        for (StockItem stockItem : backupDatabase.getAllStockItemData()) {
            if (allStockItemData.stream().anyMatch(item -> stockItem.getId() == item.getId())) {
                daoViewModel.updateStockItem(stockItem);
            } else {
                daoViewModel.insertStockItem(stockItem);
            }
        }
        updateProducts(backupDatabase);
    }

    private void updateProducts (BackupDatabase backupDatabase){
        for (ProductItem productItem : backupDatabase.getAllProductItemData()) {
            if (allProductItemData.stream().anyMatch(item -> productItem.getId() == item.getId())) {
                daoViewModel.updateProductItem(productItem);
            } else {
                daoViewModel.insertProductItem(productItem);
            }
        }
        updateStocks(backupDatabase);
    }

    private void updateStocks (BackupDatabase backupDatabase){
        for (StockRecord stockRecord : backupDatabase.getAllStockRecordData()) {
            if (allStockRecordData.stream().anyMatch(item -> stockRecord.getId() == item.getId())) {
                daoViewModel.updateStockRecord(stockRecord);
            } else {
                daoViewModel.insertStockRecord(stockRecord);
            }
        }
        hideProgressBar();
    }

    public void OnBackPressed(View view) {
        this.finish();
    }

    private void showProgressBar (){
        activityBinding.operationsLayout.setVisibility(View.GONE);
        activityBinding.progressBar.setVisibility(View.VISIBLE);
    }

    private void hideProgressBar (){
        activityBinding.progressBar.setVisibility(View.GONE);
        activityBinding.operationsLayout.setVisibility(View.VISIBLE);
    }
}