package com.mediax.player;

import static org.junit.Assert.assertEquals;
import com.mediax.player.utils.TimeFormatter;
import org.junit.Test;

public class TimeFormatterTest {
    @Test
    public void formatDuration_handlesMinutesAndHours() {
        assertEquals("00:00", TimeFormatter.formatDuration(0));
        assertEquals("01:05", TimeFormatter.formatDuration(65_000));
        assertEquals("1:01:01", TimeFormatter.formatDuration(3_661_000));
    }

    @Test
    public void formatFileSize_formatsBytesAndMegabytes() {
        assertEquals("512 B", TimeFormatter.formatFileSize(512));
        assertEquals("1.0 MB", TimeFormatter.formatFileSize(1024L * 1024L));
    }
}
