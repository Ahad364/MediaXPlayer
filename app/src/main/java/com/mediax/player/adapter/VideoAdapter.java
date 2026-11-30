package com.mediax.player.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.mediax.player.R;
import com.mediax.player.data.AppExecutors;
import com.mediax.player.databinding.ItemVideoGridBinding;
import com.mediax.player.databinding.ItemVideoListBinding;
import com.mediax.player.media.ThumbnailLoader;
import com.mediax.player.model.VideoItem;
import com.mediax.player.utils.TimeFormatter;

public class VideoAdapter extends ListAdapter<VideoItem, RecyclerView.ViewHolder> {

    public interface OnVideoClickListener {
        void onVideoClick(@NonNull VideoItem item);
        void onVideoOptionsClick(@NonNull VideoItem item);
    }

    private static final int TYPE_GRID = 1;
    private static final int TYPE_LIST = 2;

    private final OnVideoClickListener listener;
    private boolean gridMode = true;

    public VideoAdapter(@NonNull OnVideoClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public void setGridMode(boolean gridMode) {
        if (this.gridMode != gridMode) {
            this.gridMode = gridMode;
            notifyDataSetChanged();
        }
    }

    @Override
    public int getItemViewType(int position) {
        return gridMode ? TYPE_GRID : TYPE_LIST;
    }

    private static final DiffUtil.ItemCallback<VideoItem> DIFF = new DiffUtil.ItemCallback<VideoItem>() {
        @Override public boolean areItemsTheSame(@NonNull VideoItem o, @NonNull VideoItem n) { return o.id == n.id; }
        @Override public boolean areContentsTheSame(@NonNull VideoItem o, @NonNull VideoItem n) {
            return o.contentUri.equals(n.contentUri) && o.title.equals(n.title) && o.sizeBytes == n.sizeBytes;
        }
    };

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_GRID) return new GridHolder(ItemVideoGridBinding.inflate(inflater, parent, false));
        return new ListHolder(ItemVideoListBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        VideoItem item = getItem(position);
        ThumbnailLoader loader = ThumbnailLoader.getInstance(AppExecutors.getInstance());
        if (holder instanceof GridHolder) {
            ItemVideoGridBinding b = ((GridHolder) holder).binding;
            b.tvTitle.setText(item.title);
            b.tvDuration.setText(TimeFormatter.formatDuration(item.durationMs));
            b.tvResolution.setText(item.getResolutionTag());
            b.tvMeta.setText(item.folderName + " • " + TimeFormatter.formatFileSize(item.sizeBytes));
            loader.loadVideoThumbnail(b.getRoot().getContext(), b.ivThumb, item.id, item.contentUri, R.drawable.ic_nav_video);
            b.getRoot().setOnClickListener(v -> listener.onVideoClick(item));
            b.getRoot().setOnLongClickListener(v -> {
                listener.onVideoOptionsClick(item);
                return true;
            });
        } else if (holder instanceof ListHolder) {
            ItemVideoListBinding b = ((ListHolder) holder).binding;
            b.tvTitle.setText(item.title);
            b.tvMeta.setText(item.getResolutionTag() + " • " + TimeFormatter.formatDuration(item.durationMs)
                    + " • " + TimeFormatter.formatFileSize(item.sizeBytes));
            b.tvFolder.setText(item.folderName);
            loader.loadVideoThumbnail(b.getRoot().getContext(), b.ivThumb, item.id, item.contentUri, R.drawable.ic_nav_video);
            b.getRoot().setOnClickListener(v -> listener.onVideoClick(item));
            b.getRoot().setOnLongClickListener(v -> {
                listener.onVideoOptionsClick(item);
                return true;
            });
        }
    }

    static final class GridHolder extends RecyclerView.ViewHolder {
        final ItemVideoGridBinding binding;
        GridHolder(ItemVideoGridBinding b) { super(b.getRoot()); this.binding = b; }
    }

    static final class ListHolder extends RecyclerView.ViewHolder {
        final ItemVideoListBinding binding;
        ListHolder(ItemVideoListBinding b) { super(b.getRoot()); this.binding = b; }
    }
}
