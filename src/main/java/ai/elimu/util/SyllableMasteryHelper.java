package ai.elimu.util;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class SyllableMasteryHelper {

  /**
   * A syllable is considered mastered when its recall probability is at least 80%.
   */
  private static final float MASTERY_THRESHOLD = 0.8f;

  /**
   * Calculates the student's overall syllable naming mastery at a given point in time: the number
   * of syllables with a recall probability of at least 80%, divided by the total number of
   * syllables.
   * <p>
   * Syllables are not stored as content in the database. Instead, they are identified by the
   * {@code additionalData} of the SYLLABLE_NAMING assessment events (see
   * {@link #extractSyllableKey}).
   *
   * @param assessmentEvents The student's SYLLABLE_NAMING assessment events, in any order. Events
   *                         after {@code time} are ignored.
   * @param syllableKeys The keys of all the syllables to calculate the mastery for
   * @param time The point in time to calculate the mastery for
   * @return The mastery as a whole percentage (0-100), rounded down
   */
  public static int getMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<String> syllableKeys, Calendar time) {
    if (syllableKeys.isEmpty()) {
      return 0;
    }

    // The spaced repetition calculation expects the most recent event first
    List<LiteracyAssessmentEvent> assessmentEventsNewestFirst = assessmentEvents.stream()
        .sorted(Comparator.comparing(LiteracyAssessmentEvent::getTimestamp).reversed())
        .toList();

    int masteredCount = 0;
    for (String syllableKey : syllableKeys) {
      List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
      for (LiteracyAssessmentEvent assessmentEvent : assessmentEventsNewestFirst) {
        if (!assessmentEvent.getTimestamp().before(time)
            || (assessmentEvent.getMasteryScore() == null)
            || !syllableKey.equals(extractSyllableKey(assessmentEvent.getAdditionalData()))) {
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
    return masteredCount * 100 / syllableKeys.size();
  }

  /**
   * @return The distinct syllable keys of the events, in order of appearance
   */
  public static List<String> getSyllableKeys(Collection<LiteracyAssessmentEvent> assessmentEvents) {
    Set<String> syllableKeys = new LinkedHashSet<>();
    for (LiteracyAssessmentEvent event : assessmentEvents) {
      if (event.getMasteryScore() == null) {
        continue;
      }
      String syllableKey = extractSyllableKey(event.getAdditionalData());
      if (syllableKey != null) {
        syllableKeys.add(syllableKey);
      }
    }
    return syllableKeys.stream().toList();
  }

  /**
   * Identifies the syllable of an event by its sequence of letter-sound IDs, e.g. "11,4". Events
   * without {@code letter_sound_ids} are identified by their {@code syllable_text}.
   *
   * @return The syllable's key, or {@code null} if the additional data contains neither
   */
  public static String extractSyllableKey(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      JSONObject jsonObject = new JSONObject(additionalData);
      JSONArray letterSoundIds = jsonObject.optJSONArray("letter_sound_ids");
      if ((letterSoundIds != null) && !letterSoundIds.isEmpty()) {
        return letterSoundIds.join(",");
      }
      String letterSoundIdsText = jsonObject.optString("letter_sound_ids", null);
      if ((letterSoundIdsText != null) && !letterSoundIdsText.isEmpty()) {
        return letterSoundIdsText;
      }
      return jsonObject.optString("syllable_text", null);
    } catch (JSONException e) {
      return null;
    }
  }
}
