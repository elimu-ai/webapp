package ai.elimu.util;

import ai.elimu.entity.analytics.AssessmentEvent;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssessmentEventCountHelper {

  /**
   * Counts the number of assessment events with a given mastery score for each day.
   * <p>
   * Mastery scores are rounded to the nearest integer. Events without a mastery score are ignored.
   *
   * @param assessmentEvents The student's assessment events, in any order
   * @param days The days to count events for, in the format "yyyy-MM-dd"
   * @param masteryScore The mastery score to count events for: 0 or 1
   * @return One count per day, in the same order as {@code days}
   */
  public static List<Integer> getEventCountPerDay(List<? extends AssessmentEvent> assessmentEvents, List<String> days, int masteryScore) {
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Map<String, Integer> countPerDay = new HashMap<>();
    for (AssessmentEvent event : assessmentEvents) {
      if ((event.getMasteryScore() == null) || (Math.round(event.getMasteryScore()) != masteryScore)) {
        continue;
      }
      countPerDay.merge(simpleDateFormat.format(event.getTimestamp().getTime()), 1, Integer::sum);
    }
    return days.stream().map(day -> countPerDay.getOrDefault(day, 0)).toList();
  }
}
