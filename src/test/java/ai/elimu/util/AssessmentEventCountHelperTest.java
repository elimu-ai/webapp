package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.junit.jupiter.api.Test;

public class AssessmentEventCountHelperTest {

  private static final List<String> DAYS = List.of("2026-12-14", "2026-12-15", "2026-12-16");

  @Test
  public void testNoEvents() {
    assertEquals(List.of(0, 0, 0), getCounts(List.of(), 0));
    assertEquals(List.of(0, 0, 0), getCounts(List.of(), 1));
  }

  @Test
  public void testCountedPerDayAndMasteryScore() {
    List<LiteracyAssessmentEvent> events = List.of(
        createEvent(16, 1.0f),
        createEvent(14, 0.0f),
        createEvent(16, 0.0f),
        createEvent(16, 1.0f));
    assertEquals(List.of(1, 0, 1), getCounts(events, 0));
    assertEquals(List.of(0, 0, 2), getCounts(events, 1));
  }

  @Test
  public void testEventsOutsideOfDaysAreIgnored() {
    List<LiteracyAssessmentEvent> events = List.of(createEvent(13, 1.0f), createEvent(17, 1.0f));
    assertEquals(List.of(0, 0, 0), getCounts(events, 1));
  }

  @Test
  public void testEventsWithoutMasteryScoreAreIgnored() {
    List<LiteracyAssessmentEvent> events = List.of(createEvent(16, null));
    assertEquals(List.of(0, 0, 0), getCounts(events, 0));
    assertEquals(List.of(0, 0, 0), getCounts(events, 1));
  }

  private List<Integer> getCounts(List<LiteracyAssessmentEvent> events, int masteryScore) {
    return AssessmentEventCountHelper.getEventCountPerDay(events, DAYS, masteryScore);
  }

  private LiteracyAssessmentEvent createEvent(int dayOfMonth, Float masteryScore) {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    event.setTimestamp(new GregorianCalendar(2026, Calendar.DECEMBER, dayOfMonth, 12, 0));
    event.setMasteryScore(masteryScore);
    return event;
  }
}
