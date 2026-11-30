package com.mediax.player;
import static org.junit.Assert.assertEquals;
import com.mediax.player.utils.TimeFormatter;
import org.junit.Test;
public class TimeFormatterTest {
    @Test public void durationFormat() { assertEquals("01:05", TimeFormatter.formatDuration(65_000)); assertEquals("1:01:01", TimeFormatter.formatDuration(3_661_000)); }
    @Test public void sizeFormat() { assertEquals("1.0 MB", TimeFormatter.formatFileSize(1024L * 1024L)); }
}
