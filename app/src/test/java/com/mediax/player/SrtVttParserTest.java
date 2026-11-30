package com.mediax.player;

import static org.junit.Assert.*;

import com.mediax.player.video.SrtVttParser;

import org.junit.Test;

import java.util.List;

public class SrtVttParserTest {

    @Test
    public void parseSrt_extractsTimedCuesAndStripsTags() {
        String srt = "1\n00:00:01,000 --> 00:00:03,500\n<i>Hello</i> MediaX\n\n"
                + "2\n00:00:05,000 --> 00:00:07,000\nSecond line\n";
        List<SrtVttParser.TimedCue> cues = SrtVttParser.parse(srt);
        assertEquals(2, cues.size());
        assertEquals(1000L, cues.get(0).startMs);
        assertEquals("Hello MediaX", cues.get(0).text);
    }

    @Test
    public void parseVtt_supportsDelayLookup() {
        String vtt = "WEBVTT\n\n00:02.000 --> 00:04.000\nLine One\n";
        List<SrtVttParser.TimedCue> cues = SrtVttParser.parse(vtt);
        assertEquals(1, cues.size());
        assertEquals("Line One", SrtVttParser.findActiveText(cues, 2500L, 0L));
        // +1000ms delay pushes 2000ms cue to 3000ms
        assertNull(SrtVttParser.findActiveText(cues, 2500L, 1000L));
        assertEquals("Line One", SrtVttParser.findActiveText(cues, 3500L, 1000L));
    }
}
