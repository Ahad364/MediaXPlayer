package com.mediax.player;

import static org.junit.Assert.assertEquals;

import com.mediax.player.video.AudioDelayProcessor;

import org.junit.Test;

public class AudioDelayMathTest {

    @Test
    public void computeByteOffsetForMs_matches48kHzStereo16Bit() {
        // 48000 Hz * 4 bytes/frame (stereo 16-bit) * 0.5 sec = 96000 bytes
        long bytes = AudioDelayProcessor.computeByteOffsetForMs(500L, 48000, 4);
        assertEquals(96000L, bytes);
        assertEquals(0L, AudioDelayProcessor.computeByteOffsetForMs(0L, 48000, 4));
    }
}
