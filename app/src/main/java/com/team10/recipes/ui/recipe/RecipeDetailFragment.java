package com.team10.recipes.ui.recipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.team10.recipes.viewmodel.FavoritesViewModel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.team10.recipes.R;
import com.team10.recipes.data.model.Recipe;
import com.team10.recipes.data.model.RecipeIngredient;
import com.team10.recipes.data.model.RecipeStep;
import com.team10.recipes.data.repository.RecipeRepository;
import com.team10.recipes.ui.auth.AuthErrors;
import com.team10.recipes.ui.profile.ProfileFragment;
import com.team10.recipes.viewmodel.RecipeViewModel;

import java.util.ArrayList;
import java.util.List;

public class RecipeDetailFragment extends Fragment {

    public static final String ARG_RECIPE_ID = "recipeId";

    private RecipeViewModel viewModel;

    public RecipeDetailFragment() {
        super(R.layout.fragment_recipe_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(RecipeViewModel.class);

        String recipeId = getArguments() != null ? getArguments().getString(ARG_RECIPE_ID) : null;
        if (recipeId == null) {
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        view.findViewById(R.id.btn_delete_recipe).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.dialog_delete_title)
                        .setMessage(R.string.dialog_delete_message)
                        .setNegativeButton(R.string.btn_cancel, null)
                        .setPositiveButton(R.string.btn_delete, (d, which) -> {
                            Recipe current = viewModel.getRecipe().getValue();
                            if (current != null) {
                                viewModel.deleteRecipe(current);
                            }
                        })
                        .show());

        // Clear first, so the previously opened recipe is not shown while loading
        viewModel.clearRecipe();

        viewModel.getRecipe().observe(getViewLifecycleOwner(), recipe -> {
            if (recipe != null) {
                bind(view, recipe);
            }
        });

        viewModel.getDeleted().observe(getViewLifecycleOwner(), isDeleted -> {
            if (isDeleted) {
                Toast.makeText(requireContext(), R.string.recipe_deleted, Toast.LENGTH_SHORT).show();
                viewModel.consumeDeleted();
                NavHostFragment.findNavController(this).popBackStack();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            viewModel.consumeError();
            if (RecipeRepository.ERR_RECIPE_NOT_FOUND.equals(code)) {
                Toast.makeText(requireContext(), R.string.err_recipe_not_found, Toast.LENGTH_LONG).show();
                NavHostFragment.findNavController(this).popBackStack();
            } else {
                Toast.makeText(requireContext(),
                        AuthErrors.getMessage(requireContext(), code), Toast.LENGTH_LONG).show();
            }
        });

        FavoritesViewModel favoritesViewModel =
                new ViewModelProvider(requireActivity()).get(FavoritesViewModel.class);
        MaterialButton btnFavorite = view.findViewById(R.id.btn_favorite);

        btnFavorite.setOnClickListener(v -> favoritesViewModel.toggleFavorite(recipeId));

// Button stays disabled until the favorite state is known
        favoritesViewModel.getIsFavorite().observe(getViewLifecycleOwner(), favorite -> {
            btnFavorite.setEnabled(favorite != null);
            boolean isFavorite = Boolean.TRUE.equals(favorite);
            btnFavorite.setText(isFavorite ? R.string.btn_remove_favorite : R.string.btn_add_favorite);
            btnFavorite.setIconResource(isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        });

        favoritesViewModel.getError().observe(getViewLifecycleOwner(), code -> {
            if (code == null) {
                return;
            }
            Toast.makeText(requireContext(),
                    AuthErrors.getMessage(requireContext(), code), Toast.LENGTH_LONG).show();
            favoritesViewModel.consumeError();
        });

        favoritesViewModel.loadFavoriteState(recipeId);

        viewModel.loadRecipe(recipeId);
    }

    private void bind(View view, Recipe recipe) {
        ((TextView) view.findViewById(R.id.tv_name)).setText(recipe.getName());

        TextView tvAuthor = view.findViewById(R.id.tv_author);
        tvAuthor.setText(getString(R.string.recipe_by_author, recipe.getAuthorUsername()));
        tvAuthor.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString(ProfileFragment.ARG_USER_ID, recipe.getAuthorId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_recipe_detail_to_profile, args);
        });

        TextView tvMeta = view.findViewById(R.id.tv_meta);
        if (recipe.getTotalTimeMinutes() > 0) {
            tvMeta.setText(getString(R.string.recipe_meta,
                    recipe.getServings(), recipe.getTotalTimeMinutes()));
        } else {
            tvMeta.setText(getString(R.string.recipe_meta_no_time, recipe.getServings()));
        }

        TextView tvOrigin = view.findViewById(R.id.tv_origin);
        String origin = joinNonEmpty(recipe.getOriginCity(), recipe.getOriginRegion(),
                recipe.getOriginCountry());
        tvOrigin.setVisibility(origin.isEmpty() ? View.GONE : View.VISIBLE);
        tvOrigin.setText(getString(R.string.recipe_origin, origin));

        boolean hasStory = recipe.getStory() != null && !recipe.getStory().trim().isEmpty();
        view.findViewById(R.id.tv_story_title).setVisibility(hasStory ? View.VISIBLE : View.GONE);
        TextView tvStory = view.findViewById(R.id.tv_story);
        tvStory.setVisibility(hasStory ? View.VISIBLE : View.GONE);
        tvStory.setText(recipe.getStory());

        LayoutInflater inflater = LayoutInflater.from(requireContext());

        LinearLayout ingredientsContainer = view.findViewById(R.id.ingredients_container);
        ingredientsContainer.removeAllViews();
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            TextView line = (TextView) inflater.inflate(
                    R.layout.item_ingredient, ingredientsContainer, false);
            line.setText(RecipeLabels.ingredientLine(requireContext(), ingredient));
            ingredientsContainer.addView(line);
        }

        LinearLayout stepsContainer = view.findViewById(R.id.steps_container);
        stepsContainer.removeAllViews();
        for (RecipeStep step : recipe.getSteps()) {
            View item = inflater.inflate(R.layout.item_step, stepsContainer, false);
            ((TextView) item.findViewById(R.id.tv_step_title))
                    .setText(step.getStepNumber() + ". " + step.getTitle());

            TextView tvStepMeta = item.findViewById(R.id.tv_step_meta);
            String meta = RecipeLabels.prepType(requireContext(), step.getPrepType());
            if (step.getDurationMinutes() != null) {
                meta += " · " + getString(R.string.duration_minutes, step.getDurationMinutes());
            }
            tvStepMeta.setText(meta);

            ((TextView) item.findViewById(R.id.tv_step_description)).setText(step.getDescription());
            stepsContainer.addView(item);
        }

        view.findViewById(R.id.btn_delete_recipe).setVisibility(
                viewModel.isAuthor(recipe) ? View.VISIBLE : View.GONE);
    }

    private String joinNonEmpty(String... parts) {
        List<String> used = new ArrayList<>();
        for (String part : parts) {
            if (part != null && !part.trim().isEmpty()) {
                used.add(part.trim());
            }
        }
        return String.join(", ", used);
    }
}