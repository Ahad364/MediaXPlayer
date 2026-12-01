package com.mediax.player.adapter;
import android.view.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.RecyclerView;
import com.mediax.player.databinding.ItemOnboardingPageBinding;
import java.util.List;
public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.Holder> {
    public static final class Page { @StringRes public final int titleRes, descRes; @DrawableRes public final int iconRes; public Page(@StringRes int t, @StringRes int d, @DrawableRes int i) { titleRes = t; descRes = d; iconRes = i; } }
    private final List<Page> pages;
    public OnboardingAdapter(@NonNull List<Page> pages) { this.pages = pages; }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p, int vt) { return new Holder(ItemOnboardingPageBinding.inflate(LayoutInflater.from(p.getContext()), p, false)); }
    @Override public void onBindViewHolder(@NonNull Holder h, int pos) { Page p = pages.get(pos); h.binding.ivSlideIcon.setImageResource(p.iconRes); h.binding.tvSlideTitle.setText(p.titleRes); h.binding.tvSlideDesc.setText(p.descRes); }
    @Override public int getItemCount() { return pages.size(); }
    static final class Holder extends RecyclerView.ViewHolder { final ItemOnboardingPageBinding binding; Holder(ItemOnboardingPageBinding b) { super(b.getRoot()); binding = b; } }
}
