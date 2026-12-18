package ai.elimu.util;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

public class SoundMasteryHelper {

  /**
   * A sound is considered mastered when its recall probability is at least 80%.
   */
  private static final float MASTERY_THRESHOLD = 0.8f;

  /**
   * Calculates the student's overall phonemic awareness mastery at a given point in time: the
   * number of sounds with a recall probability of at least 80%, divided by the total number of sounds.
   *
   * @param assessmentEvents The student's PHONEMIC_AWARENESS assessment events, in any order.
   *                         Events after {@code time} are ignored.
   * @param soundIds The IDs of all the sounds in the database
   * @param time The point in time to calculate the mastery for
   * @return The mastery as a whole percentage (0-100), rounded down
   */
  public static int getMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<Long> soundIds, Calendar time) {
    if (soundIds.isEmpty()) {
      return 0;
    }

    // The spaced repetition calculation expects the most recent event first
    List<LiteracyAssessmentEvent> assessmentEventsNewestFirst = assessmentEvents.stream()
        .sorted(Comparator.comparing(LiteracyAssessmentEvent::getTimestamp).reversed())
        .toList();

    int masteredCount = 0;
    for (Long soundId : soundIds) {
      List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
      for (LiteracyAssessmentEvent assessmentEvent : assessmentEventsNewestFirst) {
        if (!assessmentEvent.getTimestamp().before(time)
            || (assessmentEvent.getMasteryScore() == null)
            || !soundId.equals(extractSoundId(assessmentEvent.getAdditionalData()))) {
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
    return masteredCount * 100 / soundIds.size();
  }

  private static Long extractSoundId(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      return new JSONObject(additionalData).getLong("sound_id");
    } catch (JSONException e) {
      return null;
    }
  }
}
