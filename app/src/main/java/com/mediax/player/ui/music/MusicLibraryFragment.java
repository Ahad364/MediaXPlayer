package com.mediax.player.ui.music;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.mediax.player.R;
import com.mediax.player.adapter.AudioAdapter;
import com.mediax.player.adapter.SimpleGroupAdapter;
import com.mediax.player.data.Result;
import com.mediax.player.database.entity.PlaylistEntity;
import com.mediax.player.databinding.FragmentMusicLibraryBinding;
import com.mediax.player.model.AudioItem;
import com.mediax.player.ui.player.MusicPlayerActivity;
import com.mediax.player.utils.PermissionManager;
import com.mediax.player.viewmodel.MainViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MusicLibraryFragment extends Fragment {

    private FragmentMusicLibraryBinding binding;
    private MainViewModel viewModel;
    private AudioAdapter audioAdapter;
    private SimpleGroupAdapter groupAdapter;

    private List<AudioItem> currentAudioList = Collections.emptyList();
    private List<PlaylistEntity> currentPlaylists = Collections.emptyList();
    private int currentTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMusicLibraryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        audioAdapter = new AudioAdapter((item, pos) -> launchAudio(item));
        groupAdapter = new SimpleGroupAdapter(row -> {
            if (currentTab == 1 || currentTab == 2) {
                binding.etSearchMusic.setText(row.title);
                binding.tabMusicSections.selectTab(binding.tabMusicSections.getTabAt(0));
            }
        });

        binding.rvMusic.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMusic.setAdapter(audioAdapter);

        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_songs));
        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_albums));
        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_artists));
        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_playlists));

        binding.tabMusicSections.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                renderActiveTab();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        binding.etSearchMusic.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setAudioSearchQuery(s == null ? "" : s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.fabNewPlaylist.setOnClickListener(v -> showCreatePlaylistDialog());
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refreshMediaSummary());

        viewModel.getAudioTracks().observe(getViewLifecycleOwner(), this::onAudioLoaded);
        viewModel.observePlaylists().observe(getViewLifecycleOwner(), playlists -> {
            currentPlaylists = playlists == null ? Collections.emptyList() : playlists;
            if (currentTab == 3) renderActiveTab();
        });
    }

    private void onAudioLoaded(@NonNull Result<List<AudioItem>> result) {
        if (binding == null) return;
        binding.swipeRefresh.setRefreshing(result.isLoading());
        if (result.isSuccess() && result.getData() != null) {
            currentAudioList = result.getData();
            renderActiveTab();
        } else if (result.isError()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setText(result.getErrorMessage());
        }
    }

    private void renderActiveTab() {
        if (binding == null) return;
        binding.fabNewPlaylist.setVisibility(currentTab == 3 ? View.VISIBLE : View.GONE);

        if (currentTab == 0) {
            binding.rvMusic.setAdapter(audioAdapter);
            audioAdapter.submitList(currentAudioList);
            boolean empty = currentAudioList.isEmpty();
            binding.rvMusic.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.tvEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.tvEmptyState.setText(PermissionManager.hasAudioPermission(requireContext())
                    ? R.string.empty_music_message
                    : R.string.permission_media_rationale_short);
        } else if (currentTab == 1) {
            Map<String, Integer> albums = new LinkedHashMap<>();
            for (AudioItem a : currentAudioList) {
                albums.put(a.album, albums.getOrDefault(a.album, 0) + 1);
            }
            List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
            for (Map.Entry<String, Integer> e : albums.entrySet()) {
                rows.add(new SimpleGroupAdapter.GroupRow(e.getKey(), e.getValue() + " tracks", R.drawable.ic_album));
            }
            showGroupRows(rows, R.string.empty_music_message);
        } else if (currentTab == 2) {
            Map<String, Integer> artists = new LinkedHashMap<>();
            for (AudioItem a : currentAudioList) {
                artists.put(a.artist, artists.getOrDefault(a.artist, 0) + 1);
            }
            List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
            for (Map.Entry<String, Integer> e : artists.entrySet()) {
                rows.add(new SimpleGroupAdapter.GroupRow(e.getKey(), e.getValue() + " tracks", R.drawable.ic_artist));
            }
            showGroupRows(rows, R.string.empty_music_message);
        } else {
            List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
            for (PlaylistEntity p : currentPlaylists) {
                rows.add(new SimpleGroupAdapter.GroupRow(p.name, p.mediaType + " playlist", R.drawable.ic_playlist));
            }
            showGroupRows(rows, R.string.empty_playlists_message);
        }
    }

    private void showGroupRows(@NonNull List<SimpleGroupAdapter.GroupRow> rows, int emptyMsgRes) {
        binding.rvMusic.setAdapter(groupAdapter);
        groupAdapter.submitRows(rows);
        boolean empty = rows.isEmpty();
        binding.rvMusic.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.tvEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.tvEmptyState.setText(emptyMsgRes);
    }

    private void showCreatePlaylistDialog() {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.hint_playlist_name);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_create_playlist)
                .setView(input)
                .setPositiveButton(R.string.action_create, (d, w) -> viewModel.createPlaylist(input.getText().toString()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void launchAudio(@NonNull AudioItem item) {
        Intent intent = new Intent(requireContext(), MusicPlayerActivity.class);
        intent.putExtra(MusicPlayerActivity.EXTRA_URI, item.contentUri);
        intent.putExtra(MusicPlayerActivity.EXTRA_TITLE, item.title);
        intent.putExtra(MusicPlayerActivity.EXTRA_ARTIST, item.artist);
        intent.putExtra(MusicPlayerActivity.EXTRA_ALBUM, item.album);
        intent.putExtra(MusicPlayerActivity.EXTRA_DURATION_MS, item.durationMs);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
