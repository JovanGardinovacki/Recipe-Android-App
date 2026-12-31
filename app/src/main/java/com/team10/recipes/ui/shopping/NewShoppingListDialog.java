package com.team10.recipes.ui.shopping;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.team10.recipes.R;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.viewmodel.ShoppingListsViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

// Name, optional planned date and time of shopping, permanent or archived after shopping
public class NewShoppingListDialog extends DialogFragment {

    public static final String TAG = "NewShoppingListDialog";
    private static final int MAX_NAME = 60;

    @Nullable
    private Date plannedAt;
    private final SimpleDateFormat dateTimeFormat =
            new SimpleDateFormat("dd.MM.yyyy. HH:mm", Locale.getDefault());

    private TextInputLayout tilName;
    private TextInputEditText etName;
    private TextInputLayout tilPlanned;
    private TextInputEditText etPlanned;
    private MaterialSwitch switchPermanent;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        ShoppingListsViewModel viewModel =
                new ViewModelProvider(requireActivity()).get(ShoppingListsViewModel.class);

        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_new_shopping_list, null);
        tilName = view.findViewById(R.id.til_name);
        etName = view.findViewById(R.id.et_name);
        tilPlanned = view.findViewById(R.id.til_planned);
        etPlanned = view.findViewById(R.id.et_planned);
        switchPermanent = view.findViewById(R.id.switch_permanent);

        etPlanned.setOnClickListener(v -> pickDate());
        tilPlanned.setEndIconOnClickListener(v -> {
            plannedAt = null;
            etPlanned.setText(null);
            tilPlanned.setError(null);
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.shopping_new_list)
                .setView(view)
                .setNegativeButton(R.string.pantry_cancel, null)
                .setPositiveButton(R.string.shopping_create, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button create = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            create.setOnClickListener(v -> {
                ShoppingList list = buildList();
                if (list != null) {
                    viewModel.create(list);
                    dismiss();
                }
            });
        });
        return dialog;
    }

    @Nullable
    private ShoppingList buildList() {
        String name = textOf(etName.getText());
        boolean valid = true;
        if (name.isEmpty() || name.length() > MAX_NAME) {
            tilName.setError(getString(R.string.shopping_name_required, MAX_NAME));
            valid = false;
        } else {
            tilName.setError(null);
        }
        if (plannedAt != null && plannedAt.before(new Date())) {
            tilPlanned.setError(getString(R.string.shopping_planned_in_past));
            valid = false;
        } else {
            tilPlanned.setError(null);
        }
        if (!valid) {
            return null;
        }
        return new ShoppingList(name, plannedAt, switchPermanent.isChecked());
    }

    // First the date, then the time
    private void pickDate() {
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now())
                .build();
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.shopping_planned)
                .setCalendarConstraints(constraints)
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();
        datePicker.addOnPositiveButtonClickListener(this::pickTime);
        datePicker.show(getChildFragmentManager(), "plannedDate");
    }

    private void pickTime(long utcDateMillis) {
        Calendar now = Calendar.getInstance();
        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(Math.min(now.get(Calendar.HOUR_OF_DAY) + 1, 23))
                .setMinute(0)
                .setTitleText(R.string.shopping_planned_time)
                .build();
        timePicker.addOnPositiveButtonClickListener(v -> {
            // The date picker gives UTC midnight; build the local date with the chosen time
            Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utc.setTimeInMillis(utcDateMillis);
            Calendar local = Calendar.getInstance();
            local.clear();
            local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH),
                    timePicker.getHour(), timePicker.getMinute());
            plannedAt = local.getTime();
            etPlanned.setText(dateTimeFormat.format(plannedAt));
            tilPlanned.setError(null);
        });
        timePicker.show(getChildFragmentManager(), "plannedTime");
    }

    private static String textOf(@Nullable Editable editable) {
        return editable == null ? "" : editable.toString().trim();
    }
}