package com.example.stock_management_v1.dao.interfaces;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.stock_management_v1.data.StockRecord;

import java.util.List;

@Dao
public interface StockRecordDao {
    @Insert
    void insertStockRecord(StockRecord stockRecord);

    @Update
    void updateStockRecord(StockRecord stockRecord);

    @Delete
    void deleteStockRecord(StockRecord stockRecord);

    @Query("SELECT * FROM stock_item_records")
    LiveData<List<StockRecord>> getAllStockRecords();

    @Query("SELECT * FROM stock_item_records WHERE stock_record_category_id = :categoryId")
    LiveData<List<StockRecord>> getAllStockRecordsBasedOnCategoryId (int categoryId);

    @Query("SELECT * FROM stock_item_records WHERE seller LIKE '%' || :sellerName || '%'")
    LiveData<List<StockRecord>> getAllRecordsBasedOnSellerName (String sellerName);
}
