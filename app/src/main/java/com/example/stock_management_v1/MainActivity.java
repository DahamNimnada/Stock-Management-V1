package com.example.stock_management_v1;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.stock_management_v1.activity.ItemManagerActivity;
import com.example.stock_management_v1.activity.SettingsActivity;
import com.example.stock_management_v1.activity.StockSummaryActivity;
import com.example.stock_management_v1.activity.UpdateStockManagerActivity;
import com.example.stock_management_v1.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding activityMainBinding =
                DataBindingUtil.setContentView(this, R.layout.activity_main);
        activityMainBinding.newItemViewButton.setOnClickListener(v -> startAddNewActivity());
        activityMainBinding.updateStockViewButton.setOnClickListener(v -> startUpdateStockActivity());
        activityMainBinding.checkStockViewButton.setOnLongClickListener(view -> {
            startSettingsActivity();
            return true;
        });
        activityMainBinding.checkStockViewButton.
                setOnClickListener(v -> startViewStockSummaryActivity());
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
}