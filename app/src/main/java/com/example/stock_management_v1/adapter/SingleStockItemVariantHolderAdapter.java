package com.example.stock_management_v1.adapter;

import android.app.Activity;
import android.content.Context;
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
                startSalesView(variantBasedStockRecords, getAvailableProducts));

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

    private void startSalesView (List<StockRecord> stockRecords, List<String> products){
        FragmentManager fragmentManager =
                ((StockSummaryActivity) activity).getSupportFragmentManager();
        fragmentManager
                .beginTransaction()
                .setReorderingAllowed(true)
                .add(activity.requireViewById(R.id.fragment_container_view).getId(),
                        getFragment(stockRecords, products), "TAG")
                .addToBackStack(null)
                .commit();
    }

    private Fragment getFragment (List<StockRecord> stockRecords, List<String> products){
        Fragment fragment = SingleStockVariantSalesDetailsViewFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList("STOCK.RECORD", new ArrayList<>(stockRecords));
        bundle.putStringArrayList("AVAILABLE.PRODUCTS", new ArrayList<>(products));
        fragment.setArguments(bundle);
        return fragment;
    }
}
