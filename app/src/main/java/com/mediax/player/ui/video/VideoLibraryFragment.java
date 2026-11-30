package com.mediax.player.ui.video;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.R;
import com.mediax.player.adapter.VideoAdapter;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.data.Result;
import com.mediax.player.databinding.FragmentVideoLibraryBinding;
import com.mediax.player.model.VideoItem;
import com.mediax.player.ui.player.VideoPlayerActivity;
import com.mediax.player.utils.PermissionManager;
import com.mediax.player.utils.ResponsiveUtils;
import com.mediax.player.utils.TimeFormatter;
import com.mediax.player.viewmodel.MainViewModel;

import java.util.List;

public class VideoLibraryFragment extends Fragment {

    private FragmentVideoLibraryBinding binding;
    private MainViewModel viewModel;
    private VideoAdapter adapter;
    private boolean isGrid = true;
    private VideoItem pendingCoverTarget;

    private final ActivityResultLauncher<String[]> coverPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null && pendingCoverTarget != null && viewModel != null) {
                    viewModel.setCustomVideoCover(pendingCoverTarget.contentUri, uri, ok -> {
                        if (isAdded()) {
                            Toast.makeText(requireContext(),
                                    ok ? R.string.msg_custom_cover_saved : R.string.error_io_failure,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                pendingCoverTarget = null;
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentVideoLibraryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        isGrid = viewModel.isGridViewEnabled();

        adapter = new VideoAdapter(new VideoAdapter.OnVideoClickListener() {
            @Override public void onVideoClick(@NonNull VideoItem item) { launchVideo(item, false); }
            @Override public void onVideoOptionsClick(@NonNull VideoItem item) { showVideoOptions(item); }
        });
        applyLayoutManager();
        binding.rvVideos.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refreshMediaSummary());
        binding.btnToggleView.setOnClickListener(v -> {
            isGrid = !isGrid;
            viewModel.setGridViewEnabled(isGrid);
            applyLayoutManager();
        });
        binding.btnSort.setOnClickListener(v -> showSortDialog());

        setupFilterChips();

        binding.etSearchVideos.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setVideoSearchQuery(s == null ? "" : s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        viewModel.getVideos().observe(getViewLifecycleOwner(), this::renderVideos);
    }

    private void setupFilterChips() {
        binding.chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                viewModel.setVideoFilterMode(PreferenceManager.FILTER_ALL);
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chip_filter_720) viewModel.setVideoFilterMode(PreferenceManager.FILTER_HD_720);
            else if (id == R.id.chip_filter_1080) viewModel.setVideoFilterMode(PreferenceManager.FILTER_FHD_1080);
            else if (id == R.id.chip_filter_4k) viewModel.setVideoFilterMode(PreferenceManager.FILTER_UHD_4K);
            else if (id == R.id.chip_filter_short) viewModel.setVideoFilterMode(PreferenceManager.FILTER_SHORT);
            else if (id == R.id.chip_filter_long) viewModel.setVideoFilterMode(PreferenceManager.FILTER_LONG);
            else if (id == R.id.chip_filter_favorites) viewModel.setVideoFilterMode(PreferenceManager.FILTER_FAVORITES);
            else viewModel.setVideoFilterMode(PreferenceManager.FILTER_ALL);
        });
    }

    private void showVideoOptions(@NonNull VideoItem item) {
        String[] options = {
                getString(R.string.action_play_from_start),
                getString(R.string.action_set_custom_cover),
                getString(R.string.action_remove_custom_cover),
                getString(R.string.action_toggle_favorite),
                getString(R.string.label_video_info)
        };
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(item.title)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        launchVideo(item, true);
                    } else if (which == 1) {
                        pendingCoverTarget = item;
                        coverPickerLauncher.launch(new String[]{"image/*"});
                    } else if (which == 2) {
                        viewModel.removeCustomVideoCover(item.contentUri, ok ->
                                Toast.makeText(requireContext(), R.string.msg_custom_cover_removed, Toast.LENGTH_SHORT).show());
                    } else if (which == 3) {
                        viewModel.toggleFavorite(item.contentUri, "VIDEO", item.title, fav ->
                                Toast.makeText(requireContext(),
                                        fav ? R.string.msg_added_favorite : R.string.msg_removed_favorite,
                                        Toast.LENGTH_SHORT).show());
                    } else if (which == 4) {
                        String info = "Folder: " + item.folderName
                                + "\nResolution: " + item.width + "x" + item.height + " (" + item.getResolutionTag() + ")"
                                + "\nDuration: " + TimeFormatter.formatDuration(item.durationMs)
                                + "\nSize: " + TimeFormatter.formatFileSize(item.sizeBytes)
                                + "\nMIME: " + item.mimeType;
                        new MaterialAlertDialogBuilder(requireContext())
                                .setTitle(item.title)
                                .setMessage(info)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    }
                })
                .show();
    }

    private void applyLayoutManager() {
        if (binding == null) return;
        adapter.setGridMode(isGrid);
        binding.rvVideos.setLayoutManager(isGrid
                ? new GridLayoutManager(requireContext(), ResponsiveUtils.calculateVideoGridSpan(requireContext()))
                : new LinearLayoutManager(requireContext()));
        binding.btnToggleView.setIconResource(isGrid ? R.drawable.ic_list_view : R.drawable.ic_grid_view);
    }

    private void renderVideos(@NonNull Result<List<VideoItem>> result) {
        if (binding == null) return;
        binding.swipeRefresh.setRefreshing(result.isLoading());

        if (result.isError()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setText(result.getErrorMessage());
            binding.rvVideos.setVisibility(View.GONE);
            return;
        }

        List<VideoItem> items = result.getData();
        if (items == null || items.isEmpty()) {
            binding.rvVideos.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setText(PermissionManager.hasVideoPermission(requireContext())
                    ? R.string.empty_videos_message
                    : R.string.permission_media_rationale_short);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.rvVideos.setVisibility(View.VISIBLE);
            adapter.submitList(items);
        }
    }

    private void showSortDialog() {
        String[] labels = {
                getString(R.string.sort_date_newest),
                getString(R.string.sort_name_az),
                getString(R.string.sort_size_largest),
                getString(R.string.sort_duration_longest)
        };
        String[] keys = {
                PreferenceManager.SORT_DATE_DESC,
                PreferenceManager.SORT_NAME_ASC,
                PreferenceManager.SORT_SIZE_DESC,
                PreferenceManager.SORT_DURATION_DESC
        };
        String current = viewModel.getVideoSortOrder();
        int checked = 0;
        for (int i = 0; i < keys.length; i++) if (keys[i].equals(current)) checked = i;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_sort_by)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    viewModel.setVideoSortOrder(keys[which]);
                    dialog.dismiss();
                })
                .show();
    }

    private void launchVideo(@NonNull VideoItem item, boolean forceStartZero) {
        Intent intent = new Intent(requireContext(), VideoPlayerActivity.class);
        intent.putExtra(VideoPlayerActivity.EXTRA_URI, item.contentUri);
        intent.putExtra(VideoPlayerActivity.EXTRA_TITLE, item.title);
        intent.putExtra(VideoPlayerActivity.EXTRA_DURATION_MS, item.durationMs);
        intent.putExtra(VideoPlayerActivity.EXTRA_RESOLUTION, item.getResolutionTag());
        intent.putExtra(VideoPlayerActivity.EXTRA_SIZE_BYTES, item.sizeBytes);
        if (forceStartZero) intent.putExtra(VideoPlayerActivity.EXTRA_RESUME_MS, 0L);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
