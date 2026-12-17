package ai.elimu.util;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

public class LetterSoundMasteryHelper {

  /**
   * A letter-sound is considered mastered when its recall probability is at least 80%.
   */
  private static final float MASTERY_THRESHOLD = 0.8f;

  /**
   * Calculates the student's overall mastery at a given point in time: the number of letter-sounds
   * with a recall probability of at least 80%, divided by the total number of letter-sounds.
   *
   * @param assessmentEvents The student's letter-sound assessment events, with the most recent event first.
   *                         Events after {@code time} are ignored.
   * @param letterSoundIds The IDs of all the letter-sounds in the database
   * @param time The point in time to calculate the mastery for
   * @return The mastery as a whole percentage (0-100), rounded down
   */
  public static int getMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<Long> letterSoundIds, Calendar time) {
    if (letterSoundIds.isEmpty()) {
      return 0;
    }

    int masteredCount = 0;
    for (Long letterSoundId : letterSoundIds) {
      List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
      for (LiteracyAssessmentEvent assessmentEvent : assessmentEvents) {
        if (!assessmentEvent.getTimestamp().before(time)
            || !letterSoundId.equals(extractLetterSoundId(assessmentEvent.getAdditionalData()))) {
          continue;
        }
        AssessmentEventGson assessmentEventGson = new LiteracyAssessmentEventGson();
        assessmentEventGson.setTimestamp(assessmentEvent.getTimestamp());
        assessmentEventGson.setMasteryScore(assessmentEvent.getMasteryScore());
        assessmentEventGsons.add(assessmentEventGson);
      }
      if (SpacedRepetitionHelper.getRecallProbability(assessmentEventGsons, time) >= MASTERY_THRESHOLD) {
        masteredCount++;
      }
    }
    return masteredCount * 100 / letterSoundIds.size();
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
