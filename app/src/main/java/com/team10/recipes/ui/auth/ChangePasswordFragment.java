package com.team10.recipes.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.team10.recipes.R;
import com.team10.recipes.viewmodel.AuthViewModel;

public class ChangePasswordFragment extends Fragment {

    private AuthViewModel viewModel;

    public ChangePasswordFragment() {
        super(R.layout.fragment_change_password);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        EditText etCurrent = view.findViewById(R.id.et_current_password);
        EditText etNew = view.findViewById(R.id.et_new_password);
        EditText etConfirm = view.findViewById(R.id.et_confirm_password);
        MaterialButton btnChange = view.findViewById(R.id.btn_change_password);
        LinearProgressIndicator progress = view.findViewById(R.id.progress);

        btnChange.setOnClickListener(v -> viewModel.changePassword(
                etCurrent.getText().toString(),
                etNew.getText().toString(),
                etConfirm.getText().toString()));

        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progress.setVisibility(isLoading ? View.VISIBLE : View.INVISIBLE);
            btnChange.setEnabled(!isLoading);
        });

        viewModel.getEvent().observe(getViewLifecycleOwner(), e -> {
            AuthViewModel.AuthEvent event = e.getIfNotHandled();
            if (event == null) {
                return;
            }
            if (event.type == AuthViewModel.AuthEvent.Type.PASSWORD_CHANGED) {
                Toast.makeText(requireContext(), R.string.password_changed, Toast.LENGTH_LONG).show();
                NavHostFragment.findNavController(this).popBackStack();
            } else if (event.type == AuthViewModel.AuthEvent.Type.ERROR) {
                Toast.makeText(requireContext(),
                        AuthErrors.getMessage(requireContext(), event.errorCode),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}