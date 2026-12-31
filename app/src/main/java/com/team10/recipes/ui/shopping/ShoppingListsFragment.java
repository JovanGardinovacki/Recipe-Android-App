package com.team10.recipes.ui.shopping;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.team10.recipes.R;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.viewmodel.ShoppingListsViewModel;
import com.team10.recipes.worker.ShoppingReminderWorker;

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

        ShoppingListAdapter adapter = new ShoppingListAdapter(list -> openList(list.getId()));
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

        // A new list: schedule its reminder and open it, so the user can add items
        viewModel.getCreatedList().observe(getViewLifecycleOwner(), list -> {
            if (list == null || list.getId() == null) {
                return;
            }
            viewModel.consumeCreatedList();
            if (list.getPlannedAt() != null) {
                ShoppingReminderWorker.schedule(requireContext(), list.getId(), list.getPlannedAt());
            }
            openList(list.getId());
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

    private void openList(String listId) {
        Bundle args = new Bundle();
        args.putString(ShoppingListDetailFragment.ARG_LIST_ID, listId);
        NavHostFragment.findNavController(this).navigate(R.id.action_shopping_to_list_detail, args);
    }
}