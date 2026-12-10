package ai.elimu.util;

import ai.elimu.entity.analytics.LetterSoundAssessmentEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RecallProbabilityHelper {

  /**
   * How much a new assessment result shifts the estimate. With 0.3, five correct answers in a row are
   * needed to get from 0% to above 80%.
   */
  private static final double LEARNING_RATE = 0.3;

  /**
   * Estimates the probability of recalling each letter-sound, as an exponentially weighted moving
   * average of its mastery scores, starting at 0. This does not model forgetting over time.
   *
   * @param events Events ordered by timestamp.
   * @return For each day with at least one assessment, the estimate at the end of that day for every
   *     letter-sound assessed so far. The keys of the inner maps are labels like "/ʃ/ → sh".
   */
  public static Map<LocalDate, Map<String, Double>> estimateByDay(List<LetterSoundAssessmentEvent> events) {
    Map<LocalDate, Map<String, Double>> estimatesByDay = new LinkedHashMap<>();
    Map<String, Double> estimates = new LinkedHashMap<>();
    for (LetterSoundAssessmentEvent event : events) {
      if (event.getMasteryScore() == null) {
        continue;
      }
      String label = "/" + String.join("", event.getLetterSoundSounds()) + "/ → " + String.join("", event.getLetterSoundLetters());
      double previousEstimate = estimates.getOrDefault(label, 0.0);
      estimates.put(label, previousEstimate + LEARNING_RATE * (event.getMasteryScore() - previousEstimate));

      LocalDate day = event.getTimestamp().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      estimatesByDay.put(day, new LinkedHashMap<>(estimates));
    }
    return estimatesByDay;
  }
}
