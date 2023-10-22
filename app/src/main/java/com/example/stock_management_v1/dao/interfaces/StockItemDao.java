package com.example.stock_management_v1.dao.interfaces;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.stock_management_v1.data.StockItem;

import java.util.List;

@Dao
public interface StockItemDao {

    @Insert
    void insertStockItem (StockItem stockItem);

    @Update
    void updateStockItem (StockItem stockItem);

    @Delete
    void deleteStockItem (StockItem stockItem);

    @Query("SELECT * FROM stock_items")
    LiveData<List<StockItem>> getAllStockItems();

    @Query("SELECT * FROM stock_items WHERE item_name = :stockItemName")
    LiveData<List<StockItem>> getAllStockItemsBasedOnName (String stockItemName);

    @Query("SELECT * FROM stock_items WHERE id = :stockId")
    LiveData<List<StockItem>> getAllStockItemsBasedOnId (int stockId);
}
