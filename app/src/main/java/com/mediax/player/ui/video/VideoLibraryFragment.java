package com.mediax.player.ui.video;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.mediax.player.R;
import com.mediax.player.databinding.FragmentSectionFoundationBinding;
import com.mediax.player.model.MediaSummary;
import com.mediax.player.viewmodel.MainViewModel;

public class VideoLibraryFragment extends Fragment {

    private FragmentSectionFoundationBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSectionFoundationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.tvSectionTitle.setText(R.string.nav_videos);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        vm.getMediaSummary().observe(getViewLifecycleOwner(), result -> {
            if (binding == null || !result.isSuccess() || result.getData() == null) return;
            MediaSummary s = result.getData();
            binding.tvSectionSubtitle.setText(getString(R.string.section_videos_summary, s.getVideoCount()));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
