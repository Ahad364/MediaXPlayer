package com.mediax.player;
import static org.junit.Assert.assertEquals;
import com.mediax.player.model.*;
import org.junit.Test;
public class MediaLibraryModelsTest {
    @Test public void resolutionTag() {
        VideoItem uhd = new VideoItem(1, "c://1", "a", "f", "b", 10, 10, 3840, 2160, 1, "video/mp4");
        assertEquals("4K", uhd.getResolutionTag());
    }
    @Test public void folderTotal() { assertEquals(11, new FolderItem("b", "D", 4, 7, 100).getTotalMediaCount()); }
}
