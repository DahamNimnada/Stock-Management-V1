package com.example.stock_management_v1;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.stock_management_v1.activity.ItemManagerActivity;
import com.example.stock_management_v1.activity.SettingsActivity;
import com.example.stock_management_v1.activity.StockSummaryActivity;
import com.example.stock_management_v1.activity.UpdateStockManagerActivity;
import com.example.stock_management_v1.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    final private int REQUEST_CODE_ASK_PERMISSIONS = 123;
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
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission Granted
                Intent intent = new Intent(this, UpdateStockManagerActivity.class);
                this.startActivity(intent);
            } else {
                // Permission Denied
                Toast.makeText(MainActivity.this,
                                "WRITE_CONTACTS Denied", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void startAddNewActivity (){
        Intent intent = new Intent(this, ItemManagerActivity.class);
        this.startActivity(intent);
    }

    private void startUpdateStockActivity (){
        int hasWritePermission =
                checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (hasWritePermission != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_CODE_ASK_PERMISSIONS);
            return;
        }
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
}