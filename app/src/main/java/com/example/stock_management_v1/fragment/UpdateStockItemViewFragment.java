package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.adapter.UpdateStockManagerItemListAdapter;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.databinding.FragmentUpdateStocksItemsViewBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.List;

public class UpdateStockItemViewFragment extends Fragment
        implements UpdateStockManagerItemListAdapter.UpdateStockManagerAdapterListener {
    public static final String TAG = UpdateStockItemViewFragment.class.getSimpleName();
    private FragmentUpdateStocksItemsViewBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private UpdateStockManagerItemListAdapter adapter;

    public static UpdateStockItemViewFragment newInstance() {
        return new UpdateStockItemViewFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_update_stocks_items_view, container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        daoViewModel.getStockItemList().observe(getViewLifecycleOwner(), this::onUIUpdateReceived);
    }

    private void onUIUpdateReceived (List<StockItem> stockItems){
        Log.d(TAG, "UI Update Received");
        if (adapter != null) {
            Log.d(TAG, "Adapter Resumed");
            onAdapterResumed(stockItems);
        } else {
            initializeStockItemsAdapter(stockItems);
        }
    }

    private void initializeStockItemsAdapter (List<StockItem> stockItems){
        Log.d(TAG, "Adapter Created");
        adapter = new UpdateStockManagerItemListAdapter(this, requireContext());
        fragmentBinding.stockItemsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        fragmentBinding.stockItemsList.setAdapter(adapter);
        adapter.submitList(stockItems);
    }

    private void onAdapterResumed (List<StockItem> stockItems){
        fragmentBinding.stockItemsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        fragmentBinding.stockItemsList.setAdapter(adapter);
        adapter.submitList(stockItems);
    }

    private void openStockEditView (StockItem stockItem){
        Log.d(TAG, stockItem.toString());
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        getFragment(stockItem))
                .addToBackStack(null)
                .commit();
    }

    private Fragment getFragment (StockItem stockItem){
        Fragment fragment = UpdateStockContentFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelable("STOCK.ITEM", stockItem);
        fragment.setArguments(bundle);

        return fragment;
    }

    @Override
    public void getStockItem(StockItem stockItem) {
        openStockEditView(stockItem);
    }
}
