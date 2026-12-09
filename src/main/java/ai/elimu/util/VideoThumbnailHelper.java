package ai.elimu.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import lombok.extern.slf4j.Slf4j;
import org.jcodec.api.FrameGrab;
import org.jcodec.common.io.ByteBufferSeekableByteChannel;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.AWTUtil;

/**
 * Extracts a thumbnail image from a video file.
 */
@Slf4j
public class VideoThumbnailHelper {

  /**
   * The position (in seconds) of the frame to use as thumbnail. The very first frame of a video is
   * often black (e.g. when fading in), so a frame a bit further in is preferred.
   */
  private static final double THUMBNAIL_POSITION_SECONDS = 1.0;

  /**
   * @param bytes The content of an MP4/M4V/MOV file with an H.264 video track.
   * @return The thumbnail as JPEG bytes, or {@code null} if no frame could be extracted.
   */
  public static byte[] extractThumbnailAsJpeg(byte[] bytes) {
    log.info("extractThumbnailAsJpeg");

    BufferedImage bufferedImage = grabFrame(bytes, THUMBNAIL_POSITION_SECONDS);
    if (bufferedImage == null) {
      // The video might be shorter than the preferred position. Fall back to the first frame.
      bufferedImage = grabFrame(bytes, 0);
    }
    if (bufferedImage == null) {
      log.warn("Unable to extract a thumbnail from the video");
      return null;
    }

    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      if (!ImageIO.write(bufferedImage, "jpg", outputStream)) {
        log.warn("Unable to encode the thumbnail as JPEG");
        return null;
      }
      return outputStream.toByteArray();
    } catch (Exception ex) {
      log.warn("Unable to encode the thumbnail as JPEG: " + ex.getMessage());
      return null;
    }
  }

  private static BufferedImage grabFrame(byte[] bytes, double positionSeconds) {
    try {
      FrameGrab frameGrab = FrameGrab.createFrameGrab(
          new ByteBufferSeekableByteChannel(ByteBuffer.wrap(bytes), bytes.length));
      if (positionSeconds > 0) {
        frameGrab.seekToSecondPrecise(positionSeconds);
      }
      Picture picture = frameGrab.getNativeFrame();
      if (picture == null) {
        return null;
      }
      return AWTUtil.toBufferedImage(picture);
    } catch (Exception ex) {
      log.warn("Unable to grab frame at " + positionSeconds + "s: " + ex.getMessage());
      return null;
    }
  }
}
