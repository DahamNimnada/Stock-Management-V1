package com.example.stock_management_v1.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.databinding.ActivityStockSummaryBinding;
import com.example.stock_management_v1.fragment.ViewStockSummaryStockItemFragment;

public class StockSummaryActivity extends AppCompatActivity {

    private static final String TAG = StockSummaryActivity.class.getSimpleName();
    private ActivityStockSummaryBinding activityBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activityBinding = DataBindingUtil.setContentView(this, R.layout.activity_stock_summary);
        setupManageItemsView(savedInstanceState);
    }

    private void setupManageItemsView(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            Log.d(TAG, "Transaction Started!");
            getSupportFragmentManager()
                    .beginTransaction()
                    .setReorderingAllowed(true)
                    .add(activityBinding.fragmentContainerView.getId(),
                            ViewStockSummaryStockItemFragment.newInstance(),
                            "view_stock_summary_home_fragment")
                    .commit();
        } else {
            Log.d(TAG, "Transaction Continued!");
        }
    }

    public void updateStockManagerOnBackPressed(View view) {
        this.finish();
    }

    public void OnBackPressed(View view) {
        getSupportFragmentManager().popBackStack();
    }
}
