package com.example.stock_management_v1.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.adapter.StockRecordListAdapter;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.data.StockRecord;
import com.example.stock_management_v1.databinding.FragmentUpdateStockContentBinding;
import com.example.stock_management_v1.databinding.StockRecordTableHeaderViewBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UpdateStockContentFragment extends Fragment implements StockRecordListAdapter.StockRecordAdapterListener {
    private static final String TAG = UpdateStockContentFragment.class.getSimpleName();
    private FragmentUpdateStockContentBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private StockItem stockItem;
    private List<ProductItem> productItems;
    private StockRecordListAdapter adapter;
    private boolean isVariantsAvailable;

    public static UpdateStockContentFragment newInstance() {
        return new UpdateStockContentFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.inflate(inflater,
                R.layout.fragment_update_stock_content, container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        isVariantsAvailable = false;
        if (getArguments() != null) {
            stockItem = getArguments().getParcelable("STOCK.ITEM");
        }
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        checkVariantsAvailability();
        fetchStockContent();
        fetchProductItem();
        setStockRecordItemTouchHelper();

        if (fragmentBinding.updateStockButton != null) {
            fragmentBinding.updateStockButton.setOnClickListener(v -> {
                if (!productItems.isEmpty() && stockItem != null){
                    openUpdateStockRecordForm();
                } else Log.d(TAG, "You don't have any products to add to stock," +
                        " Add products and try again");
            });
        }

        if (fragmentBinding.stockRecordSearchBar != null) {
            fragmentBinding.stockRecordSearchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String searchedText) {
                    fragmentBinding.stockRecordSearchBar.clearFocus();
                    fetchSearchedStockRecords(searchedText);
                    return  true;
                }

                @Override
                public boolean onQueryTextChange(String s) {
                    return false;
                }
            });
        }

        if (fragmentBinding.stockRecordSearchBar != null) {
            fragmentBinding.stockRecordSearchBar.setOnCloseListener(() -> {
                fragmentBinding.stockRecordSearchBar.clearFocus();
                fetchStockContent();
                return true;
            });
        }
    }

    private void fetchSearchedStockRecords (String sellerName){
        if (sellerName != null) {
            daoViewModel.getStockRecordsBasedOnSellerName(sellerName)
                    .observe(getViewLifecycleOwner(), this::onUiUpdate);
        } else {
            Log.d(TAG, "fetchSearchedStockRecords: Unable to search, No search Data found!!");
        }
    }

    private void fetchStockContent() {
        if (stockItem != null) {
            daoViewModel.getStockRecordsBasedOnCategoryId(stockItem.getId())
                    .observe(getViewLifecycleOwner(), this::onUiUpdate);
        } else {
            Log.d(TAG, "ERROR ! , Unable to fetch stock records");
        }
    }

    private void fetchProductItem() {
        if (stockItem != null) {
            daoViewModel.getProductItemBasedOnCategoryId(stockItem.getId())
                    .observe(getViewLifecycleOwner(), productItems ->
                            this.productItems =
                                    !productItems.isEmpty() ? productItems : new ArrayList<>());
        }
    }

    private void onUiUpdate(List<StockRecord> stockRecords) {
        Log.d(TAG, stockRecords.toString());
        Log.d(TAG, "UI Update Received");
        Collections.sort(stockRecords);
        if (adapter != null) {
            Log.d(TAG, "Adapter Resumed");
            onAdapterResumed(stockRecords);
        } else {
            initializeStockItemsAdapter(stockRecords);
        }
    }

    private void checkVariantsAvailability (){
        StockRecordTableHeaderViewBinding headerArea = fragmentBinding.stockContentTableHeaderArea;
        if (stockItem != null) {
            isVariantsAvailable = stockItem.isVariantsAvailable();
            if (stockItem.isVariantsAvailable()) {
                headerArea.itemVariantHeader.setVisibility(View.VISIBLE);
            } else {
                headerArea.itemVariantHeader.setVisibility(View.GONE);
            }
        }
    }

    private void setStockRecordItemTouchHelper (){
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                daoViewModel.
                        deleteStockRecord(adapter.
                                getStockRecord(viewHolder.getBindingAdapterPosition()));
            }
        }).attachToRecyclerView(fragmentBinding.stockRecordsList);
    }

    private void onAdapterResumed(List<StockRecord> stockRecords) {
        fragmentBinding.stockRecordsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        fragmentBinding.stockRecordsList.setAdapter(adapter);
        adapter.submitList(stockRecords);
    }

    private void initializeStockItemsAdapter(List<StockRecord> stockRecords) {
        Log.d(TAG, "Adapter Created");
        adapter = new StockRecordListAdapter(this, isVariantsAvailable, requireContext());
        fragmentBinding.stockRecordsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        fragmentBinding.stockRecordsList.setAdapter(adapter);
        adapter.submitList(stockRecords);
    }

    private void openUpdateStockRecordForm() {
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        setupFragment())
                .addToBackStack(null)
                .commit();
    }

    private Fragment setupFragment() {
        Fragment fragment = UpdateStockItemFormFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelable("PRODUCT.ITEM", productItems.get(0));
        bundle.putBoolean("STOCK.RECORD.IS.ADD.NEW.STOCK.RECORD", true);
        bundle.putParcelable("STOCK.ITEM", stockItem);
        fragment.setArguments(bundle);

        return fragment;
    }

    private void openEditStockRecordForm (StockRecord stockRecord){
        if (!productItems.isEmpty()){
            Log.d(TAG, stockRecord.toString());
            setupEditStockRecordForm(stockRecord);
        } else Log.d(TAG, "You don't have any products to add to stock," +
                " Add products and try again");
    }

    private void setupEditStockRecordForm(StockRecord stockRecord) {
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        setupEditFragment(stockRecord))
                .addToBackStack(null)
                .commit();
    }

    private Fragment setupEditFragment(StockRecord stockRecord) {
        Fragment fragment = UpdateStockItemFormFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelable("PRODUCT.ITEM", productItems.get(0));
        bundle.putBoolean("STOCK.RECORD.IS.ADD.NEW.STOCK.RECORD", false);
        bundle.putParcelable("STOCK.RECORD", stockRecord);
        bundle.putParcelable("STOCK.ITEM", stockItem);
        fragment.setArguments(bundle);

        return fragment;
    }

    @Override
    public void getStockRecord(StockRecord stockRecord) {
        openEditStockRecordForm(stockRecord);
    }
}
