package ai.elimu.web.servlet;

import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import ai.elimu.web.servlet.LetterSoundLearningSimulator.LearnerType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Simulates the SYLLABLE_NAMING assessment events of a student, based on the student's
 * letter-sound events (see {@link LetterSoundLearningSimulator}).
 * <p>
 * Syllables are introduced systematically (same concept as in {@link FamiliarWordReadingSimulator}):
 * A syllable is only assessed once the student has memorized <i>all</i> of its letter-sounds, i.e. once the recall probability of each letter-sound is at
 * least {@value LetterSoundLearningSimulator#MEMORIZED_RECALL_PROBABILITY}. This is checked at the
 * time of every single answer, so no syllable event is ever generated before its letter-sounds
 * were memorized.
 * <p>
 * Each day on which the student practiced letter-sounds, the student continues with a syllable naming
 * session right after. Each round assesses the {@value #MAX_UNLOCKED_SYLLABLES} most frequent
 * syllables that are unlocked and not yet memorized, and a syllable answered incorrectly is
 * repeated after the others.
 */
class SyllableNamingSimulator {

  static final int MAX_UNLOCKED_SYLLABLES = 3;

  private static final int DAYS = 30;

  record Candidate(String text, List<Long> letterSoundIds, int usageCount) {}

  record Answer(Calendar timestamp, Candidate syllable, float masteryScore, long timeSpentMs) {}

  private final List<Candidate> byFrequency;
  private final LearnerType learnerType;
  private final Random random;

  /** The student's letter-sound answers, oldest first. */
  private final List<LetterSoundLearningSimulator.Answer> letterSoundAnswers;
  /** The letter-sound events of each letter-sound, most recent first. */
  private final Map<Long, List<LetterSoundLearningSimulator.Answer>> letterSoundHistory = new HashMap<>();

  /** The events of each syllable, most recent first. */
  private final Map<String, List<AssessmentEventGson>> history = new HashMap<>();
  private final List<Answer> answers = new ArrayList<>();
  /** The end of the simulated period. */
  private Calendar now;

  /**
   * @param candidates The syllables that can be assessed
   * @param learnerType The type of learner (same as the one used for the letter-sound simulation)
   * @param seed The seed for the random number generator
   * @param letterSoundAnswers The student's letter-sound answers, oldest first
   */
  SyllableNamingSimulator(List<Candidate> candidates, LearnerType learnerType, long seed,
      List<LetterSoundLearningSimulator.Answer> letterSoundAnswers) {
    this.byFrequency = candidates.stream()
        .filter(c -> !c.letterSoundIds().isEmpty())
        .sorted(Comparator.comparingInt(Candidate::usageCount).reversed())
        .toList();
    this.learnerType = learnerType;
    this.random = new Random(seed);
    this.letterSoundAnswers = letterSoundAnswers;
    for (LetterSoundLearningSimulator.Answer answer : letterSoundAnswers) {
      letterSoundHistory.computeIfAbsent(answer.correct().id(), id -> new ArrayList<>()).add(0, answer);
    }
  }

  /**
   * @param now The end of the simulated period. No events will be generated after this time.
   * @return The student's answers during the past {@value #DAYS} days, oldest first
   */
  List<Answer> simulate(Calendar now) {
    this.now = now;
    history.clear();
    answers.clear();
    for (int daysAgo = DAYS - 1; daysAgo >= 0; daysAgo--) {
      Calendar endOfDay = (Calendar) now.clone();
      endOfDay.add(Calendar.DAY_OF_YEAR, -daysAgo);
      Calendar startOfDay = (Calendar) now.clone();
      startOfDay.add(Calendar.DAY_OF_YEAR, -(daysAgo + 1));

      // Continue with syllables right after the last letter-sound answer of the day. If the student
      // did not practice letter-sounds on this day, there is no syllable session either.
      Optional<Calendar> lastLetterSoundAnswer = letterSoundAnswers.stream()
          .map(LetterSoundLearningSimulator.Answer::timestamp)
          .filter(timestamp -> !timestamp.before(startOfDay) && timestamp.before(endOfDay))
          .max(Comparator.naturalOrder());
      if (lastLetterSoundAnswer.isEmpty()) {
        continue;
      }

      Calendar clock = (Calendar) lastLetterSoundAnswer.get().clone();
      clock.add(Calendar.SECOND, 30 + random.nextInt(60));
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
      Candidate syllable = queue.poll();
      List<AssessmentEventGson> events = history.computeIfAbsent(syllable.text(), text -> new ArrayList<>());
      long timeSpentMs = Math.round((2_000 + random.nextInt(6_000))
          * learnerType.responseTimeMultiplier * practiceMultiplier(events.size()));
      Calendar answeredAt = (Calendar) clock.clone();
      answeredAt.add(Calendar.MILLISECOND, (int) timeSpentMs);

      // Never generate events in the future
      if (answeredAt.after(now)) {
        return;
      }

      // The letter-sounds must still be memorized at the time of the answer
      if (!allLetterSoundsMemorized(syllable, answeredAt)) {
        continue;
      }
      clock.setTimeInMillis(answeredAt.getTimeInMillis());

      // The student can already decode the letter-sounds of the syllable, so the odds of naming it
      // correctly the first time are better than 50/50
      double probabilityOfCorrect = 1 - 0.4 * Math.exp(-learnerType.learningRate * events.size());
      boolean isCorrect = random.nextDouble() < probabilityOfCorrect;
      Answer answer = new Answer((Calendar) clock.clone(), syllable, isCorrect ? 1.0f : 0.0f, timeSpentMs);
      answers.add(answer);

      AssessmentEventGson event = new LiteracyAssessmentEventGson();
      event.setTimestamp(answer.timestamp());
      event.setMasteryScore(answer.masteryScore());
      events.add(0, event);
      if (!isCorrect) {
        queue.add(syllable);
      }
    }
  }

  /**
   * Responses get faster with practice: from 120% of the base response time the first time a
   * syllable is presented, down towards 40% as it becomes automatic.
   */
  private double practiceMultiplier(int timesPresented) {
    return 0.4 + 0.8 * Math.exp(-learnerType.learningRate * timesPresented);
  }

  /**
   * @return The most frequent syllables that are not yet memorized, and whose letter-sounds are all
   *         memorized
   */
  private List<Candidate> unlocked(Calendar time) {
    // Look up the memorized letter-sounds once, instead of once per syllable
    Set<Long> memorizedLetterSoundIds = letterSoundHistory.keySet().stream()
        .filter(letterSoundId -> isLetterSoundMemorized(letterSoundId, time))
        .collect(Collectors.toSet());
    return byFrequency.stream()
        .filter(c -> memorizedLetterSoundIds.containsAll(c.letterSoundIds()))
        .filter(c -> SpacedRepetitionHelper.getRecallProbability(
            history.getOrDefault(c.text(), List.of()), time) < LetterSoundLearningSimulator.MEMORIZED_RECALL_PROBABILITY)
        .limit(MAX_UNLOCKED_SYLLABLES)
        .toList();
  }

  private boolean allLetterSoundsMemorized(Candidate syllable, Calendar time) {
    return syllable.letterSoundIds().stream()
        .distinct()
        .allMatch(letterSoundId -> isLetterSoundMemorized(letterSoundId, time));
  }

  /**
   * Only the letter-sound answers given before {@code time} are taken into account.
   */
  private boolean isLetterSoundMemorized(long letterSoundId, Calendar time) {
    List<AssessmentEventGson> eventsBeforeTime = new ArrayList<>();
    for (LetterSoundLearningSimulator.Answer answer : letterSoundHistory.getOrDefault(letterSoundId, List.of())) {
      if (answer.timestamp().before(time)) {
        AssessmentEventGson event = new LiteracyAssessmentEventGson();
        event.setTimestamp(answer.timestamp());
        event.setMasteryScore(answer.masteryScore());
        eventsBeforeTime.add(event);
      }
    }
    return SpacedRepetitionHelper.getRecallProbability(eventsBeforeTime, time)
        >= LetterSoundLearningSimulator.MEMORIZED_RECALL_PROBABILITY;
  }
}
