package com.example.stock_management_v1;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;

import com.example.stock_management_v1.activity.ItemManagerActivity;
import com.example.stock_management_v1.activity.SettingsActivity;
import com.example.stock_management_v1.activity.StockSummaryActivity;
import com.example.stock_management_v1.activity.UpdateStockManagerActivity;
import com.example.stock_management_v1.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    final private int REQUEST_CODE_ASK_PERMISSIONS = 10;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding activityMainBinding =
                DataBindingUtil.setContentView(this, R.layout.activity_main);
        activityMainBinding.newItemViewButton.setOnClickListener(v -> startAddNewActivity());
        activityMainBinding.checkStockViewButton.
                setOnClickListener(v -> startViewStockSummaryActivity());
        activityMainBinding.backup.setOnClickListener(v -> startSettingsActivity());
        activityMainBinding.updateStockViewButton.setOnClickListener(v ->
                startUpdateStockActivity());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CODE_ASK_PERMISSIONS) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.i("TAG", "Permissions granted successfully!");

            } else {
                Log.i("TAG", "Permissions were not granted.");
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void startAddNewActivity (){
        Intent intent = new Intent(this, ItemManagerActivity.class);
        this.startActivity(intent);
    }

    private void startUpdateStockActivity (){
        Intent intent = new Intent(this, UpdateStockManagerActivity.class);
        this.startActivity(intent);
    }

    private void startSettingsActivity (){
        Intent intent = new Intent(this, SettingsActivity.class);
        this.startActivity(intent);
    }

    private void startViewStockSummaryActivity (){
        Intent intent = new Intent(this, StockSummaryActivity.class);
        this.startActivity(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_CODE_ASK_PERMISSIONS);
            }
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_CODE_ASK_PERMISSIONS);
        }
    }
}