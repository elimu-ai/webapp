package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.elimu.entity.analytics.LiteracyLearningEvent;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

public class OralReadingFluencyHelperTest {

  private final List<String> days = List.of("2026-12-18", "2026-12-19", "2026-12-20");

  // Storybook 1 has 3 chapters with 10, 20 and 30 words. Unknown storybooks have no chapters.
  private final Function<Long, List<Integer>> lookup = storyBookId ->
      (storyBookId == 1L) ? List.of(10, 20, 30) : List.of();

  @Test
  public void testNoEvents() {
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(), days, lookup);
    assertEquals(3, result.size());
    result.forEach(value -> assertNull(value));
  }

  @Test
  public void testSingleEvent() {
    // 10 + 20 + 30 = 60 words in 60 + 60 + 120 = 240 seconds => 15 words per minute
    LiteracyLearningEvent event = createEvent(19, "STORYBOOK_COMPLETED", 1L, "[60, 60, 120]");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(event), days, lookup);
    assertNull(result.get(0));
    assertEquals(15.0, result.get(1));
    assertNull(result.get(2));
  }

  @Test
  public void testEventsOnSameDayAreCombined() {
    // 30 words in 60 seconds, and 60 words in 180 seconds => 90 words in 240 seconds
    LiteracyLearningEvent event1 = createEvent(19, "STORYBOOK_COMPLETED", 1L, "[30, 30]");
    LiteracyLearningEvent event2 = createEvent(19, "STORYBOOK_COMPLETED", 1L, "[60, 60, 60]");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(event1, event2), days, lookup);
    assertEquals(22.5, result.get(1));
  }

  @Test
  public void testTimesReportedAsString() {
    LiteracyLearningEvent event = createEvent(19, "STORYBOOK_COMPLETED", 1L, "\"[60, 60, 120]\"");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(event), days, lookup);
    assertEquals(15.0, result.get(1));
  }

  @Test
  public void testTimesNotAList() {
    LiteracyLearningEvent invalidString = createEvent(19, "STORYBOOK_COMPLETED", 1L, "\"sixty\"");
    LiteracyLearningEvent number = createEvent(19, "STORYBOOK_COMPLETED", 1L, "60");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(invalidString, number), days, lookup);
    assertNull(result.get(1));
  }

  @Test
  public void testFewerTimesThanChapters() {
    // Vitabu does not record the time spent on the last chapter. Only the first 2 chapters count.
    LiteracyLearningEvent event = createEvent(19, "STORYBOOK_COMPLETED", 1L, "[60, 60]");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(event), days, lookup);
    assertEquals(15.0, result.get(1));
  }

  @Test
  public void testMoreTimesThanChapters() {
    // The 4th time has no matching chapter, and is ignored
    LiteracyLearningEvent event = createEvent(19, "STORYBOOK_COMPLETED", 1L, "[60, 60, 120, 500]");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(event), days, lookup);
    assertEquals(15.0, result.get(1));
  }

  @Test
  public void testChaptersWithoutTimeAreIgnored() {
    // Only chapter 2 counts: 20 words in 60 seconds
    LiteracyLearningEvent event = createEvent(19, "STORYBOOK_COMPLETED", 1L, "[0, 60]");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(event), days, lookup);
    assertEquals(20.0, result.get(1));
  }

  @Test
  public void testOtherEventTypesAreIgnored() {
    LiteracyLearningEvent opened = createEvent(19, "STORYBOOK_OPENED", 1L, null);
    LiteracyLearningEvent pressed = createEvent(19, "WORD_PRESSED", 1L, "[60]");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(opened, pressed), days, lookup);
    assertNull(result.get(1));
  }

  @Test
  public void testUnknownStoryBookIsIgnored() {
    LiteracyLearningEvent event = createEvent(19, "STORYBOOK_COMPLETED", 99L, "[60, 60]");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(event), days, lookup);
    assertNull(result.get(1));
  }

  @Test
  public void testMalformedAdditionalData() {
    LiteracyLearningEvent noData = new LiteracyLearningEvent();
    noData.setTimestamp(new GregorianCalendar(2026, Calendar.DECEMBER, 19, 12, 0));
    LiteracyLearningEvent notJson = new LiteracyLearningEvent();
    notJson.setTimestamp(new GregorianCalendar(2026, Calendar.DECEMBER, 19, 12, 0));
    notJson.setAdditionalData("not json");
    List<Double> result = OralReadingFluencyHelper.getWordsPerMinute(List.of(noData, notJson), days, lookup);
    assertNull(result.get(1));
  }

  private LiteracyLearningEvent createEvent(int dayOfMonth, String eventType, Long storyBookId, String secondsPerChapter) {
    LiteracyLearningEvent event = new LiteracyLearningEvent();
    event.setTimestamp(new GregorianCalendar(2026, Calendar.DECEMBER, dayOfMonth, 12, 0));
    String additionalData = "{\"storybook_id\":" + storyBookId + ",\"event_type\":\"" + eventType + "\"";
    if (secondsPerChapter != null) {
      additionalData += ",\"seconds_spent_per_chapter\":" + secondsPerChapter;
    }
    event.setAdditionalData(additionalData + "}");
    return event;
  }
}
