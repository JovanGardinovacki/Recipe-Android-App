package com.team10.recipes.ui.shopping;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.team10.recipes.R;
import com.team10.recipes.data.model.ShoppingList;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Used for active lists and, in 11.2, for the archive
public class ShoppingListAdapter extends RecyclerView.Adapter<ShoppingListAdapter.ViewHolder> {

    public interface Listener {
        void onClick(ShoppingList list);
    }

    private final Listener listener;
    private final List<ShoppingList> lists = new ArrayList<>();
    private final SimpleDateFormat dateTimeFormat =
            new SimpleDateFormat("dd.MM.yyyy. HH:mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy.", Locale.getDefault());

    public ShoppingListAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setLists(List<ShoppingList> newLists) {
        lists.clear();
        lists.addAll(newLists);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingList list = lists.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(list.getName());
        holder.tvPermanent.setVisibility(list.isPermanent() ? View.VISIBLE : View.GONE);

        int total = list.getItems().size();
        int purchased = list.getPurchasedCount();
        holder.tvProgress.setText(context.getString(R.string.shopping_progress, purchased, total));
        holder.progress.setMax(Math.max(total, 1));
        holder.progress.setProgress(purchased);

        String info;
        if (list.isArchived() && list.getArchivedAt() != null) {
            info = context.getString(R.string.shopping_archived_on, dateFormat.format(list.getArchivedAt()));
        } else if (list.getPlannedAt() != null) {
            info = context.getString(R.string.shopping_planned_for, dateTimeFormat.format(list.getPlannedAt()));
        } else if (list.getCreatedAt() != null) {
            info = context.getString(R.string.shopping_created_on, dateFormat.format(list.getCreatedAt()));
        } else {
            info = "";
        }
        holder.tvInfo.setText(info);
        holder.tvInfo.setVisibility(info.isEmpty() ? View.GONE : View.VISIBLE);

        holder.itemView.setOnClickListener(v -> listener.onClick(list));
    }

    @Override
    public int getItemCount() {
        return lists.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvPermanent;
        final TextView tvInfo;
        final TextView tvProgress;
        final LinearProgressIndicator progress;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPermanent = itemView.findViewById(R.id.tv_permanent);
            tvInfo = itemView.findViewById(R.id.tv_info);
            tvProgress = itemView.findViewById(R.id.tv_progress);
            progress = itemView.findViewById(R.id.progress);
        }
    }
}