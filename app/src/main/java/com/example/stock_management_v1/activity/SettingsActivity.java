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

    private void backupData (){
        showProgressBar();
        Log.d(TAG, getDataBackup().toString());
        databaseReference.setValue(getDataBackup()).addOnSuccessListener(onSuccess -> {
            hideProgressBar();
            Toast.makeText(SettingsActivity.this,
                    "Data backup was successful", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            hideProgressBar();
            Log.d(TAG, "failed to backup data : " + e.getMessage());
        }).addOnCanceledListener(() -> {
            hideProgressBar();
            Log.d(TAG, "failed to backup data : ");
        });
    }

    private BackupDatabase getDataBackup (){
        return new BackupDatabase(allStockItemData, allProductItemData, allStockRecordData);
    }

    private void restoreData (){
        showProgressBar();
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    BackupDatabase backupDatabase = snapshot.getValue(BackupDatabase.class);
                    if (backupDatabase != null) {
                        updateStockRecord(backupDatabase);
                        Log.d(TAG, "onDataChange: " + backupDatabase.getAllStockRecordData().size());
                    } else {
                        hideProgressBar();
                        Log.d(TAG, "onDataChange: Null Data");
                    }
                } else {
                    hideProgressBar();
                    Log.d(TAG, "onDataChange: Data doesn't exist !!!");
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d(TAG, "onCancelled: Failed to retrieve data !!!!");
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
