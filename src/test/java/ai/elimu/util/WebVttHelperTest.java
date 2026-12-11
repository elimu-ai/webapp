package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

public class WebVttHelperTest {

  @Test
  public void testParse() {
    String content = "WEBVTT\n\n00:00.000 --> 00:01.500\nएक\n";

    assertEquals(content, WebVttHelper.parse(content.getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  public void testParse_byteOrderMarkAndHours() {
    String content = "﻿WEBVTT\r\n\r\n1\r\n00:00:00.000 --> 00:00:01.500\r\nOne\r\n";

    assertEquals(content, WebVttHelper.parse(content.getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  public void testParse_srt() {
    String content = "1\n00:00:00,000 --> 00:00:01,500\nOne\n";

    assertNull(WebVttHelper.parse(content.getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  public void testParse_noCues() {
    assertNull(WebVttHelper.parse("WEBVTT\n".getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  public void testParse_notUtf8() {
    String content = "WEBVTT\n\n00:00.000 --> 00:01.500\nOne\n";

    assertNull(WebVttHelper.parse(content.getBytes(StandardCharsets.UTF_16)));
  }
}
