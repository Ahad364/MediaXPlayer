package com.mediax.player.ui.music;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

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
import com.mediax.player.database.entity.FavoriteEntity;
import com.mediax.player.database.entity.PlaylistEntity;
import com.mediax.player.databinding.FragmentMusicLibraryBinding;
import com.mediax.player.model.AudioItem;
import com.mediax.player.ui.player.MusicPlayerActivity;
import com.mediax.player.ui.settings.PlaybackStatsActivity;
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
    private List<FavoriteEntity> currentFavorites = Collections.emptyList();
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

        audioAdapter = new AudioAdapter((item, pos) -> launchQueue(currentAudioList, Math.max(0, pos)));
        audioAdapter.setOnAudioLongClickListener(this::showTrackActions);

        groupAdapter = new SimpleGroupAdapter(row -> {
            if (currentTab == 1 || currentTab == 2) {
                binding.etSearchMusic.setText(row.title);
                binding.tabMusicSections.selectTab(binding.tabMusicSections.getTabAt(0));
            } else if (currentTab == 3 && row.id > 0) {
                Intent intent = new Intent(requireContext(), PlaylistDetailActivity.class);
                intent.putExtra(PlaylistDetailActivity.EXTRA_PLAYLIST_ID, row.id);
                intent.putExtra(PlaylistDetailActivity.EXTRA_PLAYLIST_NAME, row.title);
                startActivity(intent);
            } else if (currentTab == 4) {
                for (FavoriteEntity f : currentFavorites) {
                    if (f.title.equals(row.title) && "AUDIO".equals(f.mediaType)) {
                        MusicPlayerActivity.launchSingle(requireContext(), f.mediaUri, f.title, getString(R.string.label_favorites), "MediaX");
                        break;
                    }
                }
            }
        });

        binding.rvMusic.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMusic.setAdapter(audioAdapter);

        binding.btnEqualizerShortcut.setOnClickListener(v -> startActivity(new Intent(requireContext(), EqualizerActivity.class)));
        binding.btnStatsShortcut.setOnClickListener(v -> startActivity(new Intent(requireContext(), PlaybackStatsActivity.class)));
        binding.btnNowPlayingShortcut.setOnClickListener(v -> startActivity(new Intent(requireContext(), MusicPlayerActivity.class)));

        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_songs));
        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_albums));
        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_artists));
        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.tab_playlists));
        binding.tabMusicSections.addTab(binding.tabMusicSections.newTab().setText(R.string.label_favorites));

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
        viewModel.observeFavorites().observe(getViewLifecycleOwner(), favs -> {
            currentFavorites = favs == null ? Collections.emptyList() : favs;
            if (currentTab == 4) renderActiveTab();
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
            for (AudioItem a : currentAudioList) albums.put(a.album, albums.getOrDefault(a.album, 0) + 1);
            List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
            for (Map.Entry<String, Integer> e : albums.entrySet()) {
                rows.add(new SimpleGroupAdapter.GroupRow(e.getKey(), e.getValue() + " tracks", R.drawable.ic_album));
            }
            showGroupRows(rows, R.string.empty_music_message);
        } else if (currentTab == 2) {
            Map<String, Integer> artists = new LinkedHashMap<>();
            for (AudioItem a : currentAudioList) artists.put(a.artist, artists.getOrDefault(a.artist, 0) + 1);
            List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
            for (Map.Entry<String, Integer> e : artists.entrySet()) {
                rows.add(new SimpleGroupAdapter.GroupRow(e.getKey(), e.getValue() + " tracks", R.drawable.ic_artist));
            }
            showGroupRows(rows, R.string.empty_music_message);
        } else if (currentTab == 3) {
            List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
            for (PlaylistEntity p : currentPlaylists) {
                rows.add(new SimpleGroupAdapter.GroupRow(p.id, p.name, p.mediaType + " playlist", R.drawable.ic_playlist));
            }
            showGroupRows(rows, R.string.empty_playlists_message);
        } else {
            List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
            for (FavoriteEntity f : currentFavorites) {
                if ("AUDIO".equals(f.mediaType)) {
                    rows.add(new SimpleGroupAdapter.GroupRow(f.title, getString(R.string.label_favorites), R.drawable.ic_favorite));
                }
            }
            showGroupRows(rows, R.string.empty_favorites_audio);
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

    private void showTrackActions(@NonNull AudioItem item) {
        String[] options = {getString(R.string.action_add_to_playlist), getString(R.string.action_toggle_favorite)};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(item.title)
                .setItems(options, (d, idx) -> {
                    if (idx == 0) showPickPlaylistForTrack(item);
                    else viewModel.toggleFavorite(item.contentUri, "AUDIO", item.title, fav ->
                            Toast.makeText(requireContext(), fav ? R.string.msg_added_favorite : R.string.msg_removed_favorite, Toast.LENGTH_SHORT).show());
                })
                .show();
    }

    private void showPickPlaylistForTrack(@NonNull AudioItem item) {
        if (currentPlaylists.isEmpty()) {
            Toast.makeText(requireContext(), R.string.empty_playlists_message, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] names = new String[currentPlaylists.size()];
        for (int i = 0; i < currentPlaylists.size(); i++) names[i] = currentPlaylists.get(i).name;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_add_to_playlist)
                .setItems(names, (d, idx) -> {
                    viewModel.addTrackToPlaylist(currentPlaylists.get(idx).id, item.contentUri, item.title);
                    Toast.makeText(requireContext(), R.string.msg_added_to_playlist, Toast.LENGTH_SHORT).show();
                })
                .show();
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

    private void launchQueue(@NonNull List<AudioItem> queue, int startIndex) {
        ArrayList<String> uris = new ArrayList<>(queue.size());
        ArrayList<String> titles = new ArrayList<>(queue.size());
        ArrayList<String> artists = new ArrayList<>(queue.size());
        ArrayList<String> albums = new ArrayList<>(queue.size());
        for (AudioItem a : queue) {
            uris.add(a.contentUri);
            titles.add(a.title);
            artists.add(a.artist);
            albums.add(a.album);
        }
        MusicPlayerActivity.launchQueue(requireContext(), uris, titles, artists, albums, startIndex);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
