package com.mediax.player.video;

import androidx.annotation.OptIn;
import androidx.media3.common.C;
import androidx.media3.common.audio.BaseAudioProcessor;
import androidx.media3.common.util.UnstableApi;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * Real-time PCM Audio Delay Processor for Media3 ExoPlayer (-2000ms to +2000ms).
 * Positive delay prepends silence frames; negative delay skips initial frames on flush/seek.
 */
@OptIn(markerClass = UnstableApi.class)
public class AudioDelayProcessor extends BaseAudioProcessor {

    private volatile long delayMs = 0L;
    private long pendingSilenceBytes = 0L;
    private long pendingSkipBytes = 0L;
    private byte[] silenceChunk = new byte[4096];

    public synchronized void setDelayMs(long delayMs) {
        this.delayMs = Math.max(-2000L, Math.min(2000L, delayMs));
        recomputePendingBytes();
    }

    public long getDelayMs() {
        return delayMs;
    }

    public static long computeByteOffsetForMs(long delayMs, int sampleRate, int bytesPerFrame) {
        if (sampleRate <= 0 || bytesPerFrame <= 0 || delayMs == 0L) return 0L;
        long frames = (Math.abs(delayMs) * (long) sampleRate) / 1000L;
        return frames * (long) bytesPerFrame;
    }

    @Override
    protected AudioFormat onConfigure(AudioFormat inputAudioFormat) throws UnhandledAudioFormatException {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT
                && inputAudioFormat.encoding != C.ENCODING_PCM_FLOAT) {
            throw new UnhandledAudioFormatException(inputAudioFormat);
        }
        return inputAudioFormat;
    }

    @Override
    public boolean isActive() {
        return super.isActive() && delayMs != 0L;
    }

    @Override
    protected void onFlush() {
        recomputePendingBytes();
    }

    @Override
    protected void onReset() {
        pendingSilenceBytes = 0L;
        pendingSkipBytes = 0L;
    }

    private synchronized void recomputePendingBytes() {
        if (inputAudioFormat == null || inputAudioFormat == AudioFormat.NOT_SET) return;
        long offset = computeByteOffsetForMs(delayMs, inputAudioFormat.sampleRate, inputAudioFormat.bytesPerFrame);
        if (delayMs > 0L) {
            pendingSilenceBytes = offset;
            pendingSkipBytes = 0L;
        } else if (delayMs < 0L) {
            pendingSilenceBytes = 0L;
            pendingSkipBytes = offset;
        } else {
            pendingSilenceBytes = 0L;
            pendingSkipBytes = 0L;
        }
    }

    @Override
    public synchronized void queueInput(ByteBuffer inputBuffer) {
        if (pendingSilenceBytes > 0L) {
            int emit = (int) Math.min(pendingSilenceBytes, silenceChunk.length);
            int frameAlign = Math.max(1, inputAudioFormat.bytesPerFrame);
            emit = (emit / frameAlign) * frameAlign;
            if (emit > 0) {
                Arrays.fill(silenceChunk, 0, emit, (byte) 0);
                ByteBuffer out = replaceOutputBuffer(emit);
                out.put(silenceChunk, 0, emit);
                out.flip();
                pendingSilenceBytes -= emit;
                return;
            } else {
                pendingSilenceBytes = 0L;
            }
        }

        int remaining = inputBuffer.remaining();
        if (remaining == 0) return;

        if (pendingSkipBytes > 0L) {
            int skip = (int) Math.min(pendingSkipBytes, remaining);
            int frameAlign = Math.max(1, inputAudioFormat.bytesPerFrame);
            skip = (skip / frameAlign) * frameAlign;
            if (skip > 0) {
                inputBuffer.position(inputBuffer.position() + skip);
                pendingSkipBytes -= skip;
                remaining = inputBuffer.remaining();
                if (remaining == 0) return;
            } else {
                pendingSkipBytes = 0L;
            }
        }

        ByteBuffer out = replaceOutputBuffer(remaining);
        out.put(inputBuffer);
        out.flip();
    }
}
