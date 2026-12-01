package com.mediax.player;
import static org.junit.Assert.assertEquals;
import com.mediax.player.video.AudioDelayProcessor;
import org.junit.Test;
public class AudioDelayMathTest {
    @Test public void byteOffset() { assertEquals(96000L, AudioDelayProcessor.computeByteOffsetForMs(500L, 48000, 4)); }
}
