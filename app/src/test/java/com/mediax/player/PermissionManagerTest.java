package com.mediax.player;

import static org.junit.Assert.assertArrayEquals;

import android.Manifest;
import android.os.Build;

import com.mediax.player.utils.PermissionManager;

import org.junit.Test;

public class PermissionManagerTest {

    @Test
    public void api24To32_requestsReadExternalStorageOnly() {
        String[] perms = PermissionManager.getRequiredMediaPermissions(Build.VERSION_CODES.R);
        assertArrayEquals(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, perms);
    }

    @Test
    public void api33_requestsGranularVideoAndAudio() {
        String[] perms = PermissionManager.getRequiredMediaPermissions(Build.VERSION_CODES.TIRAMISU);
        assertArrayEquals(
                new String[]{
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_AUDIO
                },
                perms
        );
    }

    @Test
    public void api34Plus_includesVisualUserSelected() {
        String[] perms = PermissionManager.getRequiredMediaPermissions(Build.VERSION_CODES.UPSIDE_DOWN_CAKE);
        assertArrayEquals(
                new String[]{
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_AUDIO,
                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                },
                perms
        );
    }
}
