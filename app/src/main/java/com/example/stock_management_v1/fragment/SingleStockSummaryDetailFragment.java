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
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.adapter.SingleStockSummaryDetailVariantsAdapter;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentSingleStockSummaryDetailBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.ArrayList;
import java.util.List;

public class SingleStockSummaryDetailFragment extends Fragment {

    private static final String TAG = SingleStockSummaryDetailFragment.class.getSimpleName();
    private SingleStockSummaryDetailVariantsAdapter adapter;
    private FragmentSingleStockSummaryDetailBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private int selectedStockItemId;
    private StockItem stockItem;
    private ProductItem productItem;

    public static SingleStockSummaryDetailFragment newInstance() {
        return new SingleStockSummaryDetailFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_single_stock_summary_detail, container, false);
        if (getArguments() != null) {
            selectedStockItemId = getArguments().getInt("STOCK_ITEM_ID", 0);
        }
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        daoViewModel.getStockItemsBasedOnId(selectedStockItemId).
                observe(getViewLifecycleOwner(), this::onStockItemDataReceived);
    }

    private void onStockItemDataReceived (List<StockItem> stockItem){
        if (!stockItem.isEmpty()) {
            this.stockItem = stockItem.get(0);
            daoViewModel.getProductItemBasedOnCategoryId(selectedStockItemId).
                    observe(getViewLifecycleOwner(), this::onStockProductListReceived);
        } else {
            Log.d(TAG, "onStockItemDataReceived:" +
                    " No stock item found related to this id " + selectedStockItemId);
        }
    }

    private void onStockProductListReceived (List<ProductItem> productItems){
        if (!productItems.isEmpty()) {
            this.productItem = productItems.get(0);
            daoViewModel.getStockRecordsBasedOnCategoryId(selectedStockItemId)
                    .observe(getViewLifecycleOwner(), this ::onUIUpdateReceived);
        } else {
            Log.d(TAG, "onStockProductListReceived:" +
                    " No products found for stock id " + selectedStockItemId);
        }
    }

    private void onUIUpdateReceived (List<StockRecord> stockRecords){
        Log.d(TAG, "UI Update Received");
        if (adapter != null) {
            Log.d(TAG, "Adapter Resumed");
            onAdapterResumed();
        } else {
            initializeStockItemsAdapter(stockRecords);
        }
    }

    private void initializeStockItemsAdapter (List<StockRecord> stockRecords){
        Log.d(TAG, "Adapter Created");
        adapter = new SingleStockSummaryDetailVariantsAdapter(productItem.getProductItemTypes(), stockRecords);
        fragmentBinding.stockItemVariantsRecyclerView.
                setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        fragmentBinding.stockItemVariantsRecyclerView.setAdapter(adapter);
        adapter.submitList(getVariantsList());
    }

    private void onAdapterResumed (){
        fragmentBinding.stockItemVariantsRecyclerView.
                setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        fragmentBinding.stockItemVariantsRecyclerView.setAdapter(adapter);
        adapter.submitList(getVariantsList());
    }

    private List<String> getVariantsList (){
        if (stockItem.isVariantsAvailable()) {
            return stockItem.getVariants();
        } else {
            List<String> list = new ArrayList<>();
            list.add("BASE");
            return list;
        }
    }
}

