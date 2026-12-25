package com.team10.recipes.ui.recipe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.team10.recipes.R;
import com.team10.recipes.data.model.Recipe;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.Holder> {

    public interface OnRecipeClick {
        void onClick(Recipe recipe);
    }

    private final List<Recipe> items = new ArrayList<>();
    private final OnRecipeClick listener;

    public RecipeAdapter(OnRecipeClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Recipe> recipes) {
        items.clear();
        items.addAll(recipes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Recipe recipe = items.get(position);
        Context context = holder.itemView.getContext();

        holder.name.setText(recipe.getName());

        List<String> meta = new ArrayList<>();
        if (recipe.getTotalTimeMinutes() > 0) {
            meta.add(context.getString(R.string.duration_minutes, recipe.getTotalTimeMinutes()));
        }
        if (recipe.getRatingCount() > 0) {
            meta.add(context.getString(R.string.recipe_rating,
                    recipe.getAverageRating(), recipe.getRatingCount()));
        }
        holder.meta.setText(String.join(" · ", meta));
        holder.meta.setVisibility(meta.isEmpty() ? View.GONE : View.VISIBLE);

        holder.itemView.setOnClickListener(v -> listener.onClick(recipe));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView meta;

        Holder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_recipe_name);
            meta = itemView.findViewById(R.id.tv_recipe_meta);
        }
    }
}