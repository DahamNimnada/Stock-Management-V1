package com.example.stock_management_v1.dao;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.stock_management_v1.converters.Converters;
import com.example.stock_management_v1.dao.interfaces.ProductItemDao;
import com.example.stock_management_v1.dao.interfaces.StockItemDao;
import com.example.stock_management_v1.dao.interfaces.StockRecordDao;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.data.StockRecord;

@Database(entities = {StockItem.class, ProductItem.class, StockRecord.class}, version = 1)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    private static final String TAG = AppDatabase.class.getSimpleName();
    private static AppDatabase INSTANCE;

    public abstract StockItemDao stockItemDao();
    public abstract ProductItemDao productItemDao();
    public abstract StockRecordDao stockRecordDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "stock_management.db")
                    .fallbackToDestructiveMigration()
                    .addCallback(roomCallBack)
                    .build();
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback roomCallBack = new Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            Log.d(TAG, "Local Database Initialized");
        }

        @Override
        public void onDestructiveMigration(@NonNull SupportSQLiteDatabase db) {
            super.onDestructiveMigration(db);
            Log.d(TAG, "Local Database Migrated");
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            Log.d(TAG, "Local Database Opened");
        }
    };
}
