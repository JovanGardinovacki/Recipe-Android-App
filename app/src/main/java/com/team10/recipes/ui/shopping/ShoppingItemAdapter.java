package com.team10.recipes.ui.shopping;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.team10.recipes.R;
import com.team10.recipes.data.model.ShoppingItem;
import com.team10.recipes.ui.recipe.RecipeLabels;

import java.util.ArrayList;
import java.util.List;

public class ShoppingItemAdapter extends RecyclerView.Adapter<ShoppingItemAdapter.ViewHolder> {

    public interface Listener {
        void onToggle(int position);

        void onClick(int position);

        void onLongClick(int position);
    }

    private final Listener listener;
    private final List<ShoppingItem> items = new ArrayList<>();
    private boolean readOnly;

    public ShoppingItemAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<ShoppingItem> newItems, boolean readOnly) {
        this.readOnly = readOnly;
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingItem item = items.get(position);

        holder.tvName.setText(item.getIngredientName());
        if (item.isPurchased()) {
            holder.tvName.setPaintFlags(holder.tvName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(0.6f);
        } else {
            holder.tvName.setPaintFlags(holder.tvName.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(1f);
        }

        if (item.getQuantity() != null) {
            holder.tvQuantity.setVisibility(View.VISIBLE);
            holder.tvQuantity.setText(RecipeLabels.formatQuantity(item.getQuantity()) + " "
                    + RecipeLabels.unit(holder.itemView.getContext(), item.getUnit()));
        } else {
            holder.tvQuantity.setVisibility(View.GONE);
        }

        holder.cbPurchased.setOnCheckedChangeListener(null);
        holder.cbPurchased.setChecked(item.isPurchased());
        holder.cbPurchased.setEnabled(!readOnly);
        holder.cbPurchased.setOnCheckedChangeListener((button, checked) ->
                listener.onToggle(holder.getBindingAdapterPosition()));

        if (readOnly) {
            holder.itemView.setOnClickListener(null);
            holder.itemView.setOnLongClickListener(null);
        } else {
            holder.itemView.setOnClickListener(v -> listener.onClick(holder.getBindingAdapterPosition()));
            holder.itemView.setOnLongClickListener(v -> {
                listener.onLongClick(holder.getBindingAdapterPosition());
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCheckBox cbPurchased;
        final TextView tvName;
        final TextView tvQuantity;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cbPurchased = itemView.findViewById(R.id.cb_purchased);
            tvName = itemView.findViewById(R.id.tv_name);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
        }
    }
}