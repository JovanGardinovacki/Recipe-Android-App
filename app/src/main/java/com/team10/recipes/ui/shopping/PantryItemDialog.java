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

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.team10.recipes.R;
import com.team10.recipes.data.model.Ingredient;
import com.team10.recipes.data.model.PantryItem;
import com.team10.recipes.data.model.Unit;
import com.team10.recipes.data.repository.IngredientRepository;
import com.team10.recipes.ui.recipe.RecipeLabels;
import com.team10.recipes.viewmodel.PantryViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

// Add a new pantry item, or edit an existing one when an item id is passed
public class PantryItemDialog extends DialogFragment {

    public static final String TAG = "PantryItemDialog";
    private static final String ARG_ITEM_ID = "itemId";

    private PantryViewModel viewModel;
    @Nullable
    private PantryItem editing;
    @Nullable
    private Ingredient selectedIngredient;
    @Nullable
    private Unit selectedUnit;
    @Nullable
    private Date selectedExpiry;

    private final List<Ingredient> ingredients = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy.", Locale.getDefault());

    private TextInputLayout tilIngredient;
    private AutoCompleteTextView actvIngredient;
    private TextInputEditText etBrand;
    private TextInputLayout tilQuantity;
    private TextInputEditText etQuantity;
    private TextInputLayout tilUnit;
    private AutoCompleteTextView actvUnit;
    private TextInputEditText etExpiry;

    public static PantryItemDialog newInstance(@Nullable String itemId) {
        PantryItemDialog dialog = new PantryItemDialog();
        Bundle args = new Bundle();
        args.putString(ARG_ITEM_ID, itemId);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(PantryViewModel.class);
        editing = findItem(getArguments() != null ? getArguments().getString(ARG_ITEM_ID) : null);

        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_pantry_item, null);
        tilIngredient = view.findViewById(R.id.til_ingredient);
        actvIngredient = view.findViewById(R.id.actv_ingredient);
        etBrand = view.findViewById(R.id.et_brand);
        tilQuantity = view.findViewById(R.id.til_quantity);
        etQuantity = view.findViewById(R.id.et_quantity);
        tilUnit = view.findViewById(R.id.til_unit);
        actvUnit = view.findViewById(R.id.actv_unit);
        TextInputLayout tilExpiry = view.findViewById(R.id.til_expiry);
        etExpiry = view.findViewById(R.id.et_expiry);

        setUpIngredients();
        setUpUnits();

        etExpiry.setOnClickListener(v -> pickDate());
        tilExpiry.setEndIconOnClickListener(v -> {
            selectedExpiry = null;
            etExpiry.setText(null);
        });

        if (editing != null) {
            fillForm(editing);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(editing == null ? R.string.pantry_add_title : R.string.pantry_edit_title)
                .setView(view)
                .setNegativeButton(R.string.pantry_cancel, null)
                .setPositiveButton(R.string.pantry_save, null)
                .create();

        // Our own click listener, so the dialog stays open when something is wrong
        dialog.setOnShowListener(d -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(v -> {
                if (save()) {
                    dismiss();
                }
            });
        });
        return dialog;
    }

    @Nullable
    private PantryItem findItem(@Nullable String itemId) {
        List<PantryItem> items = viewModel.getItems().getValue();
        if (itemId == null || items == null) {
            return null;
        }
        for (PantryItem item : items) {
            if (itemId.equals(item.getId())) {
                return item;
            }
        }
        return null;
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
                // Typing filters the list by name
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

        actvIngredient.setOnItemClickListener((parent, v, position, id) -> {
            selectedIngredient = (Ingredient) parent.getItemAtPosition(position);
            tilIngredient.setError(null);
        });

        // Typing something else after choosing clears the choice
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
        actvUnit.setOnItemClickListener((parent, v, position, id) -> {
            selectedUnit = units[position];
            tilUnit.setError(null);
        });
    }

    private void fillForm(PantryItem item) {
        selectedIngredient = new Ingredient(item.getIngredientName(), null, new ArrayList<>());
        selectedIngredient.setId(item.getIngredientId());
        actvIngredient.setText(item.getIngredientName(), false);

        etBrand.setText(item.getBrand());

        if (item.getQuantity() != null) {
            etQuantity.setText(RecipeLabels.formatQuantity(item.getQuantity()));
        }
        if (item.getUnit() != null) {
            selectedUnit = item.getUnit();
            actvUnit.setText(RecipeLabels.unit(requireContext(), item.getUnit()), false);
        }
        if (item.getExpiryDate() != null) {
            selectedExpiry = item.getExpiryDate();
            etExpiry.setText(dateFormat.format(item.getExpiryDate()));
        }
    }

    private void pickDate() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.pantry_expiry)
                .setSelection(selectedExpiry != null
                        ? toUtcMillis(selectedExpiry)
                        : MaterialDatePicker.todayInUtcMilliseconds())
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            selectedExpiry = fromUtcMillis(selection);
            etExpiry.setText(dateFormat.format(selectedExpiry));
        });
        picker.show(getChildFragmentManager(), "expiryPicker");
    }

    // The date picker works with UTC midnight; we keep the date at local midnight
    private static Date fromUtcMillis(long utcMillis) {
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setTimeInMillis(utcMillis);
        Calendar local = Calendar.getInstance();
        local.clear();
        local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH));
        return local.getTime();
    }

    private static long toUtcMillis(Date localDate) {
        Calendar local = Calendar.getInstance();
        local.setTime(localDate);
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH));
        return utc.getTimeInMillis();
    }

    // Returns false when the form has errors
    private boolean save() {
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
            return false;
        }

        PantryItem item = editing != null ? editing : new PantryItem();
        item.setIngredientId(ingredient.getId());
        item.setIngredientName(ingredient.getName());
        String brand = textOf(etBrand.getText());
        item.setBrand(brand.isEmpty() ? null : brand);
        item.setQuantity(quantity);
        item.setUnit(quantity != null ? selectedUnit : null);
        item.setExpiryDate(selectedExpiry);

        if (editing != null) {
            viewModel.update(item);
        } else {
            viewModel.add(item);
        }
        return true;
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