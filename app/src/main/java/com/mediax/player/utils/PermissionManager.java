package com.mediax.player.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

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

    public static boolean hasRecordAudioPermission(@NonNull Context context) {
        return isGranted(context, Manifest.permission.RECORD_AUDIO);
    }

    public static boolean shouldShowMediaRationale(@NonNull Activity activity) {
        for (String p : getRequiredMediaPermissions()) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity, p)) return true;
        }
        return false;
    }

    private static boolean isGranted(@NonNull Context context, @NonNull String p) {
        return ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED;
    }
}
