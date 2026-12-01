package com.mediax.player.adapter;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.mediax.player.databinding.ItemThemeCardBinding;
import com.mediax.player.theme.ThemeRegistry;
import java.util.List;
public class ThemeAdapter extends RecyclerView.Adapter<ThemeAdapter.Holder> {
    public interface OnThemeSelectListener { void onThemeSelected(@NonNull ThemeRegistry.ThemeSpec theme); }
    private final List<ThemeRegistry.ThemeSpec> themes; private final OnThemeSelectListener listener; private final String selectedId;
    public ThemeAdapter(@NonNull List<ThemeRegistry.ThemeSpec> themes, @NonNull String selectedId, @NonNull OnThemeSelectListener listener) { this.themes = themes; this.selectedId = selectedId; this.listener = listener; }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p, int vt) { return new Holder(ItemThemeCardBinding.inflate(LayoutInflater.from(p.getContext()), p, false)); }
    @Override public void onBindViewHolder(@NonNull Holder h, int pos) {
        ThemeRegistry.ThemeSpec spec = themes.get(pos); ItemThemeCardBinding b = h.binding;
        b.tvThemeName.setText(spec.displayName); b.tvThemeMode.setText(spec.isDark ? "Dark" : "Light");
        GradientDrawable sw = new GradientDrawable(); sw.setShape(GradientDrawable.RECTANGLE); sw.setCornerRadius(24f); sw.setColor(spec.surfacePreviewColor); sw.setStroke(6, spec.primaryPreviewColor);
        b.viewThemeSwatch.setBackground(sw);
        GradientDrawable dot = new GradientDrawable(); dot.setShape(GradientDrawable.OVAL); dot.setColor(spec.primaryPreviewColor);
        b.viewAccentDot.setBackground(dot);
        boolean sel = spec.id.equals(selectedId); b.ivSelectedCheck.setVisibility(sel ? View.VISIBLE : View.GONE);
        b.cardTheme.setStrokeWidth(sel ? 4 : 1); b.cardTheme.setStrokeColor(sel ? spec.primaryPreviewColor : 0x33FFFFFF);
        b.getRoot().setOnClickListener(v -> listener.onThemeSelected(spec));
    }
    @Override public int getItemCount() { return themes.size(); }
    static final class Holder extends RecyclerView.ViewHolder { final ItemThemeCardBinding binding; Holder(ItemThemeCardBinding b) { super(b.getRoot()); binding = b; } }
}
