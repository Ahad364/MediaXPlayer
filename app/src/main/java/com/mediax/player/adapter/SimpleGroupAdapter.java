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
        public final long id;
        @NonNull public final String title;
        @NonNull public final String subtitle;
        @DrawableRes public final int iconRes;

        public GroupRow(@NonNull String title, @NonNull String subtitle, @DrawableRes int iconRes) {
            this(-1L, title, subtitle, iconRes);
        }

        public GroupRow(long id, @NonNull String title, @NonNull String subtitle, @DrawableRes int iconRes) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.iconRes = iconRes;
        }
    }

    public interface OnGroupClickListener { void onGroupClick(@NonNull GroupRow row); }
    private final List<GroupRow> rows = new ArrayList<>();
    private final OnGroupClickListener listener;

    public SimpleGroupAdapter(@NonNull OnGroupClickListener listener) { this.listener = listener; }
    public void submitRows(@NonNull List<GroupRow> newRows) { rows.clear(); rows.addAll(newRows); notifyDataSetChanged(); }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        return new Holder(ItemGroupRowBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder h, int pos) {
        GroupRow row = rows.get(pos);
        h.binding.tvGroupTitle.setText(row.title);
        h.binding.tvGroupSubtitle.setText(row.subtitle);
        h.binding.ivGroupIcon.setImageResource(row.iconRes);
        h.binding.getRoot().setOnClickListener(v -> listener.onGroupClick(row));
    }

    @Override public int getItemCount() { return rows.size(); }
    static final class Holder extends RecyclerView.ViewHolder { final ItemGroupRowBinding binding; Holder(ItemGroupRowBinding b) { super(b.getRoot()); binding = b; } }
}
