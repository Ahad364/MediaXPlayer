package com.mediax.player.ui.music;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.adapter.SimpleGroupAdapter;
import com.mediax.player.database.entity.PlaylistItemEntity;
import com.mediax.player.databinding.ActivityPlaylistDetailBinding;
import com.mediax.player.model.AudioItem;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.ui.player.MusicPlayerActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlaylistDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PLAYLIST_ID = "extra_playlist_id";
    public static final String EXTRA_PLAYLIST_NAME = "extra_playlist_name";

    private ActivityPlaylistDetailBinding binding;
    private MediaFoundationRepository repository;
    private SimpleGroupAdapter adapter;
    private List<PlaylistItemEntity> currentItems = Collections.emptyList();
    private long playlistId = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MediaXApplication app = (MediaXApplication) getApplication();
        ThemeManager.applyTheme(this, app.getPreferenceManager());
        super.onCreate(savedInstanceState);

        binding = ActivityPlaylistDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        playlistId = getIntent().getLongExtra(EXTRA_PLAYLIST_ID, -1L);
        String name = getIntent().getStringExtra(EXTRA_PLAYLIST_NAME);
        if (name == null) name = getString(R.string.tab_playlists);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(name);
        }

        repository = new MediaFoundationRepository(app, app.getAppExecutors(), app.getDatabase());
        adapter = new SimpleGroupAdapter(row -> {
            for (int i = 0; i < currentItems.size(); i++) {
                if (currentItems.get(i).id == row.id) {
                    showItemOptions(currentItems.get(i), i);
                    break;
                }
            }
        });

        binding.rvPlaylistItems.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPlaylistItems.setAdapter(adapter);

        binding.btnPlayAll.setOnClickListener(v -> playFromIndex(0));
        binding.btnAddSongs.setOnClickListener(v -> showAddSongsDialog());
        binding.btnDeletePlaylist.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.action_delete_playlist)
                    .setMessage(R.string.msg_confirm_delete_playlist)
                    .setPositiveButton(R.string.action_delete, (d, w) -> {
                        repository.deletePlaylist(playlistId);
                        finish();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });

        if (playlistId > 0) {
            repository.observePlaylistItems(playlistId).observe(this, items -> {
                currentItems = items == null ? Collections.emptyList() : items;
                List<SimpleGroupAdapter.GroupRow> rows = new ArrayList<>();
                for (PlaylistItemEntity item : currentItems) {
                    rows.add(new SimpleGroupAdapter.GroupRow(item.id, item.title, getString(R.string.tab_songs), R.drawable.ic_nav_music));
                }
                adapter.submitRows(rows);
                binding.tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }
    }

    private void showItemOptions(PlaylistItemEntity item, int index) {
        String[] opts = {getString(R.string.action_play_now), getString(R.string.action_remove_from_playlist)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(item.title)
                .setItems(opts, (d, which) -> {
                    if (which == 0) playFromIndex(index);
                    else repository.removePlaylistItem(item.id);
                })
                .show();
    }

    private void playFromIndex(int index) {
        if (currentItems.isEmpty()) {
            Toast.makeText(this, R.string.empty_playlist_items, Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayList<String> uris = new ArrayList<>();
        ArrayList<String> titles = new ArrayList<>();
        ArrayList<String> artists = new ArrayList<>();
        ArrayList<String> albums = new ArrayList<>();
        for (PlaylistItemEntity item : currentItems) {
            uris.add(item.mediaUri);
            titles.add(item.title);
            artists.add(getString(R.string.tab_playlists));
            albums.add("MediaX");
        }
        MusicPlayerActivity.launchQueue(this, uris, titles, artists, albums, index);
    }

    private void showAddSongsDialog() {
        repository.loadAllAudioSyncAsync(audioList -> {
            if (audioList.isEmpty()) {
                Toast.makeText(this, R.string.empty_music_message, Toast.LENGTH_SHORT).show();
                return;
            }
            String[] titles = new String[audioList.size()];
            for (int i = 0; i < audioList.size(); i++) {
                AudioItem a = audioList.get(i);
                titles[i] = a.title + " — " + a.artist;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.action_add_songs)
                    .setItems(titles, (d, idx) -> {
                        AudioItem chosen = audioList.get(idx);
                        repository.addTrackToPlaylist(playlistId, chosen.contentUri, chosen.title);
                        Toast.makeText(this, R.string.msg_added_to_playlist, Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
