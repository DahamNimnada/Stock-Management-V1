package com.example.stock_management_v1.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;

@Entity(tableName = "stock_items")
public class StockItem implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @ColumnInfo(name = "item_name")
    private final String name;
    @ColumnInfo(name = "item_variant_availability", defaultValue = "false")
    private final boolean isVariantsAvailable;
    @ColumnInfo(name = "item_variants")
    private final List<String> variants;

    public StockItem(String name, boolean isVariantsAvailable, List<String> variants) {
        this.name = name;
        this.isVariantsAvailable = isVariantsAvailable;
        this.variants = variants;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isVariantsAvailable() {
        return isVariantsAvailable;
    }

    public List<String> getVariants() {
        return variants;
    }

    @NonNull
    @Override
    public String toString() {
        return "StockItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", isVariantsAvailable=" + isVariantsAvailable +
                ", variants=" + variants +
                '}';
    }

    protected StockItem(Parcel in) {
        id = in.readInt();
        name = in.readString();
        isVariantsAvailable = in.readByte() != 0;
        variants = in.createStringArrayList();
    }

    public static final Creator<StockItem> CREATOR = new Creator<StockItem>() {
        @Override
        public StockItem createFromParcel(Parcel in) {
            return new StockItem(in);
        }

        @Override
        public StockItem[] newArray(int size) {
            return new StockItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeInt(getId());
        parcel.writeString(getName());
        parcel.writeByte((byte) (isVariantsAvailable() ? 1 : 0));
        parcel.writeStringList(getVariants());
    }
}
