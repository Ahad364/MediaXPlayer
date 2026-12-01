package com.mediax.player;
import static org.junit.Assert.*;
import com.mediax.player.video.SrtVttParser;
import org.junit.Test;
import java.util.List;
public class SrtVttParserTest {
    @Test public void parseSrt() { List<SrtVttParser.TimedCue> c = SrtVttParser.parse("1\n00:00:01,000 --> 00:00:03,500\n<i>Hello</i> MediaX\n"); assertEquals(1, c.size()); assertEquals("Hello MediaX", c.get(0).text); }
    @Test public void delayLookup() { List<SrtVttParser.TimedCue> c = SrtVttParser.parse("WEBVTT\n\n00:02.000 --> 00:04.000\nLine One\n"); assertNull(SrtVttParser.findActiveText(c, 2500L, 1000L)); assertEquals("Line One", SrtVttParser.findActiveText(c, 3500L, 1000L)); }
}
