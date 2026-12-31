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

import com.team10.recipes.R;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.viewmodel.ShoppingListsViewModel;

// "Archive" tab: finished and archived shopping lists (11.2)
public class ShoppingArchiveFragment extends Fragment {

    private ShoppingListsViewModel viewModel;

    public ShoppingArchiveFragment() {
        super(R.layout.fragment_shopping_archive);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ShoppingListsViewModel.class);

        RecyclerView rvLists = view.findViewById(R.id.rv_lists);
        TextView tvEmpty = view.findViewById(R.id.tv_empty);

        ShoppingListAdapter adapter = new ShoppingListAdapter(list -> openList(list.getId()));
        rvLists.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvLists.setAdapter(adapter);

        viewModel.getArchivedLists().observe(getViewLifecycleOwner(), lists -> {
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

        viewModel.startArchived();
    }

    private void openList(String listId) {
        Bundle args = new Bundle();
        args.putString(ShoppingListDetailFragment.ARG_LIST_ID, listId);
        NavHostFragment.findNavController(this).navigate(R.id.action_shopping_to_list_detail, args);
    }
}