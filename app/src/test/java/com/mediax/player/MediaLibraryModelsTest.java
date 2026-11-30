package com.mediax.player;

import static org.junit.Assert.assertEquals;
import com.mediax.player.model.FolderItem;
import com.mediax.player.model.VideoItem;
import org.junit.Test;

public class MediaLibraryModelsTest {
    @Test
    public void videoItem_computesResolutionTagsAccurately() {
        VideoItem uhd = new VideoItem(1, "content://1", "4k.mp4", "Camera", "b1", 1000, 1000, 3840, 2160, 1, "video/mp4");
        VideoItem fhd = new VideoItem(2, "content://2", "hd.mp4", "Movies", "b2", 1000, 1000, 1920, 1080, 1, "video/mp4");
        assertEquals("4K", uhd.getResolutionTag());
        assertEquals("1080p", fhd.getResolutionTag());
    }

    @Test
    public void folderItem_sumsTotalMediaCount() {
        FolderItem folder = new FolderItem("b1", "Downloads", 4, 7, 5000L);
        assertEquals(11, folder.getTotalMediaCount());
    }
}
