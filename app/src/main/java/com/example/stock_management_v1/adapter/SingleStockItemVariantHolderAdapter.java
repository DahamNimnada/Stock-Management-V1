package com.example.stock_management_v1.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.StockRecord;

import java.util.List;
import java.util.stream.Collectors;

public class SingleStockItemVariantHolderAdapter extends BaseAdapter {

    private static final String TAG = SingleStockItemVariantHolderAdapter.class.getSimpleName();
    private final List<String> products;
    private final List<StockRecord> stockRecords;
    private final Context context;
    private final List<String> variants;
    private LayoutInflater layoutInflater;

    public SingleStockItemVariantHolderAdapter(List<String> products, List<StockRecord> stockRecords, Context context, List<String> variants) {
        this.products = products;
        this.stockRecords = stockRecords;
        this.context = context;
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
            layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (view == null)
            view = layoutInflater.inflate(R.layout.single_stock_summary_detail_list_item, null);

        TextView variantNameText = view.findViewById(R.id.stockItemVariantNameText);
        RecyclerView productSummaryRecycler =
                view.findViewById(R.id.stockProductsSummaryRecyclerView);

        String stockVariantItem = variants.get(i);
        variantNameText.setText(stockVariantItem);

        List<StockRecord> variantBasedStockRecords = getStockRecordsBasedOnVariant(stockVariantItem);
        List<String> getAvailableProducts = getAvailableProducts(variantBasedStockRecords);

        if (!variantBasedStockRecords.isEmpty() && !getAvailableProducts.isEmpty()) {
            initializeAdapter(getAvailableProducts, variantBasedStockRecords, productSummaryRecycler);
        } else {
            getAvailableProducts.add("##EMPTY_PRODUCT##");
            initializeAdapter(getAvailableProducts, variantBasedStockRecords, productSummaryRecycler);
        }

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
                setLayoutManager(new GridLayoutManager(context, 2));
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
}
