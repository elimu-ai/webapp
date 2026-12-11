package ai.elimu.util;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Utility class for WebVTT subtitle files. See https://www.w3.org/TR/webvtt1/
 */
public class WebVttHelper {

  private static final int MAX_FILE_SIZE = 1_000_000;

  /**
   * The "WEBVTT" signature, optionally preceded by a byte order mark.
   */
  private static final Pattern SIGNATURE = Pattern.compile("^﻿?WEBVTT(?=[ \t\r\n])");

  /**
   * A cue timing line, e.g. "00:01.000 --> 00:04.000". The hours are optional.
   */
  private static final Pattern CUE_TIMING = Pattern.compile(
      "(?m)^(\\d{2,}:)?[0-5]\\d:[0-5]\\d\\.\\d{3}[ \t]+-->[ \t]+(\\d{2,}:)?[0-5]\\d:[0-5]\\d\\.\\d{3}");

  /**
   * @param bytes The content of the uploaded file.
   * @return The file content as text, or {@code null} if it is not a valid WebVTT file.
   */
  public static String parse(byte[] bytes) {
    if (bytes.length > MAX_FILE_SIZE) {
      return null;
    }

    String content;
    try {
      // Unlike new String(...), the decoder rejects bytes which are not valid UTF-8
      content = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
    } catch (CharacterCodingException e) {
      return null;
    }

    if (!SIGNATURE.matcher(content).find() || !CUE_TIMING.matcher(content).find()) {
      return null;
    }
    return content;
  }
}
