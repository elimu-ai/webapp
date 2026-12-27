package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.junit.jupiter.api.Test;

public class SyllableSoundSpeedHelperTest {

  @Test
  public void testNoEvents() {
    assertEquals(Arrays.asList((Double) null), getSpeeds(List.of(), List.of("2026-12-16")));
  }

  @Test
  public void testTimeSpentOnIncorrectAnswersIsIncluded() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent(16, 1.0f, 4_000L),
        createEvent(16, 0.0f, 6_000L),
        createEvent(16, 1.0f, 2_000L));
    assertEquals(List.of(10.0), getSpeeds(events, List.of("2026-12-16")));
  }

  @Test
  public void testOnlyIncorrectAnswers() {
    List<LiteracyAssessmentEvent> events = List.of(createEvent(16, 0.0f, 5_000L));
    assertEquals(List.of(0.0), getSpeeds(events, List.of("2026-12-16")));
  }

  @Test
  public void testGroupedByDay() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent(16, 1.0f, 3_000L),
        createEvent(14, 1.0f, 6_000L));
    assertEquals(
        Arrays.asList(10.0, null, 20.0),
        getSpeeds(events, List.of("2026-12-14", "2026-12-15", "2026-12-16")));
  }

  @Test
  public void testRoundedToOneDecimal() {
    List<LiteracyAssessmentEvent> events = List.of(createEvent(16, 1.0f, 7_000L));
    assertEquals(List.of(8.6), getSpeeds(events, List.of("2026-12-16")));
  }

  @Test
  public void testIncompleteEventsAreIgnored() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent(16, null, 3_000L),
        createEvent(16, 1.0f, null),
        createEvent(16, 1.0f, 0L));
    assertEquals(Arrays.asList((Double) null), getSpeeds(events, List.of("2026-12-16")));
  }

  private List<Double> getSpeeds(List<LiteracyAssessmentEvent> events, List<String> days) {
    return SyllableSoundSpeedHelper.getCorrectSyllableSoundsPerMinute(events, days);
  }

  private LiteracyAssessmentEvent createEvent(int dayOfMonth, Float masteryScore, Long timeSpentMs) {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    event.setTimestamp(new GregorianCalendar(2026, Calendar.DECEMBER, dayOfMonth, 12, 0));
    event.setMasteryScore(masteryScore);
    event.setTimeSpentMs(timeSpentMs);
    return event;
  }
}
