package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.junit.jupiter.api.Test;

public class SoundMasteryHelperTest {

  private final Calendar time = new GregorianCalendar(2026, Calendar.DECEMBER, 18, 12, 0);

  @Test
  public void testNoSounds() {
    assertEquals(0, getMastery(List.of(), List.of()));
  }

  @Test
  public void testNoEvents() {
    assertEquals(0, getMastery(List.of(), List.of(1L, 2L)));
  }

  @Test
  public void testUnassessedSoundsCountTowardsTotal() {
    List<LiteracyAssessmentEvent> events = List.of(createEvent(1L, -1, 1.0f));
    assertEquals(25, getMastery(events, List.of(1L, 2L, 3L, 4L)));
  }

  @Test
  public void testRoundedDown() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent(1L, -1, 1.0f),
        createEvent(2L, -1, 1.0f));
    assertEquals(66, getMastery(events, List.of(1L, 2L, 3L)));
  }

  @Test
  public void testRecallProbabilityBelowThreshold() {
    List<LiteracyAssessmentEvent> events = List.of(createEvent(1L, -10, 1.0f));
    assertEquals(0, getMastery(events, List.of(1L)));
  }

  @Test
  public void testMostRecentAnswerIncorrect() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent(1L, -1, 0.0f),
        createEvent(1L, -2, 1.0f));
    assertEquals(0, getMastery(events, List.of(1L)));
  }

  @Test
  public void testEventOrderDoesNotMatter() {
    LiteracyAssessmentEvent older = createEvent(1L, -2, 1.0f);
    LiteracyAssessmentEvent newer = createEvent(1L, -1, 0.0f);
    assertEquals(0, getMastery(List.of(older, newer), List.of(1L)));
    assertEquals(0, getMastery(List.of(newer, older), List.of(1L)));
  }

  @Test
  public void testLaterEventsAreIgnored() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent(1L, 1, 0.0f),
        createEvent(1L, -1, 1.0f));
    assertEquals(100, getMastery(events, List.of(1L)));
  }

  @Test
  public void testEventsWithoutSoundIdAreIgnored() {
    LiteracyAssessmentEvent event = createEvent(1L, -1, 1.0f);
    event.setAdditionalData(null);
    assertEquals(0, getMastery(List.of(event), List.of(1L)));
  }

  @Test
  public void testEventsWithoutMasteryScoreAreIgnored() {
    List<LiteracyAssessmentEvent> events = List.of(createEvent(1L, -1, null));
    assertEquals(0, getMastery(events, List.of(1L)));
  }

  private int getMastery(List<LiteracyAssessmentEvent> events, List<Long> soundIds) {
    return SoundMasteryHelper.getMasteryPercentage(events, soundIds, time);
  }

  private LiteracyAssessmentEvent createEvent(Long soundId, int minutesFromTime, Float masteryScore) {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    Calendar timestamp = (Calendar) time.clone();
    timestamp.add(Calendar.MINUTE, minutesFromTime);
    event.setTimestamp(timestamp);
    event.setMasteryScore(masteryScore);
    event.setAdditionalData("{\"sound_id\": " + soundId + "}");
    return event;
  }
}
