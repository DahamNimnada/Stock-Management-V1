package com.example.stock_management_v1.adapter;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.UpdateStockContentListItemBinding;

import java.io.File;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class StockRecordListAdapter extends ListAdapter<StockRecord, StockRecordListAdapter.StockRecordListAdapterItemHolder> {
    public static final String TAG = StockRecordListAdapter.class.getSimpleName();
    private final StockRecordAdapterListener adapterListener;
    private final Context context;
    private final boolean isVariantsAvailable;
    private final DateTimeFormatter dateInputFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final DateTimeFormatter dateOutFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final java.text.SimpleDateFormat simpleDateFormat =
            new java.text.SimpleDateFormat("yyyyMMdd", Locale.ENGLISH);
    public StockRecordListAdapter(StockRecordAdapterListener adapterListener, boolean isVariantsAvailable, Context context) {
        super(DIFF_CALLBACK);
        this.adapterListener = adapterListener;
        this.isVariantsAvailable = isVariantsAvailable;
        this.context = context;
    }

    private static final DiffUtil.ItemCallback<StockRecord> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<StockRecord>() {
                @Override
                public boolean areItemsTheSame(@NonNull StockRecord oldItem, @NonNull StockRecord newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull StockRecord oldItem, @NonNull StockRecord newItem) {
                    return oldItem.getCategory().equals(newItem.getCategory()) &&
                    oldItem.getItemNumber() == newItem.getItemNumber() &&
                    oldItem.getDate().equals(newItem.getDate()) &&
                    oldItem.getSeller().equals(newItem.getSeller()) &&
                    oldItem.getItemType().equals(newItem.getItemType()) &&
                    oldItem.getItemWeight() == newItem.getItemWeight() &&
                    oldItem.getStoneName().equals(newItem.getStoneName()) &&
                    oldItem.getItemImageUrl().equals(newItem.getItemImageUrl()) &&
                    oldItem.getStockAvailability().equals(newItem.getStockAvailability()) &&
                    oldItem.getItemCost() == newItem.getItemCost() &&
                    oldItem.getItemSellingPrice() == newItem.getItemSellingPrice() &&
                    oldItem.getItemSoldDate().equals(newItem.getItemSoldDate()) &&
                    oldItem.getInvoiceNumber().equals(newItem.getInvoiceNumber()) &&
                    oldItem.isGiftedAndNotSold() == newItem.isGiftedAndNotSold() &&
                    oldItem.isItemVariantAvailability() == newItem.isItemVariantAvailability() &&
                    oldItem.getItemVariant().equals(newItem.getItemVariant()) &&
                    oldItem.getItemMarketValue() == newItem.getItemMarketValue();
                }
            };

    @NonNull
    @Override
    public StockRecordListAdapterItemHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        UpdateStockContentListItemBinding viewBinding =
                UpdateStockContentListItemBinding.inflate(layoutInflater, parent, false);
        checkVariantsAvailability(viewBinding);
        return new StockRecordListAdapterItemHolder(viewBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull StockRecordListAdapterItemHolder holder, int position) {
        LocalDate date;
        StockRecord stockRecord = getItem(holder.getAbsoluteAdapterPosition());

        holder.itemNumberText.setText(String.valueOf(stockRecord.getItemNumber()));

        if (!stockRecord.getDate().isEmpty()) {
            if (stockRecord.getDate().length() == 8 && verifyDateInput(stockRecord.getDate())) {
                date = LocalDate.parse(stockRecord.getDate(), dateInputFormatter);
                holder.dateText.setText(dateOutFormatter.format(date));
            } else {
                holder.dateText.setText(stockRecord.getDate());
            }
        } else {
            holder.dateText.setText(stockRecord.getDate());
        }

        holder.sellerNameText.setText(stockRecord.getSeller());
        holder.typeText.setText(stockRecord.getItemType());
        String weight = String.valueOf(stockRecord.getItemWeight());
        holder.itemWeightText.setText(String.format(context
                .getString(R.string.update_Stock_content_list_item_weight_text),
                weight));
        if (isVariantsAvailable) {
            holder.variantText.setText(stockRecord.getItemVariant());
        }
        holder.stoneNameText.setText(stockRecord.getStoneName());
        holder.itemStockText.setText(stockRecord.getStockAvailability());
        String cost = String.valueOf(stockRecord.getItemCost());
        holder.costText.setText(String.format(context.
                getString(R.string.update_Stock_content_list_item_cost_text),
                cost));
        String marketValue = String.valueOf(stockRecord.getItemMarketValue());
        holder.itemMarketValueText.setText(String.format(context.
                        getString(R.string.update_Stock_content_list_item_cost_text),
                marketValue));
        String sellingPrice = String.valueOf(stockRecord.getItemSellingPrice());
        holder.sellingPriceText.setText(String.format(context.
                        getString(R.string.update_Stock_content_list_item_cost_text),
                sellingPrice));

        if (!stockRecord.getItemSoldDate().isEmpty()) {
            if (stockRecord.getItemSoldDate().length() == 8 &&
                    verifyDateInput(stockRecord.getItemSoldDate())) {
                date = LocalDate.parse(stockRecord.getItemSoldDate(), dateInputFormatter);
                holder.soldDateText.setText(dateOutFormatter.format(date));
            } else {
                holder.soldDateText.setText(stockRecord.getItemSoldDate());
            }
        } else {
            holder.soldDateText.setText(stockRecord.getItemSoldDate());
        }

        if (!stockRecord.getItemImageUrl().isEmpty()) {
            holder.imageLink.setText(R.string.view_image_text);
        } else {
            holder.imageLink.setText("");
        }

        holder.invoiceNumberText.setText(stockRecord.getInvoiceNumber());

        holder.stockRecordContainer.setOnLongClickListener(view -> {
            adapterListener.getStockRecord(stockRecord);
            return true;
        });

        if (!stockRecord.getItemImageUrl().isEmpty())
            holder.imageLink.setOnClickListener(v -> openSelectedImagePopup(stockRecord));
    }

    public StockRecord getStockRecord (int position) {
        return getItem(position);
    }

    private void checkVariantsAvailability(UpdateStockContentListItemBinding binding) {
        if (isVariantsAvailable) {
            binding.variantTextContainer.setVisibility(View.VISIBLE);
        } else {
            binding.variantTextContainer.setVisibility(View.GONE);
        }
    }

    private boolean verifyDateInput(String input) {
        if (input != null) {
            try {
                java.util.Date ret = simpleDateFormat.parse(input.trim());
                if (ret != null && simpleDateFormat.format(ret).equals(input.trim())) {
                    return true;
                }
            } catch (ParseException e) {
                Log.d(TAG, "verifyDateInput: " + e.getMessage());
            }
        }
        return false;
    }

    private void openSelectedImagePopup (StockRecord stockRecord){
        Dialog imagePopup = new Dialog(context);
        imagePopup.setContentView(R.layout.image_popup);

        int width = context.getResources().getDisplayMetrics().widthPixels / 2;
        int height = context.getResources().getDisplayMetrics().heightPixels / 2;

        if (imagePopup.getWindow() != null) {
            imagePopup.getWindow().setLayout(width, height);
        }

        imagePopup.show();

        ImageView popupImageView = imagePopup.findViewById(R.id.popupImageView);
        String imageUrl = stockRecord.getItemImageUrl();
        if (!imageUrl.isEmpty()) {
            File imageFile = new File(imageUrl);
            if (imageFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
                popupImageView.setImageBitmap(bitmap);
            } else {
                try {
                    byte[] decodedString = android.util.Base64.decode(imageUrl, android.util.Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    if (bitmap != null) {
                        popupImageView.setImageBitmap(bitmap);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Failed to decode image from Base64: " + e.getMessage());
                }
            }
        }
    }

    public static class StockRecordListAdapterItemHolder extends RecyclerView.ViewHolder {

        private final TextView itemNumberText, dateText, sellerNameText, typeText, itemWeightText,
                stoneNameText, imageLink, itemStockText, costText, sellingPriceText, soldDateText,
                invoiceNumberText, variantText, itemMarketValueText;

        private final LinearLayout stockRecordContainer;
        public StockRecordListAdapterItemHolder(@NonNull UpdateStockContentListItemBinding viewBinding) {
            super(viewBinding.getRoot());

            this.itemNumberText = viewBinding.itemNumberText;
            this.dateText = viewBinding.dateText;
            this.sellerNameText = viewBinding.sellerNameText;
            this.typeText = viewBinding.typeText;
            this.itemWeightText = viewBinding.itemWeightText;
            this.stoneNameText = viewBinding.stoneNameText;
            this.imageLink = viewBinding.imageLink;
            this.itemStockText = viewBinding.itemStockText;
            this.costText = viewBinding.costText;
            this.sellingPriceText = viewBinding.sellingPriceText;
            this.soldDateText = viewBinding.soldDateText;
            this.invoiceNumberText = viewBinding.invoiceNumberText;
            this.stockRecordContainer = viewBinding.stockRecordContainer;
            this.variantText = viewBinding.variantText;
            this.itemMarketValueText = viewBinding.marketValueText;
        }
    }

    public interface StockRecordAdapterListener {
        void getStockRecord (StockRecord stockRecord);
    }
}
