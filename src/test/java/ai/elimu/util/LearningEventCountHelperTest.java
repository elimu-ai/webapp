package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.elimu.entity.analytics.LiteracyLearningEvent;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.junit.jupiter.api.Test;

public class LearningEventCountHelperTest {

  private static final List<String> DAYS = List.of("2026-12-14", "2026-12-15", "2026-12-16");

  @Test
  public void testNoEvents() {
    assertEquals(List.of(0, 0, 0), LearningEventCountHelper.getEventCountPerDay(List.of(), DAYS));
  }

  @Test
  public void testCountedPerDay() {
    List<LiteracyLearningEvent> events = List.of(createEvent(16), createEvent(14), createEvent(16));
    assertEquals(List.of(1, 0, 2), LearningEventCountHelper.getEventCountPerDay(events, DAYS));
  }

  @Test
  public void testEventsOutsideOfDaysAreIgnored() {
    List<LiteracyLearningEvent> events = List.of(createEvent(13), createEvent(17));
    assertEquals(List.of(0, 0, 0), LearningEventCountHelper.getEventCountPerDay(events, DAYS));
  }

  private LiteracyLearningEvent createEvent(int dayOfMonth) {
    LiteracyLearningEvent event = new LiteracyLearningEvent();
    event.setTimestamp(new GregorianCalendar(2026, Calendar.DECEMBER, dayOfMonth, 12, 0));
    return event;
  }
}
