package com.mediax.player.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mediax.player.databinding.ItemGroupRowBinding;

import java.util.ArrayList;
import java.util.List;

public class SimpleGroupAdapter extends RecyclerView.Adapter<SimpleGroupAdapter.Holder> {

    public static final class GroupRow {
        public final String title;
        public final String subtitle;
        @DrawableRes public final int iconRes;

        public GroupRow(@NonNull String title, @NonNull String subtitle, @DrawableRes int iconRes) {
            this.title = title;
            this.subtitle = subtitle;
            this.iconRes = iconRes;
        }
    }

    public interface OnGroupClickListener {
        void onGroupClick(@NonNull GroupRow row);
    }

    private final List<GroupRow> rows = new ArrayList<>();
    private final OnGroupClickListener listener;

    public SimpleGroupAdapter(@NonNull OnGroupClickListener listener) {
        this.listener = listener;
    }

    public void submitRows(@NonNull List<GroupRow> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemGroupRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        GroupRow row = rows.get(position);
        holder.binding.tvGroupTitle.setText(row.title);
        holder.binding.tvGroupSubtitle.setText(row.subtitle);
        holder.binding.ivGroupIcon.setImageResource(row.iconRes);
        holder.binding.getRoot().setOnClickListener(v -> listener.onGroupClick(row));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemGroupRowBinding binding;
        Holder(ItemGroupRowBinding b) {
            super(b.getRoot());
            this.binding = b;
        }
    }
}
