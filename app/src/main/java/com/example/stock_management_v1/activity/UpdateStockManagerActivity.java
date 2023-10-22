package com.example.stock_management_v1.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.databinding.ActivityUpdateStockManagerBinding;
import com.example.stock_management_v1.fragment.UpdateStockItemViewFragment;

public class UpdateStockManagerActivity extends AppCompatActivity {

    public static final String TAG = UpdateStockManagerActivity.class.getSimpleName();
    private ActivityUpdateStockManagerBinding activityBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activityBinding = DataBindingUtil
                .setContentView(this, R.layout.activity_update_stock_manager);
        setupManageItemsView(savedInstanceState);
    }

    private void setupManageItemsView(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            Log.d(TAG, "Transaction Started!");
            getSupportFragmentManager()
                    .beginTransaction()
                    .setReorderingAllowed(true)
                    .add(activityBinding.fragmentContainerView.getId(),
                            UpdateStockItemViewFragment.newInstance(),
                            "update_stocks_home_fragment")
                    .commit();
        } else {
            Log.d(TAG, "Transaction Continued!");
        }
    }

    public void updateStockManagerOnBackPressed(View view) {
        this.finish();
    }

    public void updateStockContentOnBackPressed(View view) {
        getSupportFragmentManager().popBackStack();
    }
}
