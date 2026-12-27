package ai.elimu.web.servlet;

import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Sound;
import ai.elimu.entity.content.Word;
import ai.elimu.model.v2.enums.content.sound.SoundType;
import ai.elimu.web.servlet.SyllableNamingSimulator.Candidate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Derives syllables from the letter-sounds of words, for generating dummy data on localhost.
 * <p>
 * Syllables are not stored as content. For simplicity, a syllable is a letter-sound followed by
 * exactly one vowel letter-sound (e.g. consonant + vowel sign), i.e. it always consists of two
 * letter-sounds. Letter-sounds that are not part of such a pair are skipped. This is an
 * approximation of how Hindi words are divided into syllables.
 */
class SyllableExtractor {

  private static final int LETTER_SOUNDS_PER_SYLLABLE = 2;

  /**
   * @param words The words to extract syllables from
   * @return The distinct syllables, where the usage count is the sum of the usage counts of the
   *         words containing the syllable
   */
  static List<Candidate> extract(List<Word> words) {
    Map<String, List<Long>> letterSoundIdsByText = new LinkedHashMap<>();
    Map<String, Integer> usageCountByText = new LinkedHashMap<>();

    for (Word word : words) {
      List<LetterSound> current = new ArrayList<>();
      boolean currentHasVowel = false;
      for (LetterSound letterSound : word.getLetterSounds()) {
        boolean isVowel = isVowel(letterSound);
        if (isVowel && !current.isEmpty() && !currentHasVowel) {
          current.add(letterSound);
          currentHasVowel = true;
        } else {
          store(current, word, letterSoundIdsByText, usageCountByText);
          current = new ArrayList<>(List.of(letterSound));
          currentHasVowel = isVowel;
        }
      }
      store(current, word, letterSoundIdsByText, usageCountByText);
    }

    return letterSoundIdsByText.entrySet().stream()
        .map(entry -> new Candidate(entry.getKey(), entry.getValue(), usageCountByText.get(entry.getKey())))
        .toList();
  }

  private static void store(List<LetterSound> syllable, Word word, Map<String, List<Long>> letterSoundIdsByText,
      Map<String, Integer> usageCountByText) {
    if (syllable.size() != LETTER_SOUNDS_PER_SYLLABLE) {
      return;
    }
    String text = syllable.stream()
        .flatMap(letterSound -> letterSound.getLetters().stream())
        .map(Letter::getText)
        .collect(Collectors.joining());
    letterSoundIdsByText.putIfAbsent(text, syllable.stream().map(LetterSound::getId).toList());
    usageCountByText.merge(text, word.getUsageCount(), Integer::sum);
  }

  private static boolean isVowel(LetterSound letterSound) {
    return letterSound.getSounds().stream()
        .map(Sound::getSoundType)
        .anyMatch(soundType -> soundType == SoundType.VOWEL);
  }
}
