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
   * {@code syllable_text} in the {@code additionalData} of the SYLLABLE_NAMING assessment events.
   *
   * @param assessmentEvents The student's SYLLABLE_NAMING assessment events, in any order. Events
   *                         after {@code time} are ignored.
   * @param syllableTexts The texts of all the syllables to calculate the mastery for
   * @param time The point in time to calculate the mastery for
   * @return The mastery as a whole percentage (0-100), rounded down
   */
  public static int getMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<String> syllableTexts, Calendar time) {
    if (syllableTexts.isEmpty()) {
      return 0;
    }

    // The spaced repetition calculation expects the most recent event first
    List<LiteracyAssessmentEvent> assessmentEventsNewestFirst = assessmentEvents.stream()
        .sorted(Comparator.comparing(LiteracyAssessmentEvent::getTimestamp).reversed())
        .toList();

    int masteredCount = 0;
    for (String syllableText : syllableTexts) {
      List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
      for (LiteracyAssessmentEvent assessmentEvent : assessmentEventsNewestFirst) {
        if (!assessmentEvent.getTimestamp().before(time)
            || (assessmentEvent.getMasteryScore() == null)
            || !syllableText.equals(extractSyllableText(assessmentEvent.getAdditionalData()))) {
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
    return masteredCount * 100 / syllableTexts.size();
  }

  /**
   * @return The distinct syllable texts of the events, in order of appearance
   */
  public static List<String> getSyllableTexts(Collection<LiteracyAssessmentEvent> assessmentEvents) {
    return assessmentEvents.stream()
        .map(event -> extractSyllableText(event.getAdditionalData()))
        .filter(syllableText -> syllableText != null)
        .distinct()
        .toList();
  }

  /**
   * E.g. "से"
   *
   * @return The {@code syllable_text} of the event's additional data, or {@code null} if missing
   */
  public static String extractSyllableText(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      return new JSONObject(additionalData).getString("syllable_text");
    } catch (JSONException e) {
      return null;
    }
  }
}
