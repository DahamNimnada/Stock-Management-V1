package com.example.stock_management_v1.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.databinding.ActivityItemManagerBinding;
import com.example.stock_management_v1.fragment.ManageItemsFragment;

public class ItemManagerActivity extends AppCompatActivity {

    private static final String TAG = ItemManagerActivity.class.getSimpleName();
    private ActivityItemManagerBinding itemManagerBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        itemManagerBinding = DataBindingUtil.setContentView(this, R.layout.activity_item_manager);
        setupManageItemsView(savedInstanceState);
    }

    private void setupManageItemsView(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            Log.d(TAG, "Transaction Started!");
            getSupportFragmentManager()
                    .beginTransaction()
                    .setReorderingAllowed(true)
                    .add(itemManagerBinding.fragmentContainerView.getId(),
                            ManageItemsFragment.newInstance(), "manage_items_fragment")
                    .commit();
        } else {
            Log.d(TAG, "Transaction Continued!");
        }
    }

    public void addNewItemOnBackButtonClick(View view) {
        getSupportFragmentManager().popBackStack();
    }
}
