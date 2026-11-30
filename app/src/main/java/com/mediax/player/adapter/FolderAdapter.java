package com.mediax.player.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.mediax.player.databinding.ItemFolderRowBinding;
import com.mediax.player.model.FolderItem;
import com.mediax.player.utils.TimeFormatter;

public class FolderAdapter extends ListAdapter<FolderItem, FolderAdapter.Holder> {

    public interface OnFolderClickListener {
        void onFolderClick(@NonNull FolderItem item);
    }

    private final OnFolderClickListener listener;

    public FolderAdapter(@NonNull OnFolderClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<FolderItem> DIFF = new DiffUtil.ItemCallback<FolderItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull FolderItem o, @NonNull FolderItem n) {
            return o.bucketId.equals(n.bucketId);
        }

        @Override
        public boolean areContentsTheSame(@NonNull FolderItem o, @NonNull FolderItem n) {
            return o.videoCount == n.videoCount && o.audioCount == n.audioCount && o.totalSizeBytes == n.totalSizeBytes;
        }
    };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemFolderRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        FolderItem item = getItem(position);
        holder.binding.tvFolderName.setText(item.name);
        holder.binding.tvFolderMeta.setText(
                item.videoCount + " videos • " + item.audioCount + " audio • " + TimeFormatter.formatFileSize(item.totalSizeBytes)
        );
        holder.binding.getRoot().setOnClickListener(v -> listener.onFolderClick(item));
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemFolderRowBinding binding;
        Holder(ItemFolderRowBinding b) {
            super(b.getRoot());
            this.binding = b;
        }
    }
}
