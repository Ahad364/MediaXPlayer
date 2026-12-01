package com.mediax.player.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.mediax.player.databinding.ItemAudioRowBinding;
import com.mediax.player.model.AudioItem;
import com.mediax.player.utils.TimeFormatter;
public class AudioAdapter extends ListAdapter<AudioItem, AudioAdapter.Holder> {
    public interface OnAudioClickListener { void onAudioClick(@NonNull AudioItem item, int position); }
    public interface OnAudioLongClickListener { void onAudioLongClick(@NonNull AudioItem item); }
    private final OnAudioClickListener listener;
    private OnAudioLongClickListener longListener;
    public AudioAdapter(@NonNull OnAudioClickListener listener) { super(DIFF); this.listener = listener; }
    public void setOnAudioLongClickListener(OnAudioLongClickListener l) { this.longListener = l; }
    private static final DiffUtil.ItemCallback<AudioItem> DIFF = new DiffUtil.ItemCallback<AudioItem>() {
        @Override public boolean areItemsTheSame(@NonNull AudioItem o, @NonNull AudioItem n) { return o.id == n.id; }
        @Override public boolean areContentsTheSame(@NonNull AudioItem o, @NonNull AudioItem n) { return o.contentUri.equals(n.contentUri) && o.title.equals(n.title); }
    };
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p, int vt) { return new Holder(ItemAudioRowBinding.inflate(LayoutInflater.from(p.getContext()), p, false)); }
    @Override public void onBindViewHolder(@NonNull Holder h, int pos) {
        AudioItem item = getItem(pos); h.binding.tvTitle.setText(item.title);
        h.binding.tvArtistAlbum.setText(item.artist + " • " + item.album);
        h.binding.tvDuration.setText(TimeFormatter.formatDuration(item.durationMs));
        h.binding.getRoot().setOnClickListener(v -> listener.onAudioClick(item, h.getBindingAdapterPosition()));
        h.binding.getRoot().setOnLongClickListener(v -> { if (longListener != null) { longListener.onAudioLongClick(item); return true; } return false; });
    }
    static final class Holder extends RecyclerView.ViewHolder { final ItemAudioRowBinding binding; Holder(ItemAudioRowBinding b) { super(b.getRoot()); binding = b; } }
}
