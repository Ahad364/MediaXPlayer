package com.mediax.player.ui.video;
import android.content.Intent;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.R;
import com.mediax.player.adapter.VideoAdapter;
import com.mediax.player.data.*;
import com.mediax.player.databinding.FragmentVideoLibraryBinding;
import com.mediax.player.model.VideoItem;
import com.mediax.player.ui.player.VideoPlayerActivity;
import com.mediax.player.utils.*;
import com.mediax.player.viewmodel.MainViewModel;
import java.util.List;
public class VideoLibraryFragment extends Fragment {
    private FragmentVideoLibraryBinding binding; private MainViewModel viewModel; private VideoAdapter adapter; private boolean isGrid = true; private VideoItem pendingCover;
    private final ActivityResultLauncher<String[]> coverPicker = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
        if (uri != null && pendingCover != null && viewModel != null) viewModel.setCustomVideoCover(pendingCover.contentUri, uri, ok -> { if (isAdded()) Toast.makeText(requireContext(), ok ? R.string.msg_custom_cover_saved : R.string.error_io_failure, Toast.LENGTH_SHORT).show(); });
        pendingCover = null;
    });
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) { binding = FragmentVideoLibraryBinding.inflate(i, c, false); return binding.getRoot(); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState); viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class); isGrid = viewModel.isGridViewEnabled();
        adapter = new VideoAdapter(new VideoAdapter.OnVideoClickListener() { @Override public void onVideoClick(@NonNull VideoItem item) { launchVideo(item, false); } @Override public void onVideoOptionsClick(@NonNull VideoItem item) { showOptions(item); } });
        applyLayout(); binding.rvVideos.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refreshMediaSummary());
        binding.btnToggleView.setOnClickListener(v -> { isGrid = !isGrid; viewModel.setGridViewEnabled(isGrid); applyLayout(); });
        binding.btnSort.setOnClickListener(v -> showSortDialog());
        binding.chipGroupFilters.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) { viewModel.setVideoFilterMode(PreferenceManager.FILTER_ALL); return; }
            int id = ids.get(0);
            if (id == R.id.chip_filter_720) viewModel.setVideoFilterMode(PreferenceManager.FILTER_HD_720);
            else if (id == R.id.chip_filter_1080) viewModel.setVideoFilterMode(PreferenceManager.FILTER_FHD_1080);
            else if (id == R.id.chip_filter_4k) viewModel.setVideoFilterMode(PreferenceManager.FILTER_UHD_4K);
            else if (id == R.id.chip_filter_short) viewModel.setVideoFilterMode(PreferenceManager.FILTER_SHORT);
            else if (id == R.id.chip_filter_long) viewModel.setVideoFilterMode(PreferenceManager.FILTER_LONG);
            else if (id == R.id.chip_filter_favorites) viewModel.setVideoFilterMode(PreferenceManager.FILTER_FAVORITES);
            else viewModel.setVideoFilterMode(PreferenceManager.FILTER_ALL);
        });
        binding.etSearchVideos.addTextChangedListener(new TextWatcher() { @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {} @Override public void onTextChanged(CharSequence s, int a, int b, int c) { viewModel.setVideoSearchQuery(s == null ? "" : s.toString()); } @Override public void afterTextChanged(Editable s) {} });
        viewModel.getVideos().observe(getViewLifecycleOwner(), this::renderVideos);
    }
    private void showOptions(@NonNull VideoItem item) {
        String[] opts = {getString(R.string.action_play_from_start), getString(R.string.action_set_custom_cover), getString(R.string.action_remove_custom_cover), getString(R.string.action_toggle_favorite), getString(R.string.label_video_info)};
        new MaterialAlertDialogBuilder(requireContext()).setTitle(item.title).setItems(opts, (d, w) -> {
            if (w == 0) launchVideo(item, true);
            else if (w == 1) { pendingCover = item; coverPicker.launch(new String[]{"image/*"}); }
            else if (w == 2) viewModel.removeCustomVideoCover(item.contentUri, ok -> Toast.makeText(requireContext(), R.string.msg_custom_cover_removed, Toast.LENGTH_SHORT).show());
            else if (w == 3) viewModel.toggleFavorite(item.contentUri, "VIDEO", item.title, fav -> Toast.makeText(requireContext(), fav ? R.string.msg_added_favorite : R.string.msg_removed_favorite, Toast.LENGTH_SHORT).show());
            else new MaterialAlertDialogBuilder(requireContext()).setTitle(item.title).setMessage("Folder: " + item.folderName + "\nResolution: " + item.width + "x" + item.height + " (" + item.getResolutionTag() + ")\nDuration: " + TimeFormatter.formatDuration(item.durationMs) + "\nSize: " + TimeFormatter.formatFileSize(item.sizeBytes) + "\nMIME: " + item.mimeType).setPositiveButton(android.R.string.ok, null).show();
        }).show();
    }
    private void applyLayout() { if (binding == null) return; adapter.setGridMode(isGrid); binding.rvVideos.setLayoutManager(isGrid ? new GridLayoutManager(requireContext(), ResponsiveUtils.calculateVideoGridSpan(requireContext())) : new LinearLayoutManager(requireContext())); binding.btnToggleView.setIconResource(isGrid ? R.drawable.ic_list_view : R.drawable.ic_grid_view); }
    private void renderVideos(@NonNull Result<List<VideoItem>> r) {
        if (binding == null) return; binding.swipeRefresh.setRefreshing(r.isLoading());
        if (r.isError()) { binding.tvEmptyState.setVisibility(View.VISIBLE); binding.tvEmptyState.setText(r.getErrorMessage()); binding.rvVideos.setVisibility(View.GONE); return; }
        List<VideoItem> items = r.getData();
        if (items == null || items.isEmpty()) { binding.rvVideos.setVisibility(View.GONE); binding.tvEmptyState.setVisibility(View.VISIBLE); binding.tvEmptyState.setText(PermissionManager.hasVideoPermission(requireContext()) ? R.string.empty_videos_message : R.string.permission_media_rationale_short); }
        else { binding.tvEmptyState.setVisibility(View.GONE); binding.rvVideos.setVisibility(View.VISIBLE); adapter.submitList(items); }
    }
    private void showSortDialog() {
        String[] labels = {getString(R.string.sort_date_newest), getString(R.string.sort_name_az), getString(R.string.sort_size_largest), getString(R.string.sort_duration_longest)};
        String[] keys = {PreferenceManager.SORT_DATE_DESC, PreferenceManager.SORT_NAME_ASC, PreferenceManager.SORT_SIZE_DESC, PreferenceManager.SORT_DURATION_DESC};
        int checked = 0; for (int i = 0; i < keys.length; i++) if (keys[i].equals(viewModel.getVideoSortOrder())) checked = i;
        new MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.action_sort_by).setSingleChoiceItems(labels, checked, (d, w) -> { viewModel.setVideoSortOrder(keys[w]); d.dismiss(); }).show();
    }
    private void launchVideo(@NonNull VideoItem item, boolean startZero) {
        Intent intent = new Intent(requireContext(), VideoPlayerActivity.class);
        intent.putExtra(VideoPlayerActivity.EXTRA_URI, item.contentUri); intent.putExtra(VideoPlayerActivity.EXTRA_TITLE, item.title);
        intent.putExtra(VideoPlayerActivity.EXTRA_DURATION_MS, item.durationMs); intent.putExtra(VideoPlayerActivity.EXTRA_RESOLUTION, item.getResolutionTag());
        intent.putExtra(VideoPlayerActivity.EXTRA_SIZE_BYTES, item.sizeBytes); if (startZero) intent.putExtra(VideoPlayerActivity.EXTRA_RESUME_MS, 0L); startActivity(intent);
    }
    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
