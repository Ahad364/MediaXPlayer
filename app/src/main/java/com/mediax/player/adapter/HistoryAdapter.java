package com.mediax.player.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.mediax.player.R;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.databinding.ItemHistoryCardBinding;
import com.mediax.player.utils.TimeFormatter;
public class HistoryAdapter extends ListAdapter<MediaHistoryEntity, HistoryAdapter.Holder> {
    public interface OnHistoryClickListener { void onHistoryClick(@NonNull MediaHistoryEntity item); }
    private final OnHistoryClickListener listener;
    public HistoryAdapter(@NonNull OnHistoryClickListener listener) { super(DIFF); this.listener = listener; }
    private static final DiffUtil.ItemCallback<MediaHistoryEntity> DIFF = new DiffUtil.ItemCallback<MediaHistoryEntity>() {
        @Override public boolean areItemsTheSame(@NonNull MediaHistoryEntity o, @NonNull MediaHistoryEntity n) { return o.mediaUri.equals(n.mediaUri); }
        @Override public boolean areContentsTheSame(@NonNull MediaHistoryEntity o, @NonNull MediaHistoryEntity n) { return o.lastPlayedAt == n.lastPlayedAt && o.lastPositionMs == n.lastPositionMs && o.title.equals(n.title); }
    };
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p, int vt) { return new Holder(ItemHistoryCardBinding.inflate(LayoutInflater.from(p.getContext()), p, false)); }
    @Override public void onBindViewHolder(@NonNull Holder h, int pos) {
        MediaHistoryEntity item = getItem(pos); h.binding.tvHistoryTitle.setText(item.title);
        h.binding.tvHistorySubtitle.setText(item.mediaType + " • " + TimeFormatter.formatDuration(item.lastPositionMs) + " / " + TimeFormatter.formatDuration(item.durationMs));
        h.binding.ivHistoryIcon.setImageResource("AUDIO".equals(item.mediaType) ? R.drawable.ic_nav_music : R.drawable.ic_nav_video);
        h.binding.getRoot().setOnClickListener(v -> listener.onHistoryClick(item));
    }
    static final class Holder extends RecyclerView.ViewHolder { final ItemHistoryCardBinding binding; Holder(ItemHistoryCardBinding b) { super(b.getRoot()); binding = b; } }
}
