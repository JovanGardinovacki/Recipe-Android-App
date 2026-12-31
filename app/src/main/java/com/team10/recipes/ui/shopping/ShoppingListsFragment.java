package com.team10.recipes.ui.shopping;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.team10.recipes.R;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.viewmodel.ShoppingListsViewModel;

// "Lists" tab: active shopping lists (11)
public class ShoppingListsFragment extends Fragment {

    private ShoppingListsViewModel viewModel;

    public ShoppingListsFragment() {
        super(R.layout.fragment_shopping_lists);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ShoppingListsViewModel.class);

        RecyclerView rvLists = view.findViewById(R.id.rv_lists);
        TextView tvEmpty = view.findViewById(R.id.tv_empty);
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add);

        ShoppingListAdapter adapter = new ShoppingListAdapter(this::openList);
        rvLists.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvLists.setAdapter(adapter);

        fabAdd.setOnClickListener(v ->
                new NewShoppingListDialog().show(getChildFragmentManager(), NewShoppingListDialog.TAG));

        viewModel.getActiveLists().observe(getViewLifecycleOwner(), lists -> {
            if (lists == null) {
                return;
            }
            adapter.setLists(lists);
            tvEmpty.setVisibility(lists.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            Toast.makeText(requireContext(),
                    AuthErrors.getMessage(requireContext(), code), Toast.LENGTH_LONG).show();
            viewModel.consumeError();
        });

        viewModel.startActive();
    }

    private void openList(ShoppingList list) {
        // The list screen is added in the next step
    }
}