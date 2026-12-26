package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class SyllableMasteryHelperTest {

  @Test
  public void testExtractSyllableKey_letterSoundIds() {
    String additionalData = "{\"letter_sound_ids\":[11,4],\"audio_volume\":18}";
    assertEquals("11,4", SyllableMasteryHelper.extractSyllableKey(additionalData));
  }

  @Test
  public void testExtractSyllableKey_letterSoundIdsAndSyllableText() {
    String additionalData = "{\"syllable_text\":\"से\",\"letter_sound_ids\":[11,4]}";
    assertEquals("11,4", SyllableMasteryHelper.extractSyllableKey(additionalData));
  }

  @Test
  public void testExtractSyllableKey_syllableTextOnly() {
    assertEquals("से", SyllableMasteryHelper.extractSyllableKey("{\"syllable_text\":\"से\"}"));
  }

  @Test
  public void testExtractSyllableKey_missing() {
    assertNull(SyllableMasteryHelper.extractSyllableKey(null));
    assertNull(SyllableMasteryHelper.extractSyllableKey("{\"audio_volume\":18}"));
    assertNull(SyllableMasteryHelper.extractSyllableKey("not JSON"));
  }
}
