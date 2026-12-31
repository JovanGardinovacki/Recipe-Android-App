package com.team10.recipes.ui.shopping;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.team10.recipes.R;
import com.team10.recipes.data.model.Ingredient;
import com.team10.recipes.data.model.ShoppingItem;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.data.model.Unit;
import com.team10.recipes.data.repository.IngredientRepository;
import com.team10.recipes.ui.recipe.RecipeLabels;
import com.team10.recipes.viewmodel.ShoppingListDetailViewModel;

import java.util.ArrayList;
import java.util.List;

// Add an item to the list, or edit the item at the given position
public class ShoppingItemDialog extends DialogFragment {

    public static final String TAG = "ShoppingItemDialog";
    private static final String ARG_POSITION = "position";

    private ShoppingListDetailViewModel viewModel;
    private int position;
    @Nullable
    private Ingredient selectedIngredient;
    @Nullable
    private Unit selectedUnit;
    private final List<Ingredient> ingredients = new ArrayList<>();

    private TextInputLayout tilIngredient;
    private AutoCompleteTextView actvIngredient;
    private TextInputLayout tilQuantity;
    private TextInputEditText etQuantity;
    private TextInputLayout tilUnit;
    private AutoCompleteTextView actvUnit;

    public static ShoppingItemDialog newInstance(int position) {
        ShoppingItemDialog dialog = new ShoppingItemDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_POSITION, position);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // The dialog is shown by the list screen, which owns the view model
        viewModel = new ViewModelProvider(requireParentFragment()).get(ShoppingListDetailViewModel.class);
        position = getArguments() != null ? getArguments().getInt(ARG_POSITION, -1) : -1;

        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_shopping_item, null);
        tilIngredient = view.findViewById(R.id.til_ingredient);
        actvIngredient = view.findViewById(R.id.actv_ingredient);
        tilQuantity = view.findViewById(R.id.til_quantity);
        etQuantity = view.findViewById(R.id.et_quantity);
        tilUnit = view.findViewById(R.id.til_unit);
        actvUnit = view.findViewById(R.id.actv_unit);

        setUpIngredients();
        setUpUnits();

        ShoppingItem editing = currentItem();
        if (editing != null) {
            fillForm(editing);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(editing == null ? R.string.shopping_add_item : R.string.shopping_edit_item)
                .setView(view)
                .setNegativeButton(R.string.pantry_cancel, null)
                .setPositiveButton(R.string.pantry_save, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(v -> {
                ShoppingItem item = buildItem();
                if (item != null) {
                    viewModel.saveItem(position, item);
                    dismiss();
                }
            });
        });
        return dialog;
    }

    @Nullable
    private ShoppingItem currentItem() {
        ShoppingList list = viewModel.getList().getValue();
        if (list == null || position < 0 || position >= list.getItems().size()) {
            return null;
        }
        return list.getItems().get(position);
    }

    private void setUpIngredients() {
        new IngredientRepository().getAll(new IngredientRepository.Callback<List<Ingredient>>() {
            @Override
            public void onSuccess(@Nullable List<Ingredient> result) {
                if (result == null || !isAdded()) {
                    return;
                }
                ingredients.clear();
                ingredients.addAll(result);
                actvIngredient.setAdapter(new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_list_item_1, ingredients));
            }

            @Override
            public void onError(String errorCode) {
                if (isAdded()) {
                    tilIngredient.setError(getString(R.string.pantry_ingredients_not_loaded));
                }
            }
        });

        actvIngredient.setOnItemClickListener((parent, v, pos, id) -> {
            selectedIngredient = (Ingredient) parent.getItemAtPosition(pos);
            tilIngredient.setError(null);
        });

        actvIngredient.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (selectedIngredient != null && !selectedIngredient.getName().contentEquals(s)) {
                    selectedIngredient = null;
                }
            }
        });
    }

    private void setUpUnits() {
        Unit[] units = Unit.values();
        List<String> labels = new ArrayList<>();
        for (Unit unit : units) {
            labels.add(RecipeLabels.unit(requireContext(), unit));
        }
        actvUnit.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, labels));
        actvUnit.setOnItemClickListener((parent, v, pos, id) -> {
            selectedUnit = units[pos];
            tilUnit.setError(null);
        });
    }

    private void fillForm(ShoppingItem item) {
        selectedIngredient = new Ingredient(item.getIngredientName(), null, new ArrayList<>());
        selectedIngredient.setId(item.getIngredientId());
        actvIngredient.setText(item.getIngredientName(), false);
        if (item.getQuantity() != null) {
            etQuantity.setText(RecipeLabels.formatQuantity(item.getQuantity()));
        }
        if (item.getUnit() != null) {
            selectedUnit = item.getUnit();
            actvUnit.setText(RecipeLabels.unit(requireContext(), item.getUnit()), false);
        }
    }

    @Nullable
    private ShoppingItem buildItem() {
        boolean valid = true;

        Ingredient ingredient = selectedIngredient != null
                ? selectedIngredient
                : findByName(textOf(actvIngredient.getText()));
        if (ingredient == null) {
            tilIngredient.setError(getString(R.string.pantry_choose_ingredient));
            valid = false;
        } else {
            tilIngredient.setError(null);
        }

        Double quantity = null;
        String quantityText = textOf(etQuantity.getText());
        if (!quantityText.isEmpty()) {
            try {
                quantity = Double.parseDouble(quantityText.replace(',', '.'));
            } catch (NumberFormatException e) {
                quantity = null;
            }
            if (quantity == null || quantity <= 0) {
                tilQuantity.setError(getString(R.string.pantry_quantity_invalid));
                valid = false;
            } else {
                tilQuantity.setError(null);
            }
        } else {
            tilQuantity.setError(null);
        }

        if (quantity != null && selectedUnit == null) {
            tilUnit.setError(getString(R.string.pantry_choose_unit));
            valid = false;
        } else {
            tilUnit.setError(null);
        }

        if (!valid) {
            return null;
        }
        return new ShoppingItem(ingredient.getId(), ingredient.getName(), quantity,
                quantity != null ? selectedUnit : null);
    }

    @Nullable
    private Ingredient findByName(String name) {
        if (TextUtils.isEmpty(name)) {
            return null;
        }
        for (Ingredient ingredient : ingredients) {
            if (ingredient.getName().equalsIgnoreCase(name)) {
                return ingredient;
            }
        }
        return null;
    }

    private static String textOf(@Nullable Editable editable) {
        return editable == null ? "" : editable.toString().trim();
    }
}