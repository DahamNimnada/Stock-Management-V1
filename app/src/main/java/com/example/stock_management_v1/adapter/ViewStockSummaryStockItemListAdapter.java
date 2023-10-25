package com.example.stock_management_v1.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.databinding.StockListItemBinding;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ViewStockSummaryStockItemListAdapter extends
        ListAdapter<StockItem, ViewStockSummaryStockItemListAdapter.ViewStockSummaryItemViewHolder> {

    private final Context context;
    private final ViewStockSummaryStockItemAdapterListener adapterListener;
    public ViewStockSummaryStockItemListAdapter(Context context,
                                                ViewStockSummaryStockItemAdapterListener listener) {
        super(DIFF_CALLBACK);
        this.context = context;
        this.adapterListener = listener;
    }

    private static final DiffUtil.ItemCallback<StockItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<StockItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull StockItem oldItem, @NonNull StockItem newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull StockItem oldItem, @NonNull StockItem newItem) {
                    return oldItem.getName().equals(newItem.getName()) &&
                            oldItem.isVariantsAvailable() == newItem.isVariantsAvailable() &&
                            checkVariantsDifference(oldItem.getVariants(), newItem.getVariants());
                }

                private boolean checkVariantsDifference (List<String> oldList, List<String> newList){
                    oldList = new ArrayList<>(oldList);
                    newList = new ArrayList<>(newList);

                    Collections.sort(oldList);
                    Collections.sort(newList);
                    return oldList.equals(newList);
                }
            };

    @NonNull
    @Override
    public ViewStockSummaryItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        return new ViewStockSummaryStockItemListAdapter.
                ViewStockSummaryItemViewHolder(StockListItemBinding.
                inflate(layoutInflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewStockSummaryItemViewHolder holder, int position) {
        StockItem currentItem = getItem(position);
        holder.stockItemId.setText(String.valueOf(currentItem.getId()));
        holder.stockItemName.setText(currentItem.getName());
        if (currentItem.isVariantsAvailable()) {
            String text = context.getResources().getString(R.string.notify_variants_count_text);
            holder.variantsNotifyText
                    .setText(String.format(text, currentItem.getVariants().size()));
            holder.variantsNotifyText.setTextColor(context.getColor(R.color.emaraldGreen));
        } else {
            holder.variantsNotifyText.setText(R.string.this_item_don_t_have_any_variants_text);
            holder.variantsNotifyText.setTextColor(context.getColor(R.color.cherry_red_without_opacity));
        }

        holder.cardView.setOnClickListener(v -> adapterListener.getStockItemId(currentItem.getId()));
    }

    public static class ViewStockSummaryItemViewHolder extends RecyclerView.ViewHolder {
        private final TextView stockItemName, stockItemId, variantsNotifyText;
        private final MaterialCardView cardView;
        public ViewStockSummaryItemViewHolder(@NonNull StockListItemBinding viewBinding) {
            super(viewBinding.getRoot());
            this.stockItemName = viewBinding.stockItemName;
            this.stockItemId = viewBinding.stockItemId;
            this.variantsNotifyText = viewBinding.variantsNotifyText;
            this.cardView = viewBinding.stockItemContainer;
        }
    }

    public interface ViewStockSummaryStockItemAdapterListener {
        void getStockItemId (int stockItemId);
    }
}
