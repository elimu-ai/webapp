package ai.elimu.util;

import ai.elimu.entity.analytics.AssessmentEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SyllableSoundSpeedHelper {

  /**
   * Calculates the number of correct syllable sounds per minute ("csspm") for each day: the number
   * of correct answers divided by the total time spent answering (including incorrect answers).
   * <p>
   * Events without a mastery score or a positive time spent are ignored.
   *
   * @param assessmentEvents The student's syllable assessment events, in any order
   * @param days The days to calculate the speed for, in the format "yyyy-MM-dd"
   * @return One value per day, in the same order as {@code days}. The value is {@code null} for
   *         days without any assessment events.
   */
  public static List<Double> getCorrectSyllableSoundsPerMinute(
      List<? extends AssessmentEvent> assessmentEvents,
      List<String> days) {
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Map<String, Integer> correctCountPerDay = new HashMap<>();
    Map<String, Long> timeSpentMsPerDay = new HashMap<>();
    for (AssessmentEvent event : assessmentEvents) {
      if ((event.getMasteryScore() == null)
          || (event.getTimeSpentMs() == null)
          || (event.getTimeSpentMs() <= 0)) {
        continue;
      }
      String day = simpleDateFormat.format(event.getTimestamp().getTime());
      correctCountPerDay.merge(day, event.getMasteryScore() >= 1.0f ? 1 : 0, Integer::sum);
      timeSpentMsPerDay.merge(day, event.getTimeSpentMs(), Long::sum);
    }

    List<Double> speedPerDay = new ArrayList<>();
    for (String day : days) {
      Long timeSpentMs = timeSpentMsPerDay.get(day);
      if (timeSpentMs == null) {
        speedPerDay.add(null);
      } else {
        double csspm = correctCountPerDay.get(day) * 60_000.0 / timeSpentMs;
        speedPerDay.add(Math.round(csspm * 10) / 10.0);
      }
    }
    return speedPerDay;
  }
}
