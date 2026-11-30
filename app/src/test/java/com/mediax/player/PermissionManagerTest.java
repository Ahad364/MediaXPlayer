package com.mediax.player;

import static org.junit.Assert.assertArrayEquals;
import android.Manifest;
import android.os.Build;
import com.mediax.player.utils.PermissionManager;
import org.junit.Test;

public class PermissionManagerTest {
    @Test
    public void api24To32_requestsReadExternalStorageOnly() {
        assertArrayEquals(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                PermissionManager.getRequiredMediaPermissions(Build.VERSION_CODES.R));
    }

    @Test
    public void api33_requestsGranularVideoAndAudio() {
        assertArrayEquals(new String[]{Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_AUDIO},
                PermissionManager.getRequiredMediaPermissions(Build.VERSION_CODES.TIRAMISU));
    }

    @Test
    public void api34Plus_includesVisualUserSelected() {
        assertArrayEquals(new String[]{
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_AUDIO,
                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                },
                PermissionManager.getRequiredMediaPermissions(Build.VERSION_CODES.UPSIDE_DOWN_CAKE));
    }
}
