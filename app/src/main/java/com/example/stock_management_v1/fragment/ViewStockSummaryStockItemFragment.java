package com.example.stock_management_v1.fragment;

import android.content.res.Configuration;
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
import com.example.stock_management_v1.adapter.ViewStockSummaryStockItemListAdapter;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.databinding.FragmentViewStockSummaryItemsBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.List;

public class ViewStockSummaryStockItemFragment extends Fragment
        implements ViewStockSummaryStockItemListAdapter.ViewStockSummaryStockItemAdapterListener {
    private static final String TAG = ViewStockSummaryStockItemFragment.class.getSimpleName();
    private FragmentViewStockSummaryItemsBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private ViewStockSummaryStockItemListAdapter adapter;

    public static ViewStockSummaryStockItemFragment newInstance() {
        return new ViewStockSummaryStockItemFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_view_stock_summary_items, container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        daoViewModel.getStockItemList().observe(getViewLifecycleOwner(), this::onUIUpdateReceived);
        fragmentBinding.viewFullStockSalesDetail.setOnClickListener(this::openFullStockSalesDataView);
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
        adapter = new ViewStockSummaryStockItemListAdapter(requireContext(), this);
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE){
            fragmentBinding.stockItemsList.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        } else {
            fragmentBinding.stockItemsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        }
        fragmentBinding.stockItemsList.setAdapter(adapter);
        adapter.submitList(stockItems);
    }

    private void onAdapterResumed (List<StockItem> stockItems){
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE){
            fragmentBinding.stockItemsList.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        } else {
            fragmentBinding.stockItemsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        }
        fragmentBinding.stockItemsList.setAdapter(adapter);
        adapter.submitList(stockItems);
    }

    private void openSingleStockSummaryDetailedView (int stockItemId){
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        getFragment(stockItemId))
                .addToBackStack(null)
                .commit();
    }

    private Fragment getFragment (int stockItemId){
        Fragment fragment = SingleStockSummaryDetailFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putInt("STOCK_ITEM_ID", stockItemId);
        fragment.setArguments(bundle);

        return fragment;
    }

    private void openFullStockSalesDataView (View view){
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        FullStockSalesDataFragment.newInstance())
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void getStockItemId(int stockItemId) {
        openSingleStockSummaryDetailedView(stockItemId);
    }
}
