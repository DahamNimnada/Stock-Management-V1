package com.example.stock_management_v1.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "stock_item_records")
public class StockRecord implements Parcelable, Comparable<StockRecord> {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @ColumnInfo(name = "stock_record_category_id")
    private final int categoryId;
    @ColumnInfo(name = "stock_record_category")
    private final String category;
    @ColumnInfo(name = "item_number")
    private final int itemNumber;
    @ColumnInfo(name = "date")
    private final String date;
    @ColumnInfo(name = "seller")
    private final String seller;
    @ColumnInfo(name = "item_type")
    private final String itemType;
    @ColumnInfo(name = "item_weight")
    private final double itemWeight;
    @ColumnInfo(name = "item_stone_name")
    private final String stoneName;
    @ColumnInfo(name = "item_image_url")
    private final String itemImageUrl;
    @ColumnInfo(name = "stock_availability")
    private final String stockAvailability;
    @ColumnInfo(name = "item_cost")
    private final double itemCost;
    @ColumnInfo(name = "item_selling_price")
    private final double itemSellingPrice;
    @ColumnInfo(name = "item_sold_date")
    private final String itemSoldDate;
    @ColumnInfo(name = "invoice_number")
    private final String invoiceNumber;
    @ColumnInfo(name = "gifted_not_sold", defaultValue = "false")
    private final boolean giftedAndNotSold;
    @ColumnInfo(name = "item_variant_availability", defaultValue = "false")
    private final boolean itemVariantAvailability;
    @ColumnInfo(name = "item_variant")
    private final String itemVariant;

    public StockRecord(int categoryId, String category, int itemNumber, String date, String seller, String itemType, double itemWeight, String stoneName, String itemImageUrl, String stockAvailability, double itemCost, double itemSellingPrice, String itemSoldDate, String invoiceNumber, boolean giftedAndNotSold, boolean itemVariantAvailability, String itemVariant) {
        this.categoryId = categoryId;
        this.category = category;
        this.itemNumber = itemNumber;
        this.date = date;
        this.seller = seller;
        this.itemType = itemType;
        this.itemWeight = itemWeight;
        this.stoneName = stoneName;
        this.itemImageUrl = itemImageUrl;
        this.stockAvailability = stockAvailability;
        this.itemCost = itemCost;
        this.itemSellingPrice = itemSellingPrice;
        this.itemSoldDate = itemSoldDate;
        this.invoiceNumber = invoiceNumber;
        this.giftedAndNotSold = giftedAndNotSold;
        this.itemVariantAvailability = itemVariantAvailability;
        this.itemVariant = itemVariant;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getCategoryId() {
        return categoryId;
    }
    public String getCategory() {
        return category;
    }

    public int getItemNumber() {
        return itemNumber;
    }

    public String getDate() {
        return date;
    }

    public String getSeller() {
        return seller;
    }

    public String getItemType() {
        return itemType;
    }

    public double getItemWeight() {
        return itemWeight;
    }

    public String getStoneName() {
        return stoneName;
    }

    public String getItemImageUrl() {
        return itemImageUrl;
    }

    public String getStockAvailability() {
        return stockAvailability;
    }

    public double getItemCost() {
        return itemCost;
    }

    public double getItemSellingPrice() {
        return itemSellingPrice;
    }

    public String getItemSoldDate() {
        return itemSoldDate;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public boolean isGiftedAndNotSold() {
        return giftedAndNotSold;
    }

    public boolean isItemVariantAvailability() {
        return itemVariantAvailability;
    }

    public String getItemVariant() {
        return itemVariant;
    }

    @NonNull
    @Override
    public String toString() {
        return "StockRecord{" +
                "id=" + id +
                ", categoryId=" + categoryId +
                ", category='" + category + '\'' +
                ", itemNumber=" + itemNumber +
                ", date='" + date + '\'' +
                ", seller='" + seller + '\'' +
                ", itemType='" + itemType + '\'' +
                ", itemWeight=" + itemWeight +
                ", stoneName='" + stoneName + '\'' +
                ", itemImageUrl='" + itemImageUrl + '\'' +
                ", stockAvailability='" + stockAvailability + '\'' +
                ", itemCost=" + itemCost +
                ", itemSellingPrice=" + itemSellingPrice +
                ", itemSoldDate='" + itemSoldDate + '\'' +
                ", invoiceNumber='" + invoiceNumber + '\'' +
                ", giftedAndNotSold=" + giftedAndNotSold +
                ", itemVariantAvailability=" + itemVariantAvailability +
                ", itemVariant=" + itemVariant +
                '}';
    }

    protected StockRecord(Parcel in) {
        id = in.readInt();
        categoryId = in.readInt();
        category = in.readString();
        itemNumber = in.readInt();
        date = in.readString();
        seller = in.readString();
        itemType = in.readString();
        itemWeight = in.readDouble();
        stoneName = in.readString();
        itemImageUrl = in.readString();
        stockAvailability = in.readString();
        itemCost = in.readDouble();
        itemSellingPrice = in.readDouble();
        itemSoldDate = in.readString();
        invoiceNumber = in.readString();
        giftedAndNotSold = in.readByte() != 0;
        itemVariantAvailability = in.readByte() != 0;
        itemVariant = in.readString();
    }

    public static final Creator<StockRecord> CREATOR = new Creator<StockRecord>() {
        @Override
        public StockRecord createFromParcel(Parcel in) {
            return new StockRecord(in);
        }

        @Override
        public StockRecord[] newArray(int size) {
            return new StockRecord[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeInt(getId());
        parcel.writeInt(getCategoryId());
        parcel.writeString(getCategory());
        parcel.writeInt(getItemNumber());
        parcel.writeString(getDate());
        parcel.writeString(getSeller());
        parcel.writeString(getItemType());
        parcel.writeDouble(getItemWeight());
        parcel.writeString(getStoneName());
        parcel.writeString(getItemImageUrl());
        parcel.writeString(getStockAvailability());
        parcel.writeDouble(getItemCost());
        parcel.writeDouble(getItemSellingPrice());
        parcel.writeString(getItemSoldDate());
        parcel.writeString(getInvoiceNumber());
        parcel.writeByte((byte) (isGiftedAndNotSold() ? 1 : 0));
        parcel.writeByte((byte) (isItemVariantAvailability() ? 1: 0));
        parcel.writeString(getItemVariant());
    }

    @Override
    public int compareTo(StockRecord stockRecord) {
        return this.itemNumber - stockRecord.itemNumber;
    }
}
