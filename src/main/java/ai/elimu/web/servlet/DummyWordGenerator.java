package ai.elimu.web.servlet;

import ai.elimu.dao.WordDao;
import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Word;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generates dummy words for use on localhost, by combining the most frequent letter-sounds.
 * <p>
 * The words are not real words. They only exist so that the dashboards for FAMILIAR_WORD_READING
 * can be developed and tested (see {@link FamiliarWordReadingSimulator}).
 */
class DummyWordGenerator {

  /** The number of most frequent letter-sounds that the words are made of. */
  static final int LETTER_SOUND_COUNT = 15;

  static final int WORD_COUNT = 40;

  private static final int MAX_LETTER_SOUNDS_PER_WORD = 3;

  /**
   * @return The stored words, with the easiest words (shortest and made of the most frequent
   *         letter-sounds) first
   */
  List<Word> generate(List<LetterSound> letterSounds, WordDao wordDao) {
    // Diacritics cannot be the first letter of a word, so they are left out
    List<LetterSound> frequentLetterSounds = letterSounds.stream()
        .filter(letterSound -> letterSound.getLetters().stream().noneMatch(Letter::isDiacritic))
        .sorted(Comparator.comparingInt(LetterSound::getUsageCount).reversed())
        .limit(LETTER_SOUND_COUNT)
        .toList();

    Random random = new Random(1);
    Set<String> texts = new HashSet<>();
    List<List<LetterSound>> combinations = new ArrayList<>();
    for (int attempt = 0; (attempt < 1_000) && (combinations.size() < WORD_COUNT); attempt++) {
      int length = 1 + random.nextInt(MAX_LETTER_SOUNDS_PER_WORD);
      List<LetterSound> combination = new ArrayList<>();
      for (int i = 0; i < length; i++) {
        // Favor the most frequent letter-sounds
        int index = Math.min(random.nextInt(frequentLetterSounds.size()), random.nextInt(frequentLetterSounds.size()));
        combination.add(frequentLetterSounds.get(index));
      }
      if (texts.add(getText(combination))) {
        combinations.add(combination);
      }
    }

    Comparator<List<LetterSound>> byLength = Comparator.comparingInt(combination -> combination.size());
    Comparator<List<LetterSound>> byUsageCount = Comparator.comparingInt(combination -> getUsageCount(combination));
    combinations.sort(byLength.thenComparing(byUsageCount.reversed()));

    List<Word> words = new ArrayList<>();
    for (int rank = 0; rank < combinations.size(); rank++) {
      Word word = new Word();
      word.setText(getText(combinations.get(rank)));
      word.setLetterSounds(combinations.get(rank));
      // Zipf-like frequency, so that the easiest words are the ones that are introduced first
      word.setUsageCount(10_000 / (rank + 1));
      wordDao.create(word);
      words.add(word);
    }
    return words;
  }

  private String getText(List<LetterSound> combination) {
    return combination.stream()
        .flatMap(letterSound -> letterSound.getLetters().stream())
        .map(Letter::getText)
        .collect(Collectors.joining());
  }

  private int getUsageCount(List<LetterSound> combination) {
    return combination.stream().mapToInt(LetterSound::getUsageCount).sum();
  }
}
