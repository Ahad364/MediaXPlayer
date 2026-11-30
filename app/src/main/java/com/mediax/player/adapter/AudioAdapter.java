package com.mediax.player.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.mediax.player.databinding.ItemAudioRowBinding;
import com.mediax.player.model.AudioItem;
import com.mediax.player.utils.TimeFormatter;

public class AudioAdapter extends ListAdapter<AudioItem, AudioAdapter.Holder> {

    public interface OnAudioClickListener {
        void onAudioClick(@NonNull AudioItem item, int position);
    }

    private final OnAudioClickListener listener;

    public AudioAdapter(@NonNull OnAudioClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<AudioItem> DIFF = new DiffUtil.ItemCallback<AudioItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull AudioItem o, @NonNull AudioItem n) {
            return o.id == n.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull AudioItem o, @NonNull AudioItem n) {
            return o.contentUri.equals(n.contentUri) && o.title.equals(n.title);
        }
    };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemAudioRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        AudioItem item = getItem(position);
        holder.binding.tvTitle.setText(item.title);
        holder.binding.tvArtistAlbum.setText(item.artist + " • " + item.album);
        holder.binding.tvDuration.setText(TimeFormatter.formatDuration(item.durationMs));
        holder.binding.getRoot().setOnClickListener(v -> listener.onAudioClick(item, holder.getBindingAdapterPosition()));
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemAudioRowBinding binding;
        Holder(ItemAudioRowBinding b) {
            super(b.getRoot());
            this.binding = b;
        }
    }
}
