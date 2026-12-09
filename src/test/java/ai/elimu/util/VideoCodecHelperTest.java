package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

public class VideoCodecHelperTest {

  @Test
  public void testIsH264_placeholderVideo() throws IOException {
    try (InputStream inputStream = getClass().getResourceAsStream("/ai/elimu/web/servlet/placeholder.mp4")) {
      assertTrue(VideoCodecHelper.isH264(inputStream.readAllBytes()));
    }
  }

  @Test
  public void testIsH264_avc1AndAvc3() {
    assertTrue(VideoCodecHelper.isH264(movie(track("vide", "avc1"))));
    assertTrue(VideoCodecHelper.isH264(movie(track("vide", "avc3"))));
  }

  @Test
  public void testIsH264_otherCodec() {
    assertFalse(VideoCodecHelper.isH264(movie(track("vide", "hvc1"))));
    assertFalse(VideoCodecHelper.isH264(movie(track("vide", "mp4v"))));
  }

  @Test
  public void testIsH264_ignoresAudioTrack() {
    assertTrue(VideoCodecHelper.isH264(movie(track("soun", "mp4a"), track("vide", "avc1"))));
  }

  @Test
  public void testIsH264_audioOnly() {
    assertFalse(VideoCodecHelper.isH264(movie(track("soun", "mp4a"))));
  }

  @Test
  public void testIsH264_notAnMp4File() {
    assertFalse(VideoCodecHelper.isH264(new byte[0]));
    assertFalse(VideoCodecHelper.isH264("This is not a video".getBytes(StandardCharsets.US_ASCII)));
  }

  private static byte[] movie(byte[]... tracks) {
    return box("moov", tracks);
  }

  private static byte[] track(String handlerType, String sampleEntryType) {
    byte[] handler = box("hdlr", new byte[8], ascii(handlerType));
    byte[] sampleDescription = box("stsd", new byte[8], box(sampleEntryType));
    return box("trak", box("mdia", handler, box("minf", box("stbl", sampleDescription))));
  }

  private static byte[] box(String type, byte[]... payloads) {
    ByteArrayOutputStream payload = new ByteArrayOutputStream();
    for (byte[] bytes : payloads) {
      payload.writeBytes(bytes);
    }
    return ByteBuffer.allocate(8 + payload.size())
        .putInt(8 + payload.size())
        .put(ascii(type))
        .put(payload.toByteArray())
        .array();
  }

  private static byte[] ascii(String text) {
    return text.getBytes(StandardCharsets.US_ASCII);
  }
}
