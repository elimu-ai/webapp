package ai.elimu.web.servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.elimu.web.servlet.LetterSoundLearningSimulator.Answer;
import ai.elimu.web.servlet.LetterSoundLearningSimulator.Candidate;
import ai.elimu.web.servlet.LetterSoundLearningSimulator.LearnerType;
import java.util.Calendar;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

public class LetterSoundLearningSimulatorTest {

  /** ID 1 is the most frequent letter-sound, ID 80 the least frequent. */
  private final List<Candidate> candidates = IntStream.rangeClosed(1, 80)
      .mapToObj(i -> new Candidate(i, "letters" + i, "sound" + i, 1000 - i))
      .toList();

  private List<Answer> simulate(LearnerType learnerType, Calendar now) {
    return new LetterSoundLearningSimulator(candidates, learnerType, 1).simulate(now);
  }

  private long countLetterSounds(LearnerType learnerType) {
    return simulate(learnerType, Calendar.getInstance()).stream()
        .map(answer -> answer.correct().id())
        .distinct()
        .count();
  }

  @Test
  public void startsWithTheMostFrequentLetterSounds() {
    List<Answer> answers = simulate(LearnerType.AVERAGE, Calendar.getInstance());
    Set<Long> firstThree = answers.stream()
        .map(answer -> answer.correct().id())
        .distinct()
        .limit(3)
        .collect(Collectors.toSet());
    assertEquals(Set.of(1L, 2L, 3L), firstThree);
  }

  @Test
  public void eventsAreWithinThePast30Days() {
    Calendar now = Calendar.getInstance();
    Calendar start = (Calendar) now.clone();
    start.add(Calendar.DAY_OF_YEAR, -30);
    List<Answer> answers = simulate(LearnerType.FAST, now);
    assertFalse(answers.isEmpty());
    for (Answer answer : answers) {
      assertTrue(answer.timestamp().after(start));
      assertTrue(answer.timestamp().before(now));
    }
  }

  private double averageTimeSpentMs(LearnerType learnerType) {
    return simulate(learnerType, Calendar.getInstance()).stream()
        .mapToLong(Answer::timeSpentMs)
        .average()
        .orElseThrow();
  }

  @Test
  public void fasterLearnersRespondFaster() {
    assertTrue(averageTimeSpentMs(LearnerType.FAST) < averageTimeSpentMs(LearnerType.AVERAGE));
    assertTrue(averageTimeSpentMs(LearnerType.AVERAGE) < averageTimeSpentMs(LearnerType.SLOW));
  }

  @Test
  public void fasterLearnersAreIntroducedToMoreLetterSounds() {
    assertTrue(countLetterSounds(LearnerType.FAST) > countLetterSounds(LearnerType.AVERAGE));
    assertTrue(countLetterSounds(LearnerType.AVERAGE) > countLetterSounds(LearnerType.SLOW));
  }
}
