package com.team10.recipes.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.team10.recipes.R;
import com.team10.recipes.ui.auth.AuthActivity;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.viewmodel.AuthViewModel;
import com.team10.recipes.viewmodel.ProfileViewModel;

public class ProfileFragment extends Fragment {

    public static final String ARG_USER_ID = "userId";

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ProfileViewModel viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        AuthViewModel authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        String userId = getArguments() != null ? getArguments().getString(ARG_USER_ID) : null;
        boolean own = viewModel.isOwnProfile(userId);

        TextView tvUsername = view.findViewById(R.id.tv_username);
        TextView tvRegion = view.findViewById(R.id.tv_region);
        TextView tvRecipes = view.findViewById(R.id.tv_recipes_count);
        TextView tvBio = view.findViewById(R.id.tv_bio);
        View actions = view.findViewById(R.id.own_profile_actions);

        actions.setVisibility(own ? View.VISIBLE : View.GONE);

        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_profile_to_edit_profile));

        view.findViewById(R.id.btn_change_password).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_profile_to_change_password));

        view.findViewById(R.id.btn_logout).setOnClickListener(v -> {
            authViewModel.logout();
            Intent intent = new Intent(requireContext(), AuthActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                return;
            }
            tvUsername.setText(user.getUsername());
            tvRegion.setText(user.getRegion() != null
                    ? user.getRegion() : getString(R.string.profile_no_region));
            tvRecipes.setText(getString(R.string.profile_recipes_count,
                    user.getPublishedRecipesCount()));
            tvBio.setText(user.getBio() != null
                    ? user.getBio() : getString(R.string.profile_no_bio));
        });

        viewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            Toast.makeText(requireContext(),
                    AuthErrors.getMessage(requireContext(), code), Toast.LENGTH_LONG).show();
            viewModel.consumeError();
        });

        viewModel.loadUser(userId);
    }
}