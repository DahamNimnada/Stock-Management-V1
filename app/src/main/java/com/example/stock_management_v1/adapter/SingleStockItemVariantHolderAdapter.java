package com.example.stock_management_v1.adapter;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.activity.StockSummaryActivity;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.fragment.SingleStockVariantSalesDetailsViewFragment;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SingleStockItemVariantHolderAdapter extends BaseAdapter {

    private static final String TAG = SingleStockItemVariantHolderAdapter.class.getSimpleName();
    private final List<String> products;
    private final List<StockRecord> stockRecords;
    private final Activity activity;
    private final List<String> variants;
    private LayoutInflater layoutInflater;

    public SingleStockItemVariantHolderAdapter(List<String> products, List<StockRecord> stockRecords, Activity activity, List<String> variants) {
        this.products = products;
        this.stockRecords = stockRecords;
        this.activity = activity;
        this.variants = variants;
    }

    @Override
    public int getCount() {
        return variants.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        if (layoutInflater == null)
            layoutInflater = (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (view == null)
            view = layoutInflater.inflate(R.layout.single_stock_summary_detail_list_item, null);

        TextView variantNameText = view.findViewById(R.id.stockItemVariantNameText);
        RecyclerView productSummaryRecycler =
                view.findViewById(R.id.stockProductsSummaryRecyclerView);
        LinearLayout viewSalesButton = view.findViewById(R.id.viewSalesButton);

        String stockVariantItem = variants.get(i);
        variantNameText.setText(stockVariantItem);

        List<StockRecord> variantBasedStockRecords = getStockRecordsBasedOnVariant(stockVariantItem);
        List<String> getAvailableProducts = getAvailableProducts(variantBasedStockRecords);

        if (!variantBasedStockRecords.isEmpty() && !getAvailableProducts.isEmpty()) {
            initializeAdapter(getAvailableProducts, variantBasedStockRecords, productSummaryRecycler);
            viewSalesButton.setVisibility(View.VISIBLE);
        } else {
            getAvailableProducts.add("##EMPTY_PRODUCT##");
            initializeAdapter(getAvailableProducts, variantBasedStockRecords, productSummaryRecycler);
            viewSalesButton.setVisibility(View.GONE);
        }

        viewSalesButton.setOnClickListener(v ->
                openProfitSelectionDialog(variantBasedStockRecords, getAvailableProducts));

        Log.d(TAG, variantBasedStockRecords.toString());
        Log.d(TAG, getAvailableProducts.toString());

        return view;
    }

    private void initializeAdapter(List<String> products,
                                   List<StockRecord> stockRecords,
                                   RecyclerView productItemSummaryRecyclerView) {
        Log.d(TAG, "Adapter Created");
        SingleStockItemProductItemListAdapter adapter;
        adapter = new SingleStockItemProductItemListAdapter(stockRecords);
        productItemSummaryRecyclerView.
                setLayoutManager(new GridLayoutManager(activity, 2));
        productItemSummaryRecyclerView.setAdapter(adapter);
        productItemSummaryRecyclerView.setNestedScrollingEnabled(false);
        adapter.submitList(products);
    }

    private List<StockRecord> getStockRecordsBasedOnVariant (String variant){
        if (variants.size() != 1) {
            return stockRecords.stream().filter(stockRecord ->
                    stockRecord.getItemVariant().equals(variant)).collect(Collectors.toList());
        } else {
            return stockRecords;
        }
    }

    private List<String> getAvailableProducts (List<StockRecord> stockRecords){
        return products.stream().filter(product -> stockRecords.stream().
                        anyMatch(stockRecord -> stockRecord.getItemType().equals(product)))
                .collect(Collectors.toList());
    }

    private void startSalesView (List<StockRecord> stockRecords, List<String> products,
                                 boolean profitOptionIsCost){
        FragmentManager fragmentManager =
                ((StockSummaryActivity) activity).getSupportFragmentManager();
        fragmentManager
                .beginTransaction()
                .setReorderingAllowed(true)
                .add(activity.requireViewById(R.id.fragment_container_view).getId(),
                        getFragment(stockRecords, products, profitOptionIsCost), "TAG")
                .addToBackStack(null)
                .commit();
    }

    private void openProfitSelectionDialog (List<StockRecord> variantBasedStockRecords,
                                            List<String> getAvailableProducts){
        Dialog dialog = new Dialog(activity);
        dialog.setContentView(R.layout.dialog_stock_profit_filter_options);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(1000, 800);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
        }
        dialog.show();

        MaterialCardView profitBasedOnCostButton, profitBasedOnMarketValueButton;
        profitBasedOnCostButton = dialog.findViewById(R.id.profitBasedOnCostButton);
        profitBasedOnMarketValueButton = dialog.findViewById(R.id.profitBasedOnMarketValueButton);

        profitBasedOnCostButton.setOnClickListener( v -> {
            dialog.dismiss();
            startSalesView(variantBasedStockRecords, getAvailableProducts, true);
        });
        profitBasedOnMarketValueButton.setOnClickListener(v -> {
            dialog.dismiss();
            startSalesView(variantBasedStockRecords, getAvailableProducts,false);
        });
    }

    private Fragment getFragment (List<StockRecord> stockRecords, List<String> products,
                                  boolean profitOptionIsCost){
        Fragment fragment = SingleStockVariantSalesDetailsViewFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList("STOCK.RECORD", new ArrayList<>(stockRecords));
        bundle.putStringArrayList("AVAILABLE.PRODUCTS", new ArrayList<>(products));
        bundle.putBoolean("PROFIT.OPTION.IS.COST", profitOptionIsCost);
        fragment.setArguments(bundle);
        return fragment;
    }
}
