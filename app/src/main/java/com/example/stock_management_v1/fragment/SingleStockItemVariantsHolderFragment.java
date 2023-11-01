package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.adapter.SingleStockItemVariantHolderAdapter;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentSingleStockItemSummaryVariantsHolderBinding;

import java.util.List;

public class SingleStockItemVariantsHolderFragment extends Fragment {

    private static final String TAG = SingleStockItemVariantsHolderFragment.class.getSimpleName();
    private List<String> stockVariantLists;
    private List<String> products;
    private List<StockRecord> stockRecords;
    private FragmentSingleStockItemSummaryVariantsHolderBinding fragmentBinding;
    private SingleStockItemVariantHolderAdapter adapter;

    public static SingleStockItemVariantsHolderFragment newInstance() {
        return new SingleStockItemVariantsHolderFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_single_stock_item_summary_variants_holder, container, false);
        if (getArguments() != null) {
            stockVariantLists = getArguments().getStringArrayList("VARIANTS.LIST");
            products = getArguments().getStringArrayList("PRODUCT.LIST");
            stockRecords = getArguments().getParcelableArrayList("STOCK.RECORDS");
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        onUIUpdateReceived();
    }

    private void onUIUpdateReceived (){
        Log.d(TAG, "UI Update Received");
        if (adapter != null) {
            Log.d(TAG, "Adapter Resumed");
            onAdapterResumed();
        } else {
            initializeStockItemsAdapter();
        }
    }

    private void initializeStockItemsAdapter (){
        Log.d(TAG, "Adapter Created");
        adapter = new SingleStockItemVariantHolderAdapter(products, stockRecords,
                requireActivity(), stockVariantLists);
        fragmentBinding.singleStockItemVariantsHolder.setAdapter(adapter);
    }

    private void onAdapterResumed (){
        fragmentBinding.singleStockItemVariantsHolder.setAdapter(adapter);
    }
}
