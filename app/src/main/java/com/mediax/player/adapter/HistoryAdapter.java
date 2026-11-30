package com.mediax.player.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.mediax.player.R;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.databinding.ItemHistoryCardBinding;
import com.mediax.player.utils.TimeFormatter;

public class HistoryAdapter extends ListAdapter<MediaHistoryEntity, HistoryAdapter.Holder> {

    public interface OnHistoryClickListener {
        void onHistoryClick(@NonNull MediaHistoryEntity item);
    }

    private final OnHistoryClickListener listener;

    public HistoryAdapter(@NonNull OnHistoryClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<MediaHistoryEntity> DIFF = new DiffUtil.ItemCallback<MediaHistoryEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull MediaHistoryEntity o, @NonNull MediaHistoryEntity n) {
            return o.mediaUri.equals(n.mediaUri);
        }

        @Override
        public boolean areContentsTheSame(@NonNull MediaHistoryEntity o, @NonNull MediaHistoryEntity n) {
            return o.lastPlayedAt == n.lastPlayedAt && o.lastPositionMs == n.lastPositionMs && o.title.equals(n.title);
        }
    };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemHistoryCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        MediaHistoryEntity item = getItem(position);
        holder.binding.tvHistoryTitle.setText(item.title);
        String subtitle = item.mediaType + " • " + TimeFormatter.formatDuration(item.lastPositionMs)
                + " / " + TimeFormatter.formatDuration(item.durationMs);
        holder.binding.tvHistorySubtitle.setText(subtitle);
        holder.binding.ivHistoryIcon.setImageResource(
                "AUDIO".equals(item.mediaType) ? R.drawable.ic_nav_music : R.drawable.ic_nav_video
        );
        holder.binding.getRoot().setOnClickListener(v -> listener.onHistoryClick(item));
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemHistoryCardBinding binding;
        Holder(ItemHistoryCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
