package com.mediax.player.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.mediax.player.databinding.ItemOnboardingPageBinding;

import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.Holder> {

    public static final class Page {
        @StringRes public final int titleRes;
        @StringRes public final int descRes;
        @DrawableRes public final int iconRes;

        public Page(@StringRes int titleRes, @StringRes int descRes, @DrawableRes int iconRes) {
            this.titleRes = titleRes;
            this.descRes = descRes;
            this.iconRes = iconRes;
        }
    }

    private final List<Page> pages;

    public OnboardingAdapter(@NonNull List<Page> pages) {
        this.pages = pages;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemOnboardingPageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Page page = pages.get(position);
        holder.binding.ivSlideIcon.setImageResource(page.iconRes);
        holder.binding.tvSlideTitle.setText(page.titleRes);
        holder.binding.tvSlideDesc.setText(page.descRes);
    }

    @Override
    public int getItemCount() {
        return pages.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemOnboardingPageBinding binding;
        Holder(ItemOnboardingPageBinding b) {
            super(b.getRoot());
            this.binding = b;
        }
    }
}
