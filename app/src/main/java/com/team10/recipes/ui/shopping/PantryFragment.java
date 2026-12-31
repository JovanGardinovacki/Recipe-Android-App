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

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.team10.recipes.R;
import com.team10.recipes.data.model.PantryItem;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.viewmodel.PantryViewModel;

// "Ingredients" tab: what the user currently has at home
public class PantryFragment extends Fragment {

    private PantryViewModel viewModel;

    public PantryFragment() {
        super(R.layout.fragment_pantry);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(PantryViewModel.class);

        RecyclerView rvPantry = view.findViewById(R.id.rv_pantry);
        TextView tvEmpty = view.findViewById(R.id.tv_empty);
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add);

        PantryAdapter adapter = new PantryAdapter(new PantryAdapter.Listener() {
            @Override
            public void onClick(PantryItem item) {
                PantryItemDialog.newInstance(item.getId())
                        .show(getChildFragmentManager(), PantryItemDialog.TAG);
            }

            @Override
            public void onLongClick(PantryItem item) {
                confirmDelete(item);
            }
        });
        rvPantry.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPantry.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> PantryItemDialog.newInstance(null)
                .show(getChildFragmentManager(), PantryItemDialog.TAG));

        viewModel.getItems().observe(getViewLifecycleOwner(), items -> {
            if (items == null) {
                return;
            }
            adapter.setItems(items);
            tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            Toast.makeText(requireContext(),
                    AuthErrors.getMessage(requireContext(), code), Toast.LENGTH_LONG).show();
            viewModel.consumeError();
        });

        viewModel.start();
    }

    private void confirmDelete(PantryItem item) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pantry_delete_title)
                .setMessage(getString(R.string.pantry_delete_message, item.getIngredientName()))
                .setNegativeButton(R.string.pantry_cancel, null)
                .setPositiveButton(R.string.pantry_delete, (dialog, which) -> viewModel.delete(item))
                .show();
    }
}