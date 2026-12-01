package com.mediax.player.music;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.audiofx.Visualizer;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mediax.player.utils.PermissionManager;

/**
 * Real-time FFT Audio Visualizer bound to ExoPlayer's audioSessionId.
 * Only activates when RECORD_AUDIO permission is granted and device supports Visualizer.
 */
public class AudioVisualizerView extends View {

    private static final int BAR_COUNT = 28;
    private final float[] magnitudes = new float[BAR_COUNT];
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();
    private Visualizer visualizer;

    public AudioVisualizerView(@NonNull Context context) {
        this(context, null);
    }

    public AudioVisualizerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AudioVisualizerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(androidx.appcompat.R.attr.colorPrimary, tv, true)) {
            barPaint.setColor(tv.data);
        } else {
            barPaint.setColor(0xFFA78BFA);
        }
    }

    public boolean attachToSession(int audioSessionId) {
        release();
        if (audioSessionId == 0 || !PermissionManager.hasRecordAudioPermission(getContext())) {
            return false;
        }
        try {
            visualizer = new Visualizer(audioSessionId);
            int[] range = Visualizer.getCaptureSizeRange();
            visualizer.setCaptureSize(Math.min(256, range[1]));
            visualizer.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                @Override
                public void onWaveFormDataCapture(Visualizer v, byte[] waveform, int samplingRate) {
                }

                @Override
                public void onFftDataCapture(Visualizer v, byte[] fft, int samplingRate) {
                    updateFft(fft);
                }
            }, Visualizer.getMaxCaptureRate() / 2, false, true);
            visualizer.setEnabled(true);
            return true;
        } catch (Throwable t) {
            release();
            return false;
        }
    }

    private void updateFft(byte[] fft) {
        if (fft == null || fft.length < 4) return;
        int bins = fft.length / 2;
        int step = Math.max(1, bins / BAR_COUNT);
        for (int i = 0; i < BAR_COUNT; i++) {
            int idx = Math.min(bins - 1, i * step) * 2;
            byte r = fft[idx];
            byte im = idx + 1 < fft.length ? fft[idx + 1] : 0;
            float mag = (float) Math.hypot(r, im) / 96f;
            float clamped = Math.max(0.06f, Math.min(1.0f, mag));
            magnitudes[i] = magnitudes[i] * 0.45f + clamped * 0.55f;
        }
        postInvalidateOnAnimation();
    }

    public void release() {
        if (visualizer != null) {
            try {
                visualizer.setEnabled(false);
                visualizer.release();
            } catch (Throwable ignored) {
            }
            visualizer = null;
        }
        for (int i = 0; i < BAR_COUNT; i++) magnitudes[i] = 0.08f;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float slotW = w / (float) BAR_COUNT;
        float barW = slotW * 0.58f;
        float gap = (slotW - barW) * 0.5f;

        for (int i = 0; i < BAR_COUNT; i++) {
            float norm = Math.max(0.08f, magnitudes[i]);
            float barH = norm * h;
            float left = i * slotW + gap;
            float top = h - barH;
            barRect.set(left, top, left + barW, h);
            canvas.drawRoundRect(barRect, barW * 0.5f, barW * 0.5f, barPaint);
        }
    }
}
