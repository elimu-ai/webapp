package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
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
  public void testExtractSyllableKey_letterSoundIdsAsString() {
    assertEquals("11,4", SyllableMasteryHelper.extractSyllableKey("{\"letter_sound_ids\":\"11,4\"}"));
  }

  @Test
  public void testExtractSyllableKey_missing() {
    assertNull(SyllableMasteryHelper.extractSyllableKey(null));
    assertNull(SyllableMasteryHelper.extractSyllableKey("{\"audio_volume\":18}"));
    assertNull(SyllableMasteryHelper.extractSyllableKey("not JSON"));
  }

  @Test
  public void testGetSyllableKeys() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("[11,4]", -1, 1.0f),
        createEvent("[11,5]", -2, 0.5f),
        createEvent("[11,4]", -3, 0.0f));

    assertEquals(List.of("11,4", "11,5"), SyllableMasteryHelper.getSyllableKeys(events));
  }

  @Test
  public void testGetSyllableKeysIgnoresEventsWithoutMasteryScore() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("[11,4]", -1, null),
        createEvent("[11,5]", -2, 1.0f));

    assertEquals(List.of("11,5"), SyllableMasteryHelper.getSyllableKeys(events));
  }

  @Test
  public void testGetMasteryPercentage() {
    Calendar time = new GregorianCalendar(2026, Calendar.DECEMBER, 19, 12, 0);
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("[11,4]", -1, 1.0f));

    assertEquals(100, SyllableMasteryHelper.getMasteryPercentage(events, List.of("11,4"), time));
  }

  @Test
  public void testGetMasteryPercentageUnassessedSyllablesCountTowardsTotal() {
    Calendar time = new GregorianCalendar(2026, Calendar.DECEMBER, 19, 12, 0);
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("[11,4]", -1, 1.0f));

    assertEquals(50, SyllableMasteryHelper.getMasteryPercentage(events, List.of("11,4", "11,5"), time));
  }

  @Test
  public void testGetMasteryPercentageLaterEventsAreIgnored() {
    Calendar time = new GregorianCalendar(2026, Calendar.DECEMBER, 19, 12, 0);
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("[11,4]", 1, 0.0f),
        createEvent("[11,4]", -1, 1.0f));

    assertEquals(100, SyllableMasteryHelper.getMasteryPercentage(events, List.of("11,4"), time));
  }

  private LiteracyAssessmentEvent createEvent(String letterSoundIdsJson, int minutesFromTime, Float masteryScore) {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    Calendar timestamp = new GregorianCalendar(2026, Calendar.DECEMBER, 19, 12, 0);
    timestamp.add(Calendar.MINUTE, minutesFromTime);
    event.setTimestamp(timestamp);
    event.setMasteryScore(masteryScore);
    event.setAdditionalData("{\"letter_sound_ids\":" + letterSoundIdsJson + "}");
    return event;
  }
}
