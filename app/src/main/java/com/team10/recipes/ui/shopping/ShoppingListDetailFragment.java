package com.team10.recipes.ui.shopping;

import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.team10.recipes.R;
import com.team10.recipes.data.model.ShoppingItem;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.viewmodel.ShoppingListDetailViewModel;

import java.text.SimpleDateFormat;
import java.util.Locale;

// One shopping list; an archived list is shown read-only
public class ShoppingListDetailFragment extends Fragment {

    public static final String ARG_LIST_ID = "listId";

    private ShoppingListDetailViewModel viewModel;
    private final SimpleDateFormat dateTimeFormat =
            new SimpleDateFormat("dd.MM.yyyy. HH:mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy.", Locale.getDefault());

    public ShoppingListDetailFragment() {
        super(R.layout.fragment_shopping_list_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String listId = getArguments() != null ? getArguments().getString(ARG_LIST_ID) : null;
        if (listId == null) {
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ShoppingListDetailViewModel.class);

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        TextView tvInfo = view.findViewById(R.id.tv_info);
        TextView tvEmpty = view.findViewById(R.id.tv_empty);
        RecyclerView rvItems = view.findViewById(R.id.rv_items);
        ExtendedFloatingActionButton fabAdd = view.findViewById(R.id.fab_add);

        toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_mark_all) {
                viewModel.markAllPurchased();
                return true;
            } else if (id == R.id.action_archive) {
                confirmArchive();
                return true;
            } else if (id == R.id.action_reactivate) {
                viewModel.reactivate();
                return true;
            } else if (id == R.id.action_create_from) {
                viewModel.createFromThis();
                return true;
            } else if (id == R.id.action_delete_list) {
                confirmDeleteList();
                return true;
            }
            return false;
        });

        ShoppingItemAdapter adapter = new ShoppingItemAdapter(new ShoppingItemAdapter.Listener() {
            @Override
            public void onToggle(int position) {
                viewModel.togglePurchased(position);
            }

            @Override
            public void onClick(int position) {
                ShoppingItemDialog.newInstance(position).show(getChildFragmentManager(), ShoppingItemDialog.TAG);
            }

            @Override
            public void onLongClick(int position) {
                confirmDeleteItem(position);
            }
        });
        rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvItems.setAdapter(adapter);

        fabAdd.setOnClickListener(v ->
                ShoppingItemDialog.newInstance(-1).show(getChildFragmentManager(), ShoppingItemDialog.TAG));

        viewModel.getList().observe(getViewLifecycleOwner(), list -> {
            if (list == null) {
                return;
            }
            boolean archived = list.isArchived();
            toolbar.setTitle(list.getName());
            tvInfo.setText(info(list));
            adapter.setItems(list.getItems(), archived);
            tvEmpty.setVisibility(list.getItems().isEmpty() ? View.VISIBLE : View.GONE);
            fabAdd.setVisibility(archived ? View.GONE : View.VISIBLE);

            Menu menu = toolbar.getMenu();
            menu.findItem(R.id.action_mark_all).setVisible(!archived && !list.isShoppingFinished());
            menu.findItem(R.id.action_archive).setVisible(!archived);
            menu.findItem(R.id.action_reactivate).setVisible(archived);
            menu.findItem(R.id.action_create_from).setVisible(archived);
        });

        viewModel.getFinished().observe(getViewLifecycleOwner(), finished -> {
            if (Boolean.TRUE.equals(finished)) {
                Toast.makeText(requireContext(), R.string.shopping_finished_archived, Toast.LENGTH_LONG).show();
                NavHostFragment.findNavController(this).popBackStack();
            }
        });

        viewModel.getArchivedByUser().observe(getViewLifecycleOwner(), archived -> {
            if (Boolean.TRUE.equals(archived)) {
                Toast.makeText(requireContext(), R.string.shopping_archived_message, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).popBackStack();
            }
        });

        viewModel.getReactivated().observe(getViewLifecycleOwner(), reactivated -> {
            if (Boolean.TRUE.equals(reactivated)) {
                viewModel.consumeReactivated();
                Toast.makeText(requireContext(), R.string.shopping_reactivated_message, Toast.LENGTH_SHORT).show();
            }
        });

        // A new list from the archived one replaces this screen
        viewModel.getCreatedFromId().observe(getViewLifecycleOwner(), newId -> {
            if (newId == null) {
                return;
            }
            viewModel.consumeCreatedFromId();
            Toast.makeText(requireContext(), R.string.shopping_created_from_message, Toast.LENGTH_SHORT).show();
            Bundle args = new Bundle();
            args.putString(ARG_LIST_ID, newId);
            NavOptions options = new NavOptions.Builder()
                    .setPopUpTo(R.id.shoppingListDetailFragment, true)
                    .build();
            NavHostFragment.findNavController(this).navigate(R.id.shoppingListDetailFragment, args, options);
        });

        viewModel.getDeleted().observe(getViewLifecycleOwner(), deleted -> {
            if (Boolean.TRUE.equals(deleted)) {
                NavHostFragment.findNavController(this).popBackStack();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            String message = ShoppingListDetailViewModel.ERR_ALREADY_ON_LIST.equals(code)
                    ? getString(R.string.shopping_already_on_list)
                    : AuthErrors.getMessage(requireContext(), code);
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            viewModel.consumeError();
        });

        viewModel.start(listId);
    }

    private String info(ShoppingList list) {
        StringBuilder text = new StringBuilder(getString(R.string.shopping_progress,
                list.getPurchasedCount(), list.getItems().size()));
        if (list.isArchived() && list.getArchivedAt() != null) {
            text.append(" · ").append(getString(R.string.shopping_archived_on,
                    dateFormat.format(list.getArchivedAt())));
        } else if (list.getPlannedAt() != null) {
            text.append(" · ").append(getString(R.string.shopping_planned_for,
                    dateTimeFormat.format(list.getPlannedAt())));
        }
        if (list.isPermanent()) {
            text.append(" · ").append(getString(R.string.shopping_permanent));
        }
        return text.toString();
    }

    private void confirmDeleteItem(int position) {
        ShoppingList list = viewModel.getList().getValue();
        if (list == null || list.isArchived() || position < 0 || position >= list.getItems().size()) {
            return;
        }
        ShoppingItem item = list.getItems().get(position);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.shopping_delete_item_title)
                .setMessage(getString(R.string.shopping_delete_item_message, item.getIngredientName()))
                .setNegativeButton(R.string.pantry_cancel, null)
                .setPositiveButton(R.string.pantry_delete, (dialog, which) -> viewModel.deleteItem(position))
                .show();
    }

    private void confirmArchive() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.shopping_archive)
                .setMessage(R.string.shopping_archive_confirm)
                .setNegativeButton(R.string.pantry_cancel, null)
                .setPositiveButton(R.string.shopping_archive, (dialog, which) -> viewModel.archive())
                .show();
    }

    private void confirmDeleteList() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.shopping_delete_list_title)
                .setMessage(R.string.shopping_delete_list_message)
                .setNegativeButton(R.string.pantry_cancel, null)
                .setPositiveButton(R.string.pantry_delete, (dialog, which) -> viewModel.deleteList())
                .show();
    }
}