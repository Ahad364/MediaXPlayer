package com.mediax.player.ui.settings;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.adapter.SimpleGroupAdapter;
import com.mediax.player.database.entity.PlaybackStatEntity;
import com.mediax.player.databinding.ActivityPlaybackStatsBinding;
import com.mediax.player.repository.StatsRepository;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.utils.TimeFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlaybackStatsActivity extends AppCompatActivity {

    private ActivityPlaybackStatsBinding binding;
    private StatsRepository statsRepository;
    private SimpleGroupAdapter dailyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MediaXApplication app = (MediaXApplication) getApplication();
        ThemeManager.applyTheme(this, app.getPreferenceManager());
        super.onCreate(savedInstanceState);

        binding = ActivityPlaybackStatsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_playback_stats);
        }

        statsRepository = new StatsRepository(app.getAppExecutors(), app.getDatabase());
        dailyAdapter = new SimpleGroupAdapter(row -> {});
        binding.rvDailyStats.setLayoutManager(new LinearLayoutManager(this));
        binding.rvDailyStats.setAdapter(dailyAdapter);

        binding.btnResetStats.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.action_reset_stats)
                        .setMessage(R.string.msg_confirm_reset_stats)
                        .setPositiveButton(R.string.action_reset, (d, w) -> statsRepository.resetAllStats())
                        .setNegativeButton(android.R.string.cancel, null)
                        .show()
        );

        statsRepository.observeMonthlyStats().observe(this, rows -> {
            List<PlaybackStatEntity> safeRows = rows == null ? Collections.emptyList() : rows;
            StatsRepository.AggregatedStats weekly = StatsRepository.aggregate(safeRows, 7);
            StatsRepository.AggregatedStats monthly = StatsRepository.aggregate(safeRows, 30);

            binding.tvWeeklySummary.setText(getString(R.string.stats_summary_fmt,
                    TimeFormatter.formatDuration(weekly.videoMs),
                    TimeFormatter.formatDuration(weekly.audioMs),
                    weekly.completedCount));

            binding.tvMonthlySummary.setText(getString(R.string.stats_summary_fmt,
                    TimeFormatter.formatDuration(monthly.videoMs),
                    TimeFormatter.formatDuration(monthly.audioMs),
                    monthly.completedCount));

            List<SimpleGroupAdapter.GroupRow> dayRows = new ArrayList<>();
            for (PlaybackStatEntity e : safeRows) {
                String sub = "Video " + TimeFormatter.formatDuration(e.videoWatchMs)
                        + " • Audio " + TimeFormatter.formatDuration(e.audioListenMs)
                        + " • " + e.tracksCompleted + " completed";
                dayRows.add(new SimpleGroupAdapter.GroupRow(e.statDate, sub, R.drawable.ic_bar_chart));
            }
            dailyAdapter.submitRows(dayRows);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
