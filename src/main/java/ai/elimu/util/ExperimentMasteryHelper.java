package ai.elimu.util;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExperimentMasteryHelper {

  /**
   * Calculates the average overall mastery of the students in a research experiment group at a
   * given point in time (see {@link LetterSoundMasteryHelper#getMasteryPercentage}).
   *
   * @param assessmentEvents The letter-sound assessment events of all the students in the group, in any order
   * @param letterSoundIds The IDs of all the letter-sounds in the database
   * @param time The point in time to calculate the average mastery for. Students without any
   *             events before this time count as 0%.
   * @return The average mastery as a whole percentage (0-100), rounded down, or {@code null} if
   *         there are no students in the group
   */
  public static Integer getAverageMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<Long> letterSoundIds, Calendar time) {
    Map<String, List<LiteracyAssessmentEvent>> eventsPerStudent = assessmentEvents.stream()
        .sorted(Comparator.comparing(LiteracyAssessmentEvent::getTimestamp).reversed())
        .collect(Collectors.groupingBy(LiteracyAssessmentEvent::getAndroidId));
    if (eventsPerStudent.isEmpty()) {
      return null;
    }

    int sum = 0;
    for (List<LiteracyAssessmentEvent> studentEvents : eventsPerStudent.values()) {
      sum += LetterSoundMasteryHelper.getMasteryPercentage(studentEvents, letterSoundIds, time);
    }
    return sum / eventsPerStudent.size();
  }

  /**
   * Calculates the average overall phonemic awareness mastery of the students in a research
   * experiment group at a given point in time (see {@link SoundMasteryHelper#getMasteryPercentage}).
   *
   * @param assessmentEvents The PHONEMIC_AWARENESS assessment events of all the students in the group, in any order
   * @param soundIds The IDs of all the sounds in the database
   * @param time The point in time to calculate the average mastery for. Students without any
   *             events before this time count as 0%.
   * @return The average mastery as a whole percentage (0-100), rounded down, or {@code null} if
   *         there are no students in the group
   */
  public static Integer getAverageSoundMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<Long> soundIds, Calendar time) {
    Map<String, List<LiteracyAssessmentEvent>> eventsPerStudent = assessmentEvents.stream()
        .collect(Collectors.groupingBy(LiteracyAssessmentEvent::getAndroidId));
    if (eventsPerStudent.isEmpty()) {
      return null;
    }

    int sum = 0;
    for (List<LiteracyAssessmentEvent> studentEvents : eventsPerStudent.values()) {
      sum += SoundMasteryHelper.getMasteryPercentage(studentEvents, soundIds, time);
    }
    return sum / eventsPerStudent.size();
  }

  /**
   * Calculates the average overall familiar word reading mastery of the students in a research
   * experiment group at a given point in time (see {@link WordMasteryHelper#getMasteryPercentage}).
   *
   * @param assessmentEvents The FAMILIAR_WORD_READING assessment events of all the students in the group, in any order
   * @param wordIds The IDs of all the words in the database
   * @param time The point in time to calculate the average mastery for. Students without any
   *             events before this time count as 0%.
   * @return The average mastery as a whole percentage (0-100), rounded down, or {@code null} if
   *         there are no students in the group
   */
  public static Integer getAverageWordMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<Long> wordIds, Calendar time) {
    Map<String, List<LiteracyAssessmentEvent>> eventsPerStudent = assessmentEvents.stream()
        .collect(Collectors.groupingBy(LiteracyAssessmentEvent::getAndroidId));
    if (eventsPerStudent.isEmpty()) {
      return null;
    }

    int sum = 0;
    for (List<LiteracyAssessmentEvent> studentEvents : eventsPerStudent.values()) {
      sum += WordMasteryHelper.getMasteryPercentage(studentEvents, wordIds, time);
    }
    return sum / eventsPerStudent.size();
  }

  /**
   * Calculates the average overall syllable naming mastery of the students in a research
   * experiment group at a given point in time (see {@link SyllableMasteryHelper#getMasteryPercentage}).
   *
   * @param assessmentEvents The SYLLABLE_NAMING assessment events of all the students in the group, in any order
   * @param syllableTexts The texts of all the syllables to calculate the mastery for
   * @param time The point in time to calculate the average mastery for. Students without any
   *             events before this time count as 0%.
   * @return The average mastery as a whole percentage (0-100), rounded down, or {@code null} if
   *         there are no students in the group
   */
  public static Integer getAverageSyllableMasteryPercentage(List<LiteracyAssessmentEvent> assessmentEvents, Collection<String> syllableTexts, Calendar time) {
    Map<String, List<LiteracyAssessmentEvent>> eventsPerStudent = assessmentEvents.stream()
        .collect(Collectors.groupingBy(LiteracyAssessmentEvent::getAndroidId));
    if (eventsPerStudent.isEmpty()) {
      return null;
    }

    int sum = 0;
    for (List<LiteracyAssessmentEvent> studentEvents : eventsPerStudent.values()) {
      sum += SyllableMasteryHelper.getMasteryPercentage(studentEvents, syllableTexts, time);
    }
    return sum / eventsPerStudent.size();
  }
}
