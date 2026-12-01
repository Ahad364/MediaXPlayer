package com.mediax.player.video;
import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.audio.BaseAudioProcessor;
import androidx.media3.common.util.UnstableApi;
import java.nio.ByteBuffer;
import java.util.Arrays;
@OptIn(markerClass = UnstableApi.class)
public class AudioDelayProcessor extends BaseAudioProcessor {
    private volatile long delayMs = 0L;
    private long pendingSilenceBytes = 0L, pendingSkipBytes = 0L;
    private final byte[] silenceChunk = new byte[4096];
    public synchronized void setDelayMs(long delayMs) { this.delayMs = Math.max(-2000L, Math.min(2000L, delayMs)); recomputePendingBytes(); }
    public long getDelayMs() { return delayMs; }
    public static long computeByteOffsetForMs(long delayMs, int sampleRate, int bytesPerFrame) {
        if (sampleRate <= 0 || bytesPerFrame <= 0 || delayMs == 0L) return 0L;
        return ((Math.abs(delayMs) * (long) sampleRate) / 1000L) * (long) bytesPerFrame;
    }
    @Override protected AudioFormat onConfigure(AudioFormat fmt) throws UnhandledAudioFormatException {
        if (fmt.encoding != C.ENCODING_PCM_16BIT && fmt.encoding != C.ENCODING_PCM_FLOAT) throw new UnhandledAudioFormatException(fmt);
        return fmt;
    }
    @Override public boolean isActive() { return super.isActive() && delayMs != 0L; }
    @Override protected void onFlush() { recomputePendingBytes(); }
    @Override protected void onReset() { pendingSilenceBytes = 0L; pendingSkipBytes = 0L; }
    private synchronized void recomputePendingBytes() {
        if (inputAudioFormat == null || inputAudioFormat == AudioFormat.NOT_SET) return;
        long off = computeByteOffsetForMs(delayMs, inputAudioFormat.sampleRate, inputAudioFormat.bytesPerFrame);
        if (delayMs > 0L) { pendingSilenceBytes = off; pendingSkipBytes = 0L; } else if (delayMs < 0L) { pendingSilenceBytes = 0L; pendingSkipBytes = off; } else { pendingSilenceBytes = 0L; pendingSkipBytes = 0L; }
    }
    @Override public synchronized void queueInput(ByteBuffer inputBuffer) {
        int align = Math.max(1, inputAudioFormat.bytesPerFrame);
        if (pendingSilenceBytes > 0L) {
            int emit = ((int) Math.min(pendingSilenceBytes, silenceChunk.length) / align) * align;
            if (emit > 0) { Arrays.fill(silenceChunk, 0, emit, (byte) 0); ByteBuffer out = replaceOutputBuffer(emit); out.put(silenceChunk, 0, emit); out.flip(); pendingSilenceBytes -= emit; return; }
            else pendingSilenceBytes = 0L;
        }
        int rem = inputBuffer.remaining(); if (rem == 0) return;
        if (pendingSkipBytes > 0L) {
            int skip = ((int) Math.min(pendingSkipBytes, rem) / align) * align;
            if (skip > 0) { inputBuffer.position(inputBuffer.position() + skip); pendingSkipBytes -= skip; rem = inputBuffer.remaining(); if (rem == 0) return; } else pendingSkipBytes = 0L;
        }
        ByteBuffer out = replaceOutputBuffer(rem); out.put(inputBuffer); out.flip();
    }
}
