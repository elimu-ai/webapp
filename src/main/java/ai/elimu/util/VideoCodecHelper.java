package ai.elimu.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Inspects the codec of MP4/M4V/MOV video files by reading their box structure (ISO/IEC 14496-12).
 */
public class VideoCodecHelper {

  /**
   * Sample entry types used for H.264 (AVC) video.
   */
  private static final List<String> H264_SAMPLE_ENTRY_TYPES = List.of("avc1", "avc3");

  /**
   * @param bytes The content of an MP4/M4V/MOV file.
   * @return {@code true} if the file has at least one video track, and all of its video tracks are H.264 encoded.
   */
  public static boolean isH264(byte[] bytes) {
    boolean hasVideoTrack = false;
    for (ByteBuffer movie : findBoxes(ByteBuffer.wrap(bytes), "moov")) {
      for (ByteBuffer track : findBoxes(movie, "trak")) {
        for (ByteBuffer media : findBoxes(track, "mdia")) {
          if (!isVideo(media)) {
            continue;
          }
          if (!isH264Media(media)) {
            return false;
          }
          hasVideoTrack = true;
        }
      }
    }
    return hasVideoTrack;
  }

  private static boolean isVideo(ByteBuffer media) {
    for (ByteBuffer handler : findBoxes(media, "hdlr")) {
      // The handler type follows the version/flags (4 bytes) and a pre-defined field (4 bytes)
      if ((handler.remaining() >= 12) && "vide".equals(readType(handler, 8))) {
        return true;
      }
    }
    return false;
  }

  private static boolean isH264Media(ByteBuffer media) {
    for (ByteBuffer mediaInformation : findBoxes(media, "minf")) {
      for (ByteBuffer sampleTable : findBoxes(mediaInformation, "stbl")) {
        for (ByteBuffer sampleDescription : findBoxes(sampleTable, "stsd")) {
          // The first sample entry follows the version/flags (4 bytes) and the entry count (4 bytes).
          // Its type follows its size (4 bytes).
          if (sampleDescription.remaining() >= 16) {
            return H264_SAMPLE_ENTRY_TYPES.contains(readType(sampleDescription, 12));
          }
        }
      }
    }
    return false;
  }

  /**
   * @return The payloads of the boxes of the given type found directly inside the container.
   */
  private static List<ByteBuffer> findBoxes(ByteBuffer container, String type) {
    List<ByteBuffer> payloads = new ArrayList<>();
    int offset = 0;
    while (container.limit() - offset >= 8) {
      long size = Integer.toUnsignedLong(container.getInt(offset));
      int headerSize = 8;
      if (size == 1) {
        // The actual size is stored as a 64-bit value after the type
        if (container.limit() - offset < 16) {
          break;
        }
        size = container.getLong(offset + 8);
        headerSize = 16;
      } else if (size == 0) {
        // The box extends to the end of the container
        size = container.limit() - offset;
      }
      if ((size < headerSize) || (size > container.limit() - offset)) {
        // Malformed or truncated
        break;
      }
      if (type.equals(readType(container, offset + 4))) {
        payloads.add(container.slice(offset + headerSize, (int) size - headerSize));
      }
      offset += (int) size;
    }
    return payloads;
  }

  private static String readType(ByteBuffer buffer, int offset) {
    byte[] type = new byte[4];
    buffer.get(offset, type);
    return new String(type, StandardCharsets.US_ASCII);
  }
}
