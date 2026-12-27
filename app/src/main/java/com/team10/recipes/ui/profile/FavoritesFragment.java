package com.team10.recipes.ui.profile;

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

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.team10.recipes.R;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.ui.recipe.RecipeAdapter;
import com.team10.recipes.ui.recipe.RecipeDetailFragment;
import com.team10.recipes.viewmodel.FavoritesViewModel;

public class FavoritesFragment extends Fragment {

    public FavoritesFragment() {
        super(R.layout.fragment_favorites);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FavoritesViewModel viewModel = new ViewModelProvider(requireActivity()).get(FavoritesViewModel.class);

        RecyclerView rvFavorites = view.findViewById(R.id.rv_favorites);
        TextView tvEmpty = view.findViewById(R.id.tv_empty);
        LinearProgressIndicator progress = view.findViewById(R.id.progress);

        RecipeAdapter adapter = new RecipeAdapter(recipe -> {
            Bundle args = new Bundle();
            args.putString(RecipeDetailFragment.ARG_RECIPE_ID, recipe.getId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_favorites_to_recipe_detail, args);
        });
        rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFavorites.setAdapter(adapter);

        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading ->
                progress.setVisibility(isLoading ? View.VISIBLE : View.INVISIBLE));

        viewModel.getFavorites().observe(getViewLifecycleOwner(), recipes -> {
            if (recipes == null) {
                return;
            }
            adapter.setItems(recipes);
            tvEmpty.setVisibility(recipes.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            Toast.makeText(requireContext(),
                    AuthErrors.getMessage(requireContext(), code), Toast.LENGTH_LONG).show();
            viewModel.consumeError();
        });

        viewModel.loadFavorites();
    }
}