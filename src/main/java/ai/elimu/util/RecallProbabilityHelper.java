package ai.elimu.util;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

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
   * @param events LETTER_IDENTIFICATION events ordered by timestamp. Events without a
   *     <code>letter_sound_id</code> in their additional data are skipped.
   * @return For each day with at least one assessment, the estimate at the end of that day for every
   *     letter-sound assessed so far. The keys of the inner maps are LetterSound IDs.
   */
  public static Map<LocalDate, Map<Long, Double>> estimateByDay(List<LiteracyAssessmentEvent> events) {
    Map<LocalDate, Map<Long, Double>> estimatesByDay = new LinkedHashMap<>();
    Map<Long, Double> estimates = new LinkedHashMap<>();
    for (LiteracyAssessmentEvent event : events) {
      Long letterSoundId = extractLetterSoundId(event.getAdditionalData());
      if (letterSoundId == null || event.getMasteryScore() == null) {
        continue;
      }
      double previousEstimate = estimates.getOrDefault(letterSoundId, 0.0);
      estimates.put(letterSoundId, previousEstimate + LEARNING_RATE * (event.getMasteryScore() - previousEstimate));

      LocalDate day = event.getTimestamp().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      estimatesByDay.put(day, new LinkedHashMap<>(estimates));
    }
    return estimatesByDay;
  }

  private static Long extractLetterSoundId(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      return new JSONObject(additionalData).getLong("letter_sound_id");
    } catch (JSONException e) {
      return null;
    }
  }
}
