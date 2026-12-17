package ai.elimu.web.servlet;

import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Simulates the letter-sound assessment events of a student using the Herufi app
 * (https://github.com/elimu-ai/herufi).
 * <p>
 * Like in Herufi, each round assesses the {@value #MAX_UNLOCKED_LETTER_SOUNDS} most frequent
 * letter-sounds that are not memorized according to the {@link SpacedRepetitionHelper}. Each
 * question has two options, and a question answered incorrectly is repeated after the others.
 */
class LetterSoundLearningSimulator {

  static final float MEMORIZED_RECALL_PROBABILITY = 0.8f;

  static final int MAX_UNLOCKED_LETTER_SOUNDS = 3;

  private static final int DAYS = 30;

  enum LearnerType {
    AVERAGE(10, 0.30, 0.85, 1.0),
    FAST(12, 0.60, 0.95, 1 / 1.5),
    SLOW(6, 0.15, 0.70, 1.5);

    /** The typical number of rounds played on a day of practice. */
    final int roundsPerDay;
    /** How much the student learns from each time a letter-sound is presented. */
    final double learningRate;
    /** The probability that the student practices on any given day. */
    final double attendance;
    /** How long the student takes to answer a question, relative to the average student. */
    final double responseTimeMultiplier;

    LearnerType(int roundsPerDay, double learningRate, double attendance,
        double responseTimeMultiplier) {
      this.roundsPerDay = roundsPerDay;
      this.learningRate = learningRate;
      this.attendance = attendance;
      this.responseTimeMultiplier = responseTimeMultiplier;
    }
  }

  record Candidate(long id, String letters, String soundIpa, int usageCount) {}

  record Answer(Calendar timestamp, Candidate correct, Candidate selected, List<Candidate> offered,
      long timeSpentMs) {
    float masteryScore() {
      return correct.equals(selected) ? 1.0f : 0.0f;
    }
  }

  private final List<Candidate> byFrequency;
  private final LearnerType learnerType;
  private final Random random;

  /** The events of each letter-sound, most recent first. */
  private final Map<Long, List<AssessmentEventGson>> history = new HashMap<>();
  private final List<Answer> answers = new ArrayList<>();

  LetterSoundLearningSimulator(List<Candidate> candidates, LearnerType learnerType, long seed) {
    this.byFrequency = candidates.stream()
        .filter(c -> !c.letters().isBlank() && !c.soundIpa().isBlank())
        .sorted(Comparator.comparingInt(Candidate::usageCount).reversed())
        .toList();
    this.learnerType = learnerType;
    this.random = new Random(seed);
  }

  /**
   * @param now The end of the simulated period. No events will be generated after this time.
   * @return The student's answers during the past {@value #DAYS} days, oldest first
   */
  List<Answer> simulate(Calendar now) {
    history.clear();
    answers.clear();
    for (int daysAgo = DAYS - 1; daysAgo >= 0; daysAgo--) {
      if (random.nextDouble() > learnerType.attendance) {
        continue;
      }
      // Start 3-4 hours before the current time of day, so that the session has ended both today
      // and at the time of day for which the dashboard calculates each day's mastery.
      Calendar clock = (Calendar) now.clone();
      clock.add(Calendar.DAY_OF_YEAR, -daysAgo);
      clock.add(Calendar.MINUTE, -(180 + random.nextInt(60)));
      int rounds = Math.max(1, learnerType.roundsPerDay - 2 + random.nextInt(5));
      for (int round = 0; round < rounds; round++) {
        playRound(clock);
        clock.add(Calendar.SECOND, 20 + random.nextInt(40));
      }
    }
    return List.copyOf(answers);
  }

  private void playRound(Calendar clock) {
    Deque<Candidate> queue = new ArrayDeque<>(unlocked(clock));
    while (!queue.isEmpty()) {
      Candidate correct = queue.poll();
      Candidate distractor = pickDistractor(correct);
      if (distractor == null) {
        continue;
      }
      List<AssessmentEventGson> events = history.computeIfAbsent(correct.id(), id -> new ArrayList<>());
      long timeSpentMs = Math.round((2_000 + random.nextInt(6_000))
          * learnerType.responseTimeMultiplier * practiceMultiplier(events.size()));
      clock.add(Calendar.MILLISECOND, (int) timeSpentMs);

      // With two options, a student who doesn't know the letter-sound is right half of the time
      double probabilityOfCorrect = 1 - 0.5 * Math.exp(-learnerType.learningRate * events.size());
      boolean isCorrect = random.nextDouble() < probabilityOfCorrect;
      boolean correctFirst = random.nextBoolean();
      Answer answer = new Answer((Calendar) clock.clone(), correct, isCorrect ? correct : distractor,
          correctFirst ? List.of(correct, distractor) : List.of(distractor, correct), timeSpentMs);
      answers.add(answer);

      AssessmentEventGson event = new LiteracyAssessmentEventGson();
      event.setTimestamp(answer.timestamp());
      event.setMasteryScore(answer.masteryScore());
      events.add(0, event);
      if (!isCorrect) {
        queue.add(correct);
      }
    }
  }

  /**
   * Responses get faster with practice: from 120% of the base response time the first time a
   * letter-sound is presented, down towards 40% as it becomes automatic.
   */
  private double practiceMultiplier(int timesPresented) {
    return 0.4 + 0.8 * Math.exp(-learnerType.learningRate * timesPresented);
  }

  private List<Candidate> unlocked(Calendar time) {
    return byFrequency.stream()
        .filter(c -> SpacedRepetitionHelper.getRecallProbability(
            history.getOrDefault(c.id(), List.of()), time) < MEMORIZED_RECALL_PROBABILITY)
        .filter(c -> pickableDistractors(c).size() > 0)
        .limit(MAX_UNLOCKED_LETTER_SOUNDS)
        .toList();
  }

  /** Excludes letters that would also be a correct answer, i.e. other spellings of the sound. */
  private List<Candidate> pickableDistractors(Candidate correct) {
    List<String> spellings = byFrequency.stream()
        .filter(c -> c.soundIpa().equals(correct.soundIpa()))
        .map(Candidate::letters)
        .toList();
    return byFrequency.stream()
        .filter(c -> !spellings.contains(c.letters()))
        .toList();
  }

  private Candidate pickDistractor(Candidate correct) {
    List<Candidate> distractors = pickableDistractors(correct);
    return distractors.isEmpty() ? null : distractors.get(random.nextInt(distractors.size()));
  }
}
