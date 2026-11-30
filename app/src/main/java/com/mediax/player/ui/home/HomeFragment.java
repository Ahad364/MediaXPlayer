package com.mediax.player.ui.home;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.*;
import com.mediax.player.adapter.HistoryAdapter;
import com.mediax.player.data.*;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.databinding.FragmentHomeBinding;
import com.mediax.player.model.MediaSummary;
import com.mediax.player.ui.MainActivity;
import com.mediax.player.ui.player.*;
import com.mediax.player.ui.settings.ThemesActivity;
import com.mediax.player.utils.PermissionManager;
import com.mediax.player.viewmodel.MainViewModel;
import java.util.List;
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private MainViewModel viewModel;
    private HistoryAdapter historyAdapter;
    private final ActivityResultLauncher<String[]> mediaPermLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), r -> { if (viewModel != null) viewModel.refreshMediaSummary(); });
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) { binding = FragmentHomeBinding.inflate(i, c, false); return binding.getRoot(); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        historyAdapter = new HistoryAdapter(this::openHistoryItem);
        binding.rvRecentHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentHistory.setAdapter(historyAdapter);
        binding.btnGrantPermission.setOnClickListener(v -> requestMediaAccess());
        binding.chipQuickVideos.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateToTab(R.id.nav_video));
        binding.chipQuickMusic.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateToTab(R.id.nav_music));
        binding.chipQuickFolders.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateToTab(R.id.nav_folder));
        binding.chipQuickThemes.setOnClickListener(v -> startActivity(new Intent(requireContext(), ThemesActivity.class)));
        viewModel.getMediaSummary().observe(getViewLifecycleOwner(), this::renderSummary);
        viewModel.observeFavoritesCount().observe(getViewLifecycleOwner(), c -> { if (binding != null) binding.tvFavoritesCount.setText(String.valueOf(c == null ? 0 : c)); });
        viewModel.observeRecentHistory().observe(getViewLifecycleOwner(), this::renderHistory);
    }
    @Override public void onResume() {
        super.onResume();
        if (binding == null) return;
        PreferenceManager prefs = ((MediaXApplication) requireActivity().getApplication()).getPreferenceManager();
        binding.layoutStatsSection.setVisibility(prefs.isShowHomeStats() ? View.VISIBLE : View.GONE);
        binding.layoutQuickActions.setVisibility(prefs.isShowHomeQuickActions() ? View.VISIBLE : View.GONE);
        binding.layoutRecentSection.setVisibility(prefs.isShowHomeRecent() ? View.VISIBLE : View.GONE);
    }
    private void renderSummary(@NonNull Result<MediaSummary> result) {
        if (binding == null) return;
        if (result.isLoading()) { binding.progressBar.setVisibility(View.VISIBLE); binding.tvStatusMessage.setText(R.string.status_scanning_library); return; }
        binding.progressBar.setVisibility(View.GONE);
        if (result.isError()) { binding.tvStatusMessage.setText(result.getErrorMessage()); return; }
        MediaSummary s = result.getData();
        if (s == null || !s.hasMediaPermission()) {
            binding.cardPermissionEducation.setVisibility(View.VISIBLE); binding.tvVideoCount.setText("0"); binding.tvAudioCount.setText("0");
            binding.tvStatusMessage.setText(R.string.permission_media_rationale_short);
        } else {
            binding.cardPermissionEducation.setVisibility(View.GONE); binding.tvVideoCount.setText(String.valueOf(s.getVideoCount()));
            binding.tvAudioCount.setText(String.valueOf(s.getAudioCount())); binding.tvStatusMessage.setText(R.string.status_library_ready);
        }
    }
    private void renderHistory(@Nullable List<MediaHistoryEntity> items) {
        if (binding == null) return;
        boolean empty = items == null || items.isEmpty();
        binding.tvEmptyHistory.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvRecentHistory.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (!empty) historyAdapter.submitList(items);
    }
    private void openHistoryItem(@NonNull MediaHistoryEntity item) {
        if ("AUDIO".equals(item.mediaType)) {
            Intent intent = new Intent(requireContext(), MusicPlayerActivity.class);
            intent.putExtra(MusicPlayerActivity.EXTRA_URI, item.mediaUri);
            intent.putExtra(MusicPlayerActivity.EXTRA_TITLE, item.title);
            intent.putExtra(MusicPlayerActivity.EXTRA_ARTIST, getString(R.string.label_recently_played));
            intent.putExtra(MusicPlayerActivity.EXTRA_ALBUM, "MediaX");
            startActivity(intent);
        } else {
            Intent intent = new Intent(requireContext(), VideoPlayerActivity.class);
            intent.putExtra(VideoPlayerActivity.EXTRA_URI, item.mediaUri);
            intent.putExtra(VideoPlayerActivity.EXTRA_TITLE, item.title);
            intent.putExtra(VideoPlayerActivity.EXTRA_RESUME_MS, item.lastPositionMs);
            startActivity(intent);
        }
    }
    private void requestMediaAccess() {
        String[] req = PermissionManager.getRequiredMediaPermissions();
        if (PermissionManager.shouldShowMediaRationale(requireActivity())) {
            new MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.permission_education_title).setMessage(R.string.permission_education_body)
                .setPositiveButton(R.string.action_continue, (d, w) -> mediaPermLauncher.launch(req)).setNegativeButton(android.R.string.cancel, null).show();
        } else mediaPermLauncher.launch(req);
    }
    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
