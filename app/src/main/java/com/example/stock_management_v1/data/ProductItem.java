package com.example.stock_management_v1.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;

@Entity(tableName = "product_item")
public class ProductItem implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @ColumnInfo(name = "product_stock_category_id")
    private int productCategoryId;
    @ColumnInfo(name = "product_stock_category")
    private String productItemCategory;
    @ColumnInfo(name = "product_types")
    private List<String> productItemTypes;

    public ProductItem(int productCategoryId, String productItemCategory,
                       List<String> productItemTypes) {
        this.productCategoryId = productCategoryId;
        this.productItemCategory = productItemCategory;
        this.productItemTypes = productItemTypes;
    }

    public ProductItem() {
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getProductCategoryId() {
        return productCategoryId;
    }

    public String getProductItemCategory() {
        return productItemCategory;
    }

    public List<String> getProductItemTypes() {
        return productItemTypes;
    }

    public void setProductCategoryId(int productCategoryId) {
        this.productCategoryId = productCategoryId;
    }

    public void setProductItemCategory(String productItemCategory) {
        this.productItemCategory = productItemCategory;
    }

    public void setProductItemTypes(List<String> productItemTypes) {
        this.productItemTypes = productItemTypes;
    }

    @NonNull
    @Override
    public String toString() {
        return "ProductItem{" +
                "id=" + id +
                ", productCategoryId=" + productCategoryId +
                ", productItemCategory='" + productItemCategory + '\'' +
                ", productItemTypes=" + productItemTypes +
                '}';
    }

    protected ProductItem(Parcel in) {
        id = in.readInt();
        productCategoryId = in.readInt();
        productItemCategory = in.readString();
        productItemTypes = in.createStringArrayList();
    }

    public static final Creator<ProductItem> CREATOR = new Creator<ProductItem>() {
        @Override
        public ProductItem createFromParcel(Parcel in) {
            return new ProductItem(in);
        }

        @Override
        public ProductItem[] newArray(int size) {
            return new ProductItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeInt(getId());
        parcel.writeInt(getProductCategoryId());
        parcel.writeString(getProductItemCategory());
        parcel.writeStringList(getProductItemTypes());
    }
}
