package ai.elimu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.time.LocalDate;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class RecallProbabilityHelperTest {

  private static final String LETTER_SOUND_1 = "{\"letter_sound_id\":\"1\"}";
  private static final String LETTER_SOUND_2 = "{'letter_sound_id':2}";

  @Test
  public void testEstimateByDay() {
    Map<LocalDate, Map<Long, Double>> estimatesByDay = RecallProbabilityHelper.estimateByDay(List.of(
        createEvent(1, LETTER_SOUND_1, 1f),
        createEvent(1, LETTER_SOUND_1, 1f),
        createEvent(3, LETTER_SOUND_2, 1f),
        createEvent(3, LETTER_SOUND_1, 0f),
        createEvent(4, LETTER_SOUND_1, null),
        createEvent(4, null, 1f),
        createEvent(4, "{'sound_id':1}", 1f),
        createEvent(4, "not JSON", 1f)
    ));

    assertEquals(2, estimatesByDay.size());

    Map<Long, Double> firstDay = estimatesByDay.get(LocalDate.of(2026, 1, 1));
    assertEquals(0.51, firstDay.get(1L), 0.0001);
    assertFalse(firstDay.containsKey(2L));

    Map<Long, Double> thirdDay = estimatesByDay.get(LocalDate.of(2026, 1, 3));
    assertEquals(0.357, thirdDay.get(1L), 0.0001);
    assertEquals(0.3, thirdDay.get(2L), 0.0001);
  }

  private LiteracyAssessmentEvent createEvent(int dayOfMonth, String additionalData, Float masteryScore) {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    event.setTimestamp(new GregorianCalendar(2026, 0, dayOfMonth, 12, 0));
    event.setAdditionalData(additionalData);
    event.setMasteryScore(masteryScore);
    return event;
  }
}
