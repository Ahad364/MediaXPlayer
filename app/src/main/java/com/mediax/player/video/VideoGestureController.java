package com.mediax.player.video;
import android.content.Context;
import android.view.*;
import androidx.annotation.NonNull;
import com.mediax.player.data.PreferenceManager;
public class VideoGestureController implements View.OnTouchListener {
    public interface Listener { void onSingleTap(); void onDoubleTapSeek(boolean f); void onBrightnessSwipe(float d); void onVolumeSwipe(float d); void onHorizontalSeekStart(); void onHorizontalSeekDelta(long d); void onHorizontalSeekEnd(); void onPinchZoom(float s); void onPan(float dx, float dy); void onGestureEnd(); }
    private enum Mode { NONE, BRIGHTNESS, VOLUME, SEEK, PAN }
    private final GestureDetector gd; private final ScaleGestureDetector sd; private final PreferenceManager prefs; private final Listener l;
    private Mode mode = Mode.NONE; private float sx, sy; private boolean zoomed = false; private int lastW = 1080;
    public VideoGestureController(@NonNull Context ctx, @NonNull PreferenceManager p, @NonNull Listener l) {
        this.prefs = p; this.l = l;
        this.gd = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onSingleTapConfirmed(@NonNull MotionEvent e) { l.onSingleTap(); return true; }
            @Override public boolean onDoubleTap(@NonNull MotionEvent e) { if (!p.isGestureDoubleTapEnabled()) return false; l.onDoubleTapSeek(e.getX() >= lastW / 2f); return true; }
        });
        this.sd = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(@NonNull ScaleGestureDetector d) { if (!p.isGesturePinchZoomEnabled()) return false; l.onPinchZoom(d.getScaleFactor()); return true; }
        });
    }
    public void setZoomed(boolean z) { this.zoomed = z; }
    @Override public boolean onTouch(View v, MotionEvent e) {
        lastW = Math.max(1, v.getWidth()); int h = Math.max(1, v.getHeight());
        if (prefs.isGesturePinchZoomEnabled()) { sd.onTouchEvent(e); if (sd.isInProgress()) { mode = Mode.NONE; return true; } }
        gd.onTouchEvent(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: sx = e.getX(); sy = e.getY(); mode = Mode.NONE; break;
            case MotionEvent.ACTION_MOVE:
                if (e.getPointerCount() > 1) return true;
                float dx = e.getX() - sx, dy = e.getY() - sy;
                if (mode == Mode.NONE && (Math.abs(dx) > 24f || Math.abs(dy) > 24f)) {
                    if (zoomed) mode = Mode.PAN;
                    else if (Math.abs(dx) > Math.abs(dy)) { if (prefs.isGestureSeekEnabled()) { mode = Mode.SEEK; l.onHorizontalSeekStart(); } }
                    else if (sx < lastW / 2f) { if (prefs.isGestureBrightnessEnabled()) mode = Mode.BRIGHTNESS; }
                    else { if (prefs.isGestureVolumeEnabled()) mode = Mode.VOLUME; }
                    sx = e.getX(); sy = e.getY();
                } else if (mode != Mode.NONE) {
                    float sdx = e.getX() - sx, sdy = sy - e.getY();
                    if (mode == Mode.BRIGHTNESS) { l.onBrightnessSwipe(sdy / h); sy = e.getY(); }
                    else if (mode == Mode.VOLUME) { l.onVolumeSwipe(sdy / h); sy = e.getY(); }
                    else if (mode == Mode.SEEK) l.onHorizontalSeekDelta((long) ((sdx / lastW) * 90_000f));
                    else if (mode == Mode.PAN) { l.onPan(sdx, e.getY() - sy); sx = e.getX(); sy = e.getY(); }
                }
                break;
            case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL:
                if (mode == Mode.SEEK) l.onHorizontalSeekEnd(); else if (mode != Mode.NONE) l.onGestureEnd();
                mode = Mode.NONE; break;
        }
        return true;
    }
}
