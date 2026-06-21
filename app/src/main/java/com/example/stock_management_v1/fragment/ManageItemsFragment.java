package com.example.stock_management_v1.fragment;

import android.app.Dialog;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stock_management_v1.R;
import com.example.stock_management_v1.adapter.StockItemsAdapter;
import com.example.stock_management_v1.data.ProductItem;
import com.example.stock_management_v1.data.StockItem;
import com.example.stock_management_v1.databinding.FragmentManageItemsBinding;
import com.example.stock_management_v1.viewModel.DaoViewModel;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class ManageItemsFragment extends Fragment implements StockItemsAdapter.StockItemsAdapterListener {

    private final static String TAG = ManageItemsFragment.class.getSimpleName();
    private FragmentManageItemsBinding fragmentBinding;
    private DaoViewModel daoViewModel;
    private StockItemsAdapter adapter;
    private ArrayList<String> stockItemNamesList;
    private List<ProductItem> productItemList;
    private Dialog dialog;

    public static ManageItemsFragment newInstance() {
        return new ManageItemsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        fragmentBinding = DataBindingUtil.
                inflate(inflater, R.layout.fragment_manage_items, container, false);
        daoViewModel = new ViewModelProvider(requireActivity()).get(DaoViewModel.class);
        return fragmentBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setStockRecordItemTouchHelper();
        daoViewModel.getStockItemList().observe(getViewLifecycleOwner(), this::onUIUpdateReceived);

        fragmentBinding.itemManagerAddItemButton.
                setOnClickListener(v -> setupRequestedFragment(getAddItemFragment()));
        fragmentBinding.backToHomeButton.setOnClickListener(v -> requireActivity().finish());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dialog != null) dialog.dismiss();
    }

    private void startEditOptionsDialog (StockItem stockItem){
        dialog = new Dialog(requireActivity());
        dialog.setContentView(R.layout.crud_dialog);
        if (dialog.getWindow() != null) {
            dialog.getWindow().
                    setBackgroundDrawable(ResourcesCompat
                            .getDrawable(getResources(), R.drawable.dialog_background, null));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        MaterialCardView editStockButton, editProductButton;
        editStockButton = dialog.findViewById(R.id.editStockButton);
        editProductButton = dialog.findViewById(R.id.editProductButton);
        daoViewModel.getProductItemBasedOnCategoryId(stockItem.getId()).
                observe(getViewLifecycleOwner(), productItems ->
                        this.productItemList =
                                !productItems.isEmpty() ? productItems : new ArrayList<>());

        editStockButton.setOnClickListener(v ->
                setupRequestedFragment(getEditAddItemFragment(stockItem)));

        editProductButton.setOnClickListener(v -> {
            if (!productItemList.isEmpty()){
                startEditProductFragment(productItemList.get(0));
            } else Log.d(TAG, "You don't have any products to add to stock," +
                    " Add products and try again");
        });

        dialog.show();
    }

    private void setupRequestedFragment(Fragment fragment) {
        Log.d(TAG, "Replace Transaction Started!");
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().requireViewById(R.id.fragment_container_view).getId(),
                        fragment, "manage_items_fragment_2")
                .addToBackStack(null)
                .commit();
        if (dialog != null) dialog.dismiss();
    }

    private Fragment getAddItemFragment (){
        Fragment fragment = AddItemFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("STOCK.ITEM.NAME.LIST", stockItemNamesList);
        bundle.putBoolean("STOCK.ITEM.ADD.NEW.STOCK.ITEM", true);
        fragment.setArguments(bundle);

        return fragment;
    }

    private Fragment getEditAddItemFragment (StockItem stockItem){
        Fragment fragment = AddItemFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelable("STOCK.ITEM", stockItem);
        bundle.putStringArrayList("STOCK.ITEM.NAME.LIST", stockItemNamesList);
        bundle.putBoolean("STOCK.ITEM.ADD.NEW.STOCK.ITEM", false);
        fragment.setArguments(bundle);

        return fragment;
    }

    private void startEditProductFragment (ProductItem productItem){
        getParentFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(requireActivity().
                                requireViewById(R.id.fragment_container_view).getId(),
                        getNewProductFragment(productItem), "manage_items_fragment_2")
                .addToBackStack(null)
                .commit();

        if (dialog != null) dialog.dismiss();
    }

    private Fragment getNewProductFragment (ProductItem productItem){
        Fragment fragment = AddProductItemFragment.newInstance();
        Bundle bundle = new Bundle();
        bundle.putParcelable("PRODUCT.ITEM", productItem);
        bundle.putString("PRODUCT.CATEGORY", productItem.getProductItemCategory());
        bundle.putBoolean("PRODUCT.CREATE.NEW.PRODUCT", false);
        fragment.setArguments(bundle);
        return fragment;
    }

    private void onUIUpdateReceived (List<StockItem> stockItems){
        Log.d(TAG, "UI Update Received");
        extractStockItemNames(stockItems);
        if (adapter != null) {
            Log.d(TAG, "Adapter Resumed");
            onAdapterResumed(stockItems);
        } else {
            initializeStockItemsAdapter(stockItems);
        }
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

    private void initializeStockItemsAdapter (List<StockItem> stockItems){
        Log.d(TAG, "Adapter Created");
        adapter = new StockItemsAdapter(this, requireContext());
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE){
            fragmentBinding.stockItemsList.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        } else {
            fragmentBinding.stockItemsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        }
        fragmentBinding.stockItemsList.setAdapter(adapter);
        adapter.submitList(stockItems);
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
                int position = viewHolder.getBindingAdapterPosition();
                StockItem stockItem = adapter.getStockItem(position);

                new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext(), R.style.DeleteDialogTheme)
                        .setTitle("Delete Stock Item")
                        .setMessage("Are you sure you want to delete this stock item along with all its products and records? This action cannot be undone.")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            daoViewModel.getProductItemBasedOnCategoryId(stockItem.getId())
                                    .observe(getViewLifecycleOwner(), productItems -> {
                                        if (!productItems.isEmpty()) {
                                            daoViewModel.deleteProductItem(productItems.get(0));
                                        }
                                    });
                            daoViewModel.deleteStockItem(stockItem);
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> {
                            adapter.notifyItemChanged(position);
                        })
                        .setOnCancelListener(dialog -> {
                            adapter.notifyItemChanged(position);
                        })
                        .show();
            }
        }).attachToRecyclerView(fragmentBinding.stockItemsList);
    }


    private void extractStockItemNames (List<StockItem> stockItems){
        stockItemNamesList = new ArrayList<>();
        for (StockItem stockItem : stockItems) {
            stockItemNamesList.add(stockItem.getName().toLowerCase());
        }
    }

    private void onStockItemClick(StockItem stockItem) {
        startEditOptionsDialog(stockItem);
    }

    @Override
    public void getStockItem(StockItem stockItem) {
        onStockItemClick(stockItem);
    }
}
