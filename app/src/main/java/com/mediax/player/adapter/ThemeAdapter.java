package com.mediax.player.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mediax.player.databinding.ItemThemeCardBinding;
import com.mediax.player.theme.ThemeRegistry;

import java.util.List;

public class ThemeAdapter extends RecyclerView.Adapter<ThemeAdapter.Holder> {

    public interface OnThemeSelectListener {
        void onThemeSelected(@NonNull ThemeRegistry.ThemeSpec theme);
    }

    private final List<ThemeRegistry.ThemeSpec> themes;
    private final OnThemeSelectListener listener;
    private String selectedId;

    public ThemeAdapter(@NonNull List<ThemeRegistry.ThemeSpec> themes,
                        @NonNull String selectedId,
                        @NonNull OnThemeSelectListener listener) {
        this.themes = themes;
        this.selectedId = selectedId;
        this.listener = listener;
    }

    public void setSelectedId(@NonNull String selectedId) {
        this.selectedId = selectedId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemThemeCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ThemeRegistry.ThemeSpec spec = themes.get(position);
        ItemThemeCardBinding b = holder.binding;
        b.tvThemeName.setText(spec.displayName);
        b.tvThemeMode.setText(spec.isDark ? "Dark" : "Light");

        GradientDrawable swatch = new GradientDrawable();
        swatch.setShape(GradientDrawable.RECTANGLE);
        swatch.setCornerRadius(24f);
        swatch.setColor(spec.surfacePreviewColor);
        swatch.setStroke(6, spec.primaryPreviewColor);
        b.viewThemeSwatch.setBackground(swatch);

        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(spec.primaryPreviewColor);
        b.viewAccentDot.setBackground(dot);

        boolean isSelected = spec.id.equals(selectedId);
        b.ivSelectedCheck.setVisibility(isSelected ? View.VISIBLE : View.GONE);
        b.cardTheme.setStrokeWidth(isSelected ? 4 : 1);
        b.cardTheme.setStrokeColor(isSelected ? spec.primaryPreviewColor : 0x33FFFFFF);

        b.getRoot().setOnClickListener(v -> listener.onThemeSelected(spec));
    }

    @Override
    public int getItemCount() {
        return themes.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemThemeCardBinding binding;
        Holder(ItemThemeCardBinding b) {
            super(b.getRoot());
            this.binding = b;
        }
    }
}
