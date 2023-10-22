package com.example.stock_management_v1.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = SettingsActivity.class.getSimpleName();
    private DaoViewModel daoViewModel;
    private List<StockItem> allStockItemData;
    private List<ProductItem> allProductItemData;
    private List<StockRecord> allStockRecordData;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySettingsViewBinding activityBinding =
                DataBindingUtil.setContentView(this, R.layout.activity_settings_view);
        daoViewModel = new ViewModelProvider(this).get(DaoViewModel.class);
        databaseReference = FirebaseDatabase
                .getInstance()
                .getReference()
                .child("StockManagementBackup");
        getAllDatabaseData();

        activityBinding.backupStorageButton.setOnClickListener(v -> backupData());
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
        Log.d(TAG, getDataBackup().toString());
        databaseReference.setValue(getDataBackup()).addOnSuccessListener(onSuccess ->
                Toast.makeText(SettingsActivity.this, "Data backup was successful",
                Toast.LENGTH_SHORT).show()).addOnFailureListener(e ->
                Log.d(TAG, "failed to backup data : " + e.getMessage()))
                .addOnCanceledListener(() -> Log.d(TAG, "failed to backup data : "));
    }

    private BackupDatabase getDataBackup (){
        return new BackupDatabase(allStockItemData, allProductItemData, allStockRecordData);
    }
}
