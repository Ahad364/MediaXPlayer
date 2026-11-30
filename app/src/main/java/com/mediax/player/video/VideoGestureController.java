package com.mediax.player.video;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import androidx.annotation.NonNull;

import com.mediax.player.data.PreferenceManager;

/**
 * Handles single-tap, double-tap seek, brightness/volume vertical swipes,
 * horizontal seek scrubbing, and pinch-to-zoom gestures.
 */
public class VideoGestureController implements View.OnTouchListener {

    public interface Listener {
        void onSingleTap();
        void onDoubleTapSeek(boolean forward);
        void onBrightnessSwipe(float deltaPercent);
        void onVolumeSwipe(float deltaPercent);
        void onHorizontalSeekStart();
        void onHorizontalSeekDelta(long deltaMs);
        void onHorizontalSeekEnd();
        void onPinchZoom(float scaleFactor);
        void onPan(float dx, float dy);
        void onGestureEnd();
    }

    private enum DragMode { NONE, BRIGHTNESS, VOLUME, SEEK, PAN }

    private final GestureDetector gestureDetector;
    private final ScaleGestureDetector scaleDetector;
    private final PreferenceManager prefs;
    private final Listener listener;

    private DragMode activeMode = DragMode.NONE;
    private float startX;
    private float startY;
    private boolean isZoomed = false;

    public VideoGestureController(@NonNull Context context,
                                  @NonNull PreferenceManager prefs,
                                  @NonNull Listener listener) {
        this.prefs = prefs;
        this.listener = listener;

        this.gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                listener.onSingleTap();
                return true;
            }

            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                if (!prefs.isGestureDoubleTapEnabled()) return false;
                boolean forward = e.getX() >= (lastViewWidth / 2f);
                listener.onDoubleTapSeek(forward);
                return true;
            }
        });

        this.scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(@NonNull ScaleGestureDetector detector) {
                if (!prefs.isGesturePinchZoomEnabled()) return false;
                listener.onPinchZoom(detector.getScaleFactor());
                return true;
            }
        });
    }

    private int lastViewWidth = 1080;

    public void setZoomed(boolean zoomed) {
        this.isZoomed = zoomed;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        lastViewWidth = Math.max(1, v.getWidth());
        int height = Math.max(1, v.getHeight());

        if (prefs.isGesturePinchZoomEnabled()) {
            scaleDetector.onTouchEvent(event);
            if (scaleDetector.isInProgress()) {
                activeMode = DragMode.NONE;
                return true;
            }
        }

        gestureDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startX = event.getX();
                startY = event.getY();
                activeMode = DragMode.NONE;
                break;

            case MotionEvent.ACTION_MOVE:
                if (event.getPointerCount() > 1) return true;
                float dx = event.getX() - startX;
                float dy = event.getY() - startY;

                if (activeMode == DragMode.NONE) {
                    float threshold = 24f;
                    if (Math.abs(dx) > threshold || Math.abs(dy) > threshold) {
                        if (isZoomed) {
                            activeMode = DragMode.PAN;
                        } else if (Math.abs(dx) > Math.abs(dy)) {
                            if (prefs.isGestureSeekEnabled()) {
                                activeMode = DragMode.SEEK;
                                listener.onHorizontalSeekStart();
                            }
                        } else {
                            if (startX < lastViewWidth / 2f) {
                                if (prefs.isGestureBrightnessEnabled()) activeMode = DragMode.BRIGHTNESS;
                            } else {
                                if (prefs.isGestureVolumeEnabled()) activeMode = DragMode.VOLUME;
                            }
                        }
                        startX = event.getX();
                        startY = event.getY();
                    }
                } else {
                    float stepDx = event.getX() - startX;
                    float stepDy = startY - event.getY();
                    if (activeMode == DragMode.BRIGHTNESS) {
                        listener.onBrightnessSwipe(stepDy / (float) height);
                        startY = event.getY();
                    } else if (activeMode == DragMode.VOLUME) {
                        listener.onVolumeSwipe(stepDy / (float) height);
                        startY = event.getY();
                    } else if (activeMode == DragMode.SEEK) {
                        long deltaMs = (long) ((stepDx / (float) lastViewWidth) * 90_000f);
                        listener.onHorizontalSeekDelta(deltaMs);
                    } else if (activeMode == DragMode.PAN) {
                        listener.onPan(stepDx, event.getY() - startY);
                        startX = event.getX();
                        startY = event.getY();
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (activeMode == DragMode.SEEK) {
                    listener.onHorizontalSeekEnd();
                } else if (activeMode != DragMode.NONE) {
                    listener.onGestureEnd();
                }
                activeMode = DragMode.NONE;
                break;
        }
        return true;
    }
}
