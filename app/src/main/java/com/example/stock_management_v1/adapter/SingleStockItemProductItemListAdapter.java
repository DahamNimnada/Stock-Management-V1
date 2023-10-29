package com.example.stock_management_v1.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.SingleStockItemProductListItemBinding;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SingleStockItemProductItemListAdapter extends ListAdapter<String, SingleStockItemProductItemListAdapter.SingleStockItemProductItemListViewHolder> {

    private final List<StockRecord> stockRecords;
    enum stockAvailabilityTypes {IN_STOCK, SOLD, OUT_OF_STOCK}
    public SingleStockItemProductItemListAdapter(List<StockRecord> stockRecords) {
        super(DIFF_CALLBACK);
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
    public SingleStockItemProductItemListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        return new SingleStockItemProductItemListAdapter.
                SingleStockItemProductItemListViewHolder(SingleStockItemProductListItemBinding.
                inflate(layoutInflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SingleStockItemProductItemListViewHolder holder, int position) {
        if (!getCurrentList().get(0).equals("##EMPTY_PRODUCT##") && !stockRecords.isEmpty()) {
            setupAdapterUI(true, holder);

            final String productName = getItem(position);
            final Map<stockAvailabilityTypes, Integer> productStockAvailabilityCounts =
                    getProductStockAvailabilityCounts(productName);

            Integer inStockCount, soldCount, outOfStockCount;
            inStockCount = productStockAvailabilityCounts.getOrDefault(stockAvailabilityTypes.IN_STOCK, 0);
            soldCount = productStockAvailabilityCounts.getOrDefault(stockAvailabilityTypes.SOLD, 0);
            outOfStockCount = productStockAvailabilityCounts.getOrDefault(stockAvailabilityTypes.OUT_OF_STOCK, 0);

            holder.productName.setText(productName);
            holder.productInStockCount.setText(inStockCount != null ? inStockCount.toString() : "Error !");
            holder.productSoldCount.setText(soldCount != null ? soldCount.toString() : "Error !");
            holder.productOutOfStockCount.setText(outOfStockCount != null ? outOfStockCount.toString() : "Error !");
        } else {
            setupAdapterUI(false, holder);
        }
    }

    private void setupAdapterUI (boolean setupUI,SingleStockItemProductItemListViewHolder holder) {
        if (setupUI) {
            holder.stockAndProductsPresentView.setVisibility(View.VISIBLE);
            holder.stockAndProductsUnavailableView.setVisibility(View.GONE);
        } else {
            holder.stockAndProductsPresentView.setVisibility(View.GONE);
            holder.stockAndProductsUnavailableView.setVisibility(View.VISIBLE);
        }
    }

    private Map<stockAvailabilityTypes, Integer> getProductStockAvailabilityCounts (String productName){
        Map<stockAvailabilityTypes, Integer> productStockAvailabilityCounts = new HashMap<>();
        productStockAvailabilityCounts.put(stockAvailabilityTypes.IN_STOCK,
                getProductStockAvailabilityCount("In stock", productName));
        productStockAvailabilityCounts.put(stockAvailabilityTypes.SOLD,
                getProductStockAvailabilityCount("Sold", productName));
        productStockAvailabilityCounts.put(stockAvailabilityTypes.OUT_OF_STOCK,
                getProductStockAvailabilityCount("Out of stock", productName));

        return productStockAvailabilityCounts;
    }

    private int getProductStockAvailabilityCount (String stockAvailabilityType, String productName){
        int count = 0;
        for (StockRecord stockRecord : stockRecords) {
            if (stockRecord.getItemType().equals(productName) &&
                    stockRecord.getStockAvailability().equals(stockAvailabilityType)) {
                count++;
            }
        }
        return count;
    }

    public static class SingleStockItemProductItemListViewHolder extends RecyclerView.ViewHolder {

        private final TextView productName, productInStockCount, productSoldCount, productOutOfStockCount;
        private final LinearLayout stockAndProductsPresentView, stockAndProductsUnavailableView;
        public SingleStockItemProductItemListViewHolder(@NonNull SingleStockItemProductListItemBinding viewBinding) {
            super(viewBinding.getRoot());
            this.productName = viewBinding.productListItemCardNameText;
            this.productInStockCount = viewBinding.productListItemCardInStockText;
            this.productSoldCount = viewBinding.productListItemSoldText;
            this.productOutOfStockCount = viewBinding.productListItemOutOfStockText;
            this.stockAndProductsPresentView = viewBinding.stockAndProductPresentView;
            this.stockAndProductsUnavailableView = viewBinding.stockAndProductsUnavailableLayout;
        }

    }
}
