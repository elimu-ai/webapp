package ai.elimu.util;

import ai.elimu.entity.analytics.LiteracyLearningEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class OralReadingFluencyHelper {

  private static final String EVENT_TYPE_STORYBOOK_COMPLETED = "STORYBOOK_COMPLETED";

  /**
   * Calculates the number of words read per minute ("cwpm") for each day, based on the
   * {@code STORYBOOK_COMPLETED} learning events reported by the Vitabu app.
   * <p>
   * Each event carries the number of seconds spent on each chapter ({@code seconds_spent_per_chapter}).
   * The Nth value is matched with the Nth chapter of the storybook, so that the number of words in
   * that chapter can be divided by the time it took to read it. The speed of a day is the total
   * number of words read, divided by the total time spent reading.
   * <p>
   * Events of other types, events without time data, and chapters without a positive time spent are
   * ignored.
   *
   * @param learningEvents The ORAL_READING_FLUENCY learning events, in any order
   * @param days The days to calculate the speed for, in the format "yyyy-MM-dd"
   * @param wordsPerChapterLookup Returns the number of words in each chapter (ordered by chapter
   *                              sort order) of the storybook with the given ID. May return an empty
   *                              list for unknown storybooks.
   * @return One value per day, in the same order as {@code days}. The value is {@code null} for
   *         days without any usable events.
   */
  public static List<Double> getWordsPerMinute(
      List<LiteracyLearningEvent> learningEvents,
      List<String> days,
      Function<Long, List<Integer>> wordsPerChapterLookup) {
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Map<String, Long> wordCountPerDay = new HashMap<>();
    Map<String, Long> secondsPerDay = new HashMap<>();
    for (LiteracyLearningEvent event : learningEvents) {
      JSONObject additionalData = parse(event.getAdditionalData());
      if ((additionalData == null)
          || !EVENT_TYPE_STORYBOOK_COMPLETED.equals(additionalData.optString("event_type"))
          || !additionalData.has("storybook_id")
          || !additionalData.has("seconds_spent_per_chapter")) {
        continue;
      }
      JSONArray secondsPerChapter = parseArray(additionalData.opt("seconds_spent_per_chapter"));
      if (secondsPerChapter == null) {
        continue;
      }
      List<Integer> wordsPerChapter = wordsPerChapterLookup.apply(additionalData.optLong("storybook_id"));

      long wordCount = 0;
      long seconds = 0;
      for (int i = 0; (i < secondsPerChapter.length()) && (i < wordsPerChapter.size()); i++) {
        int chapterSeconds = secondsPerChapter.optInt(i, 0);
        if (chapterSeconds <= 0) {
          continue;
        }
        wordCount += wordsPerChapter.get(i);
        seconds += chapterSeconds;
      }
      if (seconds == 0) {
        continue;
      }
      String day = simpleDateFormat.format(event.getTimestamp().getTime());
      wordCountPerDay.merge(day, wordCount, Long::sum);
      secondsPerDay.merge(day, seconds, Long::sum);
    }

    List<Double> speedPerDay = new ArrayList<>();
    for (String day : days) {
      Long seconds = secondsPerDay.get(day);
      if (seconds == null) {
        speedPerDay.add(null);
      } else {
        double wpm = wordCountPerDay.get(day) * 60.0 / seconds;
        speedPerDay.add(Math.round(wpm * 10) / 10.0);
      }
    }
    return speedPerDay;
  }

  /**
   * The Vitabu app may report the list as a JSON array, or as a string containing a JSON array
   * (e.g. {@code "[60, 60, 120]"}), depending on how the Android JSON library serializes it.
   */
  private static JSONArray parseArray(Object value) {
    if (value instanceof JSONArray) {
      return (JSONArray) value;
    }
    if (value instanceof String) {
      try {
        return new JSONArray((String) value);
      } catch (JSONException e) {
        return null;
      }
    }
    return null;
  }

  private static JSONObject parse(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      return new JSONObject(additionalData);
    } catch (JSONException e) {
      return null;
    }
  }
}
