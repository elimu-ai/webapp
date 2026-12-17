package ai.elimu.util;

import ai.elimu.entity.analytics.LearningEvent;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LearningEventCountHelper {

  /**
   * Counts the number of learning events for each day.
   *
   * @param learningEvents The student's learning events, in any order
   * @param days The days to count events for, in the format "yyyy-MM-dd"
   * @return One count per day, in the same order as {@code days}
   */
  public static List<Integer> getEventCountPerDay(List<? extends LearningEvent> learningEvents, List<String> days) {
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Map<String, Integer> countPerDay = new HashMap<>();
    for (LearningEvent event : learningEvents) {
      countPerDay.merge(simpleDateFormat.format(event.getTimestamp().getTime()), 1, Integer::sum);
    }
    return days.stream().map(day -> countPerDay.getOrDefault(day, 0)).toList();
  }
}
