package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ExperimentMasteryHelperTest {

  private final Calendar time = new GregorianCalendar(2026, Calendar.DECEMBER, 16, 12, 0);

  @Test
  public void testNoStudents() {
    assertNull(getAverageMastery(List.of()));
  }

  @Test
  public void testAverageOfStudents() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("a", 1L, -1, 1.0f),
        createEvent("a", 2L, -1, 1.0f),
        createEvent("b", 1L, -1, 1.0f));
    assertEquals(75, getAverageMastery(events));
  }

  @Test
  public void testStudentsAreWeightedEqually() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("a", 1L, -3, 1.0f),
        createEvent("a", 1L, -2, 1.0f),
        createEvent("a", 1L, -1, 1.0f),
        createEvent("b", 1L, -1, 0.0f));
    assertEquals(25, getAverageMastery(events));
  }

  @Test
  public void testEventOrderDoesNotMatter() {
    LiteracyAssessmentEvent older = createEvent("a", 1L, -2, 1.0f);
    LiteracyAssessmentEvent newer = createEvent("a", 1L, -1, 0.0f);
    assertEquals(0, getAverageMastery(List.of(older, newer)));
    assertEquals(0, getAverageMastery(List.of(newer, older)));
  }

  @Test
  public void testStudentWithOnlyLaterEventsCountsAsZero() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent("a", 1L, -1, 1.0f),
        createEvent("a", 2L, -1, 1.0f),
        createEvent("b", 1L, 1, 1.0f));
    assertEquals(50, getAverageMastery(events));
  }

  @Test
  public void testSoundNoStudents() {
    assertNull(getAverageSoundMastery(List.of()));
  }

  @Test
  public void testSoundAverageOfStudents() {
    List<LiteracyAssessmentEvent> events = List.of(
        createSoundEvent("a", 1L, -1, 1.0f),
        createSoundEvent("a", 2L, -1, 1.0f),
        createSoundEvent("b", 1L, -1, 1.0f));
    assertEquals(75, getAverageSoundMastery(events));
  }

  @Test
  public void testSoundStudentWithOnlyLaterEventsCountsAsZero() {
    List<LiteracyAssessmentEvent> events = List.of(
        createSoundEvent("a", 1L, -1, 1.0f),
        createSoundEvent("a", 2L, -1, 1.0f),
        createSoundEvent("b", 1L, 1, 1.0f));
    assertEquals(50, getAverageSoundMastery(events));
  }

  @Test
  public void testWordNoStudents() {
    assertNull(getAverageWordMastery(List.of()));
  }

  @Test
  public void testWordAverageOfStudents() {
    List<LiteracyAssessmentEvent> events = List.of(
        createWordEvent("a", 1L, -1, 1.0f),
        createWordEvent("a", 2L, -1, 1.0f),
        createWordEvent("b", 1L, -1, 1.0f));
    assertEquals(75, getAverageWordMastery(events));
  }

  @Test
  public void testWordStudentWithOnlyLaterEventsCountsAsZero() {
    List<LiteracyAssessmentEvent> events = List.of(
        createWordEvent("a", 1L, -1, 1.0f),
        createWordEvent("a", 2L, -1, 1.0f),
        createWordEvent("b", 1L, 1, 1.0f));
    assertEquals(50, getAverageWordMastery(events));
  }

  private Integer getAverageWordMastery(List<LiteracyAssessmentEvent> events) {
    return ExperimentMasteryHelper.getAverageWordMasteryPercentage(events, List.of(1L, 2L), time);
  }

  private LiteracyAssessmentEvent createWordEvent(String androidId, Long wordId, int minutesFromTime, Float masteryScore) {
    LiteracyAssessmentEvent event = createEvent(androidId, wordId, minutesFromTime, masteryScore);
    event.setAdditionalData("{\"word_id\": " + wordId + "}");
    return event;
  }

  private Integer getAverageSoundMastery(List<LiteracyAssessmentEvent> events) {
    return ExperimentMasteryHelper.getAverageSoundMasteryPercentage(events, List.of(1L, 2L), time);
  }

  private LiteracyAssessmentEvent createSoundEvent(String androidId, Long soundId, int minutesFromTime, Float masteryScore) {
    LiteracyAssessmentEvent event = createEvent(androidId, soundId, minutesFromTime, masteryScore);
    event.setAdditionalData("{\"sound_id\": " + soundId + "}");
    return event;
  }

  private Integer getAverageMastery(List<LiteracyAssessmentEvent> events) {
    return ExperimentMasteryHelper.getAverageMasteryPercentage(events, List.of(1L, 2L), time);
  }

  private LiteracyAssessmentEvent createEvent(String androidId, Long letterSoundId, int minutesFromTime, Float masteryScore) {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    Calendar timestamp = (Calendar) time.clone();
    timestamp.add(Calendar.MINUTE, minutesFromTime);
    event.setTimestamp(timestamp);
    event.setAndroidId(androidId);
    event.setMasteryScore(masteryScore);
    event.setAdditionalData("{\"letter_sound_id\": " + letterSoundId + "}");
    return event;
  }
}
