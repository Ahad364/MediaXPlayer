package com.mediax.player;

import static org.junit.Assert.*;

import com.mediax.player.database.entity.PlaybackStatEntity;
import com.mediax.player.music.LyricsManager;
import com.mediax.player.repository.StatsRepository;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class LyricsAndStatsTest {

    @Test
    public void parseLrc_parsesTimestampsAndFindsActiveLine() {
        String lrc = "[00:10.50]First verse\n[00:25.00]Chorus line\n";
        List<LyricsManager.LyricLine> lines = LyricsManager.parseLrc(lrc);
        assertEquals(2, lines.size());
        assertEquals(10_500L, lines.get(0).timeMs);
        assertEquals(0, LyricsManager.findActiveLineIndex(lines, 15_000L));
        assertEquals(1, LyricsManager.findActiveLineIndex(lines, 30_000L));
    }

    @Test
    public void statsAggregate_sumsUpToRequestedDays() {
        PlaybackStatEntity d1 = new PlaybackStatEntity();
        d1.statDate = "2026-12-01"; d1.videoWatchMs = 1000L; d1.audioListenMs = 2000L; d1.tracksCompleted = 3;
        PlaybackStatEntity d2 = new PlaybackStatEntity();
        d2.statDate = "2026-11-30"; d2.videoWatchMs = 500L; d2.audioListenMs = 1500L; d2.tracksCompleted = 2;

        StatsRepository.AggregatedStats agg = StatsRepository.aggregate(Arrays.asList(d1, d2), 7);
        assertEquals(1500L, agg.videoMs);
        assertEquals(3500L, agg.audioMs);
        assertEquals(5, agg.completedCount);
    }
}
