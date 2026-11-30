package com.mediax.player.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * Scoped-storage and least-privilege runtime permission manager across Android 7–16+.
 */
public final class PermissionManager {

    private PermissionManager() {
    }

    @NonNull
    public static String[] getRequiredMediaPermissions(int sdkInt) {
        if (sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return new String[]{
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO,
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            };
        } else if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
            return new String[]{
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO
            };
        } else {
            return new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE
            };
        }
    }

    @NonNull
    public static String[] getRequiredMediaPermissions() {
        return getRequiredMediaPermissions(Build.VERSION.SDK_INT);
    }

    public static boolean hasVideoPermission(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return isGranted(context, Manifest.permission.READ_MEDIA_VIDEO)
                    || isGranted(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return isGranted(context, Manifest.permission.READ_MEDIA_VIDEO);
        } else {
            return isGranted(context, Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    public static boolean hasAudioPermission(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return isGranted(context, Manifest.permission.READ_MEDIA_AUDIO);
        } else {
            return isGranted(context, Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    public static boolean hasAnyMediaPermission(@NonNull Context context) {
        return hasVideoPermission(context) || hasAudioPermission(context);
    }

    public static boolean shouldShowMediaRationale(@NonNull Activity activity) {
        for (String permission : getRequiredMediaPermissions()) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)) {
                return true;
            }
        }
        return false;
    }

    @NonNull
    public static String[] filterMissingPermissions(@NonNull Context context, @NonNull String[] requested) {
        List<String> missing = new ArrayList<>();
        for (String perm : requested) {
            if (!isGranted(context, perm)) {
                missing.add(perm);
            }
        }
        return missing.toArray(new String[0]);
    }

    private static boolean isGranted(@NonNull Context context, @NonNull String permission) {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }
}
