package com.example.stock_management_v1.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.SingleStockSummaryDetailListItemBinding;

import java.util.List;
import java.util.stream.Collectors;

public class SingleStockSummaryDetailVariantsAdapter extends
        ListAdapter<String, SingleStockSummaryDetailVariantsAdapter.SingleStockSummaryDetailVariantHolder> {

    private static final String TAG = SingleStockSummaryDetailVariantsAdapter.class.getSimpleName();
    private final List<String> products;
    private final List<StockRecord> stockRecords;
    public SingleStockSummaryDetailVariantsAdapter(List<String> products,
                                                   List<StockRecord> stockRecords) {
        super(DIFF_CALLBACK);
        this.products = products;
        this.stockRecords = stockRecords;
    }

    private static final DiffUtil.ItemCallback<String> DIFF_CALLBACK = new DiffUtil.ItemCallback<String>() {
        @Override
        public boolean areItemsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }

        @Override
        public boolean areContentsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }
    };

    @NonNull
    @Override
    public SingleStockSummaryDetailVariantHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        return new SingleStockSummaryDetailVariantsAdapter.
                SingleStockSummaryDetailVariantHolder(SingleStockSummaryDetailListItemBinding.
                inflate(layoutInflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SingleStockSummaryDetailVariantHolder holder, int position) {
        String stockVariantItem = getItem(position);
        holder.variantNameTextView.setText(stockVariantItem);

        List<StockRecord> variantBasedStockRecords = getStockRecordsBasedOnVariant(stockVariantItem);
        List<String> getAvailableProducts = getAvailableProducts(variantBasedStockRecords);

        Log.d(TAG, variantBasedStockRecords.toString());
        Log.d(TAG, getAvailableProducts.toString());

    }

    private List<StockRecord> getStockRecordsBasedOnVariant (String variant){
        if (getItemCount() != 1) {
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

    public static class SingleStockSummaryDetailVariantHolder extends RecyclerView.ViewHolder {

        private final TextView variantNameTextView;
        private final RecyclerView productItemSummaryRecyclerView;
        public SingleStockSummaryDetailVariantHolder(@NonNull SingleStockSummaryDetailListItemBinding viewBinding) {
            super(viewBinding.getRoot());
            this.variantNameTextView = viewBinding.stockItemVariantNameText;
            this.productItemSummaryRecyclerView = viewBinding.stockProductsSummaryRecyclerView;
        }
    }
}
