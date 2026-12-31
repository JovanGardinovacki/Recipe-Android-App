package com.team10.recipes.ui.shopping;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.team10.recipes.R;
import com.team10.recipes.data.model.PantryItem;
import com.team10.recipes.ui.recipe.RecipeLabels;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PantryAdapter extends RecyclerView.Adapter<PantryAdapter.ViewHolder> {

    public interface Listener {
        void onClick(PantryItem item);

        void onLongClick(PantryItem item);
    }

    private final Listener listener;
    private final List<PantryItem> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy.", Locale.getDefault());

    public PantryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<PantryItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pantry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PantryItem item = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(item.getIngredientName());

        // "Dukat · 2 l"
        List<String> details = new ArrayList<>();
        if (!TextUtils.isEmpty(item.getBrand())) {
            details.add(item.getBrand());
        }
        if (item.getQuantity() != null) {
            details.add(RecipeLabels.formatQuantity(item.getQuantity()) + " "
                    + RecipeLabels.unit(context, item.getUnit()));
        }
        holder.tvDetails.setText(TextUtils.join(" · ", details));
        holder.tvDetails.setVisibility(details.isEmpty() ? View.GONE : View.VISIBLE);

        if (item.getExpiryDate() == null) {
            holder.tvExpiry.setVisibility(View.GONE);
        } else {
            holder.tvExpiry.setVisibility(View.VISIBLE);
            String date = dateFormat.format(item.getExpiryDate());
            int colorRes;
            if (item.isExpired()) {
                holder.tvExpiry.setText(context.getString(R.string.pantry_expired, date));
                colorRes = R.color.error;
            } else if (item.isExpiringSoon()) {
                holder.tvExpiry.setText(context.getString(R.string.pantry_expires_soon, date));
                colorRes = R.color.tertiary;
            } else {
                holder.tvExpiry.setText(context.getString(R.string.pantry_expires, date));
                colorRes = R.color.secondary;
            }
            holder.tvExpiry.setTextColor(ContextCompat.getColor(context, colorRes));
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(item));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvDetails;
        final TextView tvExpiry;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_name);
            tvDetails = itemView.findViewById(R.id.tv_details);
            tvExpiry = itemView.findViewById(R.id.tv_expiry);
        }
    }
}