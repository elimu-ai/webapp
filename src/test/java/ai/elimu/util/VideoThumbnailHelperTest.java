package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

public class VideoThumbnailHelperTest {

  @Test
  public void testExtractThumbnailAsJpeg_placeholderVideo() throws IOException {
    try (InputStream inputStream = getClass().getResourceAsStream("/ai/elimu/web/servlet/placeholder.mp4")) {
      byte[] thumbnailBytes = VideoThumbnailHelper.extractThumbnailAsJpeg(inputStream.readAllBytes());
      assertNotNull(thumbnailBytes);

      // JPEG files start with the bytes FF D8
      assertTrue(thumbnailBytes.length > 2);
      assertEquals((byte) 0xFF, thumbnailBytes[0]);
      assertEquals((byte) 0xD8, thumbnailBytes[1]);

      BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(thumbnailBytes));
      assertNotNull(bufferedImage);
      assertTrue(bufferedImage.getWidth() > 0);
      assertTrue(bufferedImage.getHeight() > 0);
    }
  }

  @Test
  public void testExtractThumbnailAsJpeg_notAVideoFile() {
    assertNull(VideoThumbnailHelper.extractThumbnailAsJpeg(new byte[0]));
    assertNull(VideoThumbnailHelper.extractThumbnailAsJpeg("This is not a video".getBytes(StandardCharsets.US_ASCII)));
  }
}
