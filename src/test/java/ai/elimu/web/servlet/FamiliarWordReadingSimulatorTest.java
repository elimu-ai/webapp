package ai.elimu.web.servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import ai.elimu.web.servlet.FamiliarWordReadingSimulator.Answer;
import ai.elimu.web.servlet.FamiliarWordReadingSimulator.Candidate;
import ai.elimu.web.servlet.LetterSoundLearningSimulator.LearnerType;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

public class FamiliarWordReadingSimulatorTest {

  /** ID 1 is the most frequent letter-sound, ID 80 the least frequent. */
  private final List<LetterSoundLearningSimulator.Candidate> letterSoundCandidates = IntStream.rangeClosed(1, 80)
      .mapToObj(i -> new LetterSoundLearningSimulator.Candidate(i, "letters" + i, "sound" + i, 1000 - i))
      .toList();

  private final Candidate word1 = new Candidate(1, "word1", List.of(1L), 1000);
  private final Candidate word2 = new Candidate(2, "word2", List.of(2L), 900);
  private final Candidate word3 = new Candidate(3, "word3", List.of(1L, 2L), 800);
  private final Candidate word4 = new Candidate(4, "word4", List.of(1L, 2L, 3L, 4L, 5L, 6L), 700);
  /** Made of a letter-sound that is never practiced (it is not one of the letter-sound candidates). */
  private final Candidate word5 = new Candidate(5, "word5", List.of(1L, 999L), 600);
  private final List<Candidate> words = List.of(word1, word2, word3, word4, word5);

  private List<LetterSoundLearningSimulator.Answer> simulateLetterSounds(LearnerType learnerType, Calendar now) {
    return new LetterSoundLearningSimulator(letterSoundCandidates, learnerType, 1).simulate(now);
  }

  private List<Answer> simulateWords(LearnerType learnerType, Calendar now) {
    return new FamiliarWordReadingSimulator(words, learnerType, 2, simulateLetterSounds(learnerType, now)).simulate(now);
  }

  @Test
  public void noWordsWithoutLetterSounds() {
    List<Answer> answers = new FamiliarWordReadingSimulator(words, LearnerType.AVERAGE, 2, List.of())
        .simulate(Calendar.getInstance());
    assertTrue(answers.isEmpty());
  }

  @Test
  public void generatesWordsOnceLetterSoundsAreMemorized() {
    assertFalse(simulateWords(LearnerType.AVERAGE, Calendar.getInstance()).isEmpty());
  }

  @Test
  public void wordsAreOnlyAssessedAfterAllTheirLetterSoundsAreMemorized() {
    for (LearnerType learnerType : LearnerType.values()) {
      Calendar now = Calendar.getInstance();
      List<LetterSoundLearningSimulator.Answer> letterSoundAnswers = simulateLetterSounds(learnerType, now);
      List<Answer> answers = new FamiliarWordReadingSimulator(words, learnerType, 2, letterSoundAnswers).simulate(now);
      for (Answer answer : answers) {
        for (long letterSoundId : answer.word().letterSoundIds()) {
          assertTrue(isMemorized(letterSoundId, letterSoundAnswers, answer.timestamp()),
              learnerType + ": " + answer.word().text() + " was assessed before letter-sound " + letterSoundId + " was memorized");
        }
      }
    }
  }

  @Test
  public void wordsWithLetterSoundsThatAreNeverPracticedAreNeverAssessed() {
    for (LearnerType learnerType : LearnerType.values()) {
      List<Answer> answers = simulateWords(learnerType, Calendar.getInstance());
      assertTrue(answers.stream().noneMatch(answer -> answer.word().equals(word5)));
    }
  }

  @Test
  public void eventsAreWithinThePast30DaysAndInOrder() {
    Calendar now = Calendar.getInstance();
    Calendar start = (Calendar) now.clone();
    start.add(Calendar.DAY_OF_YEAR, -30);
    List<Answer> answers = simulateWords(LearnerType.FAST, now);
    assertFalse(answers.isEmpty());
    Calendar previous = start;
    for (Answer answer : answers) {
      assertTrue(answer.timestamp().after(start));
      assertTrue(answer.timestamp().before(now));
      assertFalse(answer.timestamp().before(previous));
      previous = answer.timestamp();
    }
  }

  @Test
  public void masteryScoreIsEitherCorrectOrIncorrect() {
    for (Answer answer : simulateWords(LearnerType.AVERAGE, Calendar.getInstance())) {
      assertTrue((answer.masteryScore() == 0.0f) || (answer.masteryScore() == 1.0f));
      assertTrue(answer.timeSpentMs() > 0);
    }
  }

  @Test
  public void sameSeedGivesSameAnswers() {
    Calendar now = Calendar.getInstance();
    assertEquals(
        simulateWords(LearnerType.SLOW, now).stream().map(a -> a.word().id() + ":" + a.masteryScore()).toList(),
        simulateWords(LearnerType.SLOW, now).stream().map(a -> a.word().id() + ":" + a.masteryScore()).toList());
  }

  /**
   * Calculates the recall probability of the letter-sound at the given time, based only on the
   * answers given before that time.
   */
  private boolean isMemorized(long letterSoundId, List<LetterSoundLearningSimulator.Answer> letterSoundAnswers, Calendar time) {
    List<AssessmentEventGson> events = letterSoundAnswers.stream()
        .filter(answer -> answer.correct().id() == letterSoundId)
        .filter(answer -> answer.timestamp().before(time))
        .sorted(Comparator.comparing(LetterSoundLearningSimulator.Answer::timestamp).reversed())
        .map(this::toEvent)
        .toList();
    return SpacedRepetitionHelper.getRecallProbability(events, time) >= LetterSoundLearningSimulator.MEMORIZED_RECALL_PROBABILITY;
  }

  private AssessmentEventGson toEvent(LetterSoundLearningSimulator.Answer answer) {
    AssessmentEventGson event = new LiteracyAssessmentEventGson();
    event.setTimestamp(answer.timestamp());
    event.setMasteryScore(answer.masteryScore());
    return event;
  }
}
