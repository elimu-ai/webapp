package ai.elimu.web.servlet;

import ai.elimu.dao.LetterDao;
import ai.elimu.dao.LetterSoundDao;
import ai.elimu.dao.SoundDao;
import ai.elimu.dao.WordDao;
import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Sound;
import ai.elimu.entity.content.Word;
import ai.elimu.model.v2.enums.content.sound.SoundType;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.json.JSONArray;
import org.springframework.web.context.WebApplicationContext;

/**
 * Populates the database with the Hindi letters, sounds, letter-sounds and words, for use on localhost.
 * <p>
 * The CSV files are copies of those in https://github.com/elimu-ai/webapp-lfs/tree/main/lang-HIN
 */
class HindiContentPopulator {

  /** The stored letter-sounds, by their ID in {@code letter-sounds.csv} */
  private final Map<Integer, LetterSound> letterSoundsByCsvId = new HashMap<>();

  /**
   * @return The stored letter-sounds
   */
  List<LetterSound> populate(WebApplicationContext webApplicationContext) {
    LetterDao letterDao = webApplicationContext.getBean(LetterDao.class);
    Map<Integer, Letter> letters = new HashMap<>();
    for (CSVRecord record : read("letters.csv")) {
      Letter letter = new Letter();
      letter.setText(record.get("text"));
      letter.setDiacritic(Boolean.parseBoolean(record.get("diacritic")));
      letter.setUsageCount(Integer.valueOf(record.get("usage_count")));
      letterDao.create(letter);
      letters.put(Integer.valueOf(record.get("id")), letter);
    }

    SoundDao soundDao = webApplicationContext.getBean(SoundDao.class);
    Map<Integer, Sound> sounds = new HashMap<>();
    for (CSVRecord record : read("sounds.csv")) {
      Sound sound = new Sound();
      sound.setValueIpa(record.get("value_ipa"));
      sound.setValueSampa(record.get("value_sampa"));
      sound.setDiacritic(Boolean.parseBoolean(record.get("diacritic")));
      if (!record.get("sound_type").isEmpty()) {
        sound.setSoundType(SoundType.valueOf(record.get("sound_type")));
      }
      sound.setUsageCount(Integer.valueOf(record.get("usage_count")));
      soundDao.create(sound);
      sounds.put(Integer.valueOf(record.get("id")), sound);
    }

    LetterSoundDao letterSoundDao = webApplicationContext.getBean(LetterSoundDao.class);
    List<LetterSound> letterSounds = new ArrayList<>();
    for (CSVRecord record : read("letter-sounds.csv")) {
      LetterSound letterSound = new LetterSound();
      letterSound.setLetters(lookup(record.get("letter_ids"), letters));
      letterSound.setSounds(lookup(record.get("sound_ids"), sounds));
      letterSound.setUsageCount(Integer.valueOf(record.get("usage_count")));
      letterSoundDao.create(letterSound);
      letterSounds.add(letterSound);
      letterSoundsByCsvId.put(Integer.valueOf(record.get("id")), letterSound);
    }
    return letterSounds;
  }

  /**
   * Must be called after {@link #populate}, since the words refer to the letter-sounds.
   *
   * @return The stored words
   */
  List<Word> populateWords(WebApplicationContext webApplicationContext) {
    WordDao wordDao = webApplicationContext.getBean(WordDao.class);
    List<Word> words = new ArrayList<>();
    for (CSVRecord record : read("words.csv")) {
      List<LetterSound> letterSounds = new ArrayList<>();
      JSONArray correspondences = new JSONArray(record.get("letter_sound_correspondences"));
      for (int i = 0; i < correspondences.length(); i++) {
        letterSounds.add(letterSoundsByCsvId.get(correspondences.getJSONObject(i).getInt("id")));
      }
      if (letterSounds.isEmpty() || letterSounds.contains(null)) {
        continue;
      }

      Word word = new Word();
      word.setText(record.get("text"));
      word.setLetterSounds(letterSounds);
      word.setUsageCount(Integer.valueOf(record.get("usage_count")));
      wordDao.create(word);
      words.add(word);
    }
    return words;
  }

  private <T> List<T> lookup(String jsonIds, Map<Integer, T> entitiesByCsvId) {
    List<T> entities = new ArrayList<>();
    JSONArray ids = new JSONArray(jsonIds);
    for (int i = 0; i < ids.length(); i++) {
      entities.add(entitiesByCsvId.get(ids.getInt(i)));
    }
    return entities;
  }

  private List<CSVRecord> read(String fileName) {
    CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
        .setHeader()
        .setSkipHeaderRecord(true)
        .get();
    try (Reader reader = new InputStreamReader(
            getClass().getResourceAsStream("lang-HIN/" + fileName), StandardCharsets.UTF_8);
        CSVParser csvParser = CSVParser.parse(reader, csvFormat)) {
      return csvParser.getRecords();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
