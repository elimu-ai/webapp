package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import ai.elimu.entity.analytics.LetterSoundAssessmentEvent;
import java.time.LocalDate;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class RecallProbabilityHelperTest {

  @Test
  public void testEstimateByDay() {
    Map<LocalDate, Map<String, Double>> estimatesByDay = RecallProbabilityHelper.estimateByDay(List.of(
        createEvent(1, "r", "र", 1f),
        createEvent(1, "r", "र", 1f),
        createEvent(3, "eː", "े", 1f),
        createEvent(3, "r", "र", 0f),
        createEvent(4, "r", "र", null)
    ));

    assertEquals(2, estimatesByDay.size());

    Map<String, Double> firstDay = estimatesByDay.get(LocalDate.of(2026, 1, 1));
    assertEquals(0.51, firstDay.get("/r/ → र"), 0.0001);
    assertFalse(firstDay.containsKey("/eː/ → े"));

    Map<String, Double> thirdDay = estimatesByDay.get(LocalDate.of(2026, 1, 3));
    assertEquals(0.357, thirdDay.get("/r/ → र"), 0.0001);
    assertEquals(0.3, thirdDay.get("/eː/ → े"), 0.0001);
  }

  private LetterSoundAssessmentEvent createEvent(int dayOfMonth, String sound, String letter, Float masteryScore) {
    LetterSoundAssessmentEvent event = new LetterSoundAssessmentEvent();
    event.setTimestamp(new GregorianCalendar(2026, 0, dayOfMonth, 12, 0));
    event.setLetterSoundSounds(List.of(sound));
    event.setLetterSoundLetters(List.of(letter));
    event.setMasteryScore(masteryScore);
    return event;
  }
}
