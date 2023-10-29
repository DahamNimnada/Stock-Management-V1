package com.example.stock_management_v1.adapter;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.fragment.SingleStockItemVariantsHolderFragment;

import java.util.ArrayList;
import java.util.List;

public class StockSummaryViewPagerAdapter extends FragmentStateAdapter {
    private final List<List<String>> stockVariantLists;
    private final List<String> products;
    private final List<StockRecord> stockRecords;
    public StockSummaryViewPagerAdapter(@NonNull FragmentActivity fragmentActivity,
                                        List<List<String>> stockVariantLists, List<String> products,
                                        List<StockRecord> stockRecords) {
        super(fragmentActivity);
        this.stockVariantLists = stockVariantLists;
        this.products = products;
        this.stockRecords = stockRecords;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        Fragment fragment = SingleStockItemVariantsHolderFragment.newInstance();
        return getFragment(fragment, position);
    }

    @Override
    public int getItemCount() {
        return stockVariantLists.size();
    }

    private Fragment getFragment (Fragment fragment, int position){
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("VARIANTS.LIST", new ArrayList<>(stockVariantLists.get(position)));
        bundle.putStringArrayList("PRODUCT.LIST", new ArrayList<>(products));
        bundle.putParcelableArrayList("STOCK.RECORDS", new ArrayList<>(stockRecords));

        fragment.setArguments(bundle);
        return fragment;
    }
}
