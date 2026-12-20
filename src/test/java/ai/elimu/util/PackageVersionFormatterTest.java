package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class PackageVersionFormatterTest {

  @Test
  public void testFormatsVersionCode() {
    assertEquals("v2.0.0", PackageVersionFormatter.format(2_000_000));
    assertEquals("v1.2.3", PackageVersionFormatter.format(1_002_003));
  }

  @Test
  public void testNullVersionCode() {
    assertNull(PackageVersionFormatter.format(null));
  }
}
