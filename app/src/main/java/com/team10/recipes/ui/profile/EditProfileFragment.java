package com.team10.recipes.ui.profile;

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
import com.team10.recipes.data.model.User;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.viewmodel.ProfileViewModel;

public class EditProfileFragment extends Fragment {

    public EditProfileFragment() {
        super(R.layout.fragment_edit_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ProfileViewModel viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        EditText etRegion = view.findViewById(R.id.et_region);
        EditText etBio = view.findViewById(R.id.et_bio);
        MaterialButton btnSave = view.findViewById(R.id.btn_save);
        LinearProgressIndicator progress = view.findViewById(R.id.progress);

        // Prefill only on first creation, so rotation does not overwrite typed text
        User current = viewModel.getUser().getValue();
        if (savedInstanceState == null && current != null) {
            etRegion.setText(current.getRegion());
            etBio.setText(current.getBio());
        }

        btnSave.setOnClickListener(v -> viewModel.updateProfile(
                etBio.getText().toString(),
                etRegion.getText().toString()));

        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progress.setVisibility(isLoading ? View.VISIBLE : View.INVISIBLE);
            btnSave.setEnabled(!isLoading);
        });

        viewModel.getSaved().observe(getViewLifecycleOwner(), isSaved -> {
            if (isSaved) {
                Toast.makeText(requireContext(), R.string.profile_saved, Toast.LENGTH_SHORT).show();
                viewModel.consumeSaved();
                NavHostFragment.findNavController(this).popBackStack();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            Toast.makeText(requireContext(),
                    AuthErrors.getMessage(requireContext(), code), Toast.LENGTH_LONG).show();
            viewModel.consumeError();
        });
    }
}