package ai.elimu.web.analytics.research.experiments;

import ai.elimu.dao.LetterSoundDao;
import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.dao.NumeracyLearningEventDao;
import ai.elimu.dao.SoundDao;
import ai.elimu.dao.WordDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Sound;
import ai.elimu.entity.content.Word;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.util.ExperimentMasteryHelper;
import ai.elimu.util.OralReadingFluencyHelper;
import ai.elimu.util.SyllableMasteryHelper;
import ai.elimu.web.analytics.StoryBookWordCountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/research/experiments/{researchExperiment}")
@RequiredArgsConstructor
@Slf4j
public class ExperimentController {

  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;

  private final LiteracyLearningEventDao literacyLearningEventDao;

  private final NumeracyAssessmentEventDao numeracyAssessmentEventDao;

  private final NumeracyLearningEventDao numeracyLearningEventDao;

  private final LetterSoundDao letterSoundDao;

  private final SoundDao soundDao;

  private final WordDao wordDao;

  private final StoryBookWordCountService storyBookWordCountService;


  @GetMapping
  public String handleRequest(@PathVariable ResearchExperiment researchExperiment, Model model) {
    log.info("handleRequest");

    log.info("researchExperiment: " + researchExperiment);
    
    model.addAttribute("researchExperiment", researchExperiment);

    
    model.addAttribute("literacyAssessmentEvents_CONTROL", literacyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("literacyAssessmentEvents_TREATMENT", literacyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    model.addAttribute("literacyLearningEvents_CONTROL", literacyLearningEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("literacyLearningEvents_TREATMENT", literacyLearningEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    model.addAttribute("numeracyAssessmentEvents_CONTROL", numeracyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("numeracyAssessmentEvents_TREATMENT", numeracyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    model.addAttribute("numeracyLearningEvents_CONTROL", numeracyLearningEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("numeracyLearningEvents_TREATMENT", numeracyLearningEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    
    model.addAttribute("studentCount_CONTROL", countStudents(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("studentCount_TREATMENT", countStudents(researchExperiment, ExperimentGroup.TREATMENT));

    addMasteryPerDay(researchExperiment, model);
    addPhonemicAwarenessMasteryPerDay(researchExperiment, model);
    addFamiliarWordReadingMasteryPerDay(researchExperiment, model);
    addSyllableNamingMasteryPerDay(researchExperiment, model);
    addOralReadingFluencyWordsPerMinutePerDay(researchExperiment, model);

    return "analytics/research/experiments/id";
  }

  /**
   * Counts the unique students (Android IDs) that have reported any type of event in the given experiment group.
   */
  private int countStudents(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) {
    Set<String> androidIds = Stream.of(
        literacyAssessmentEventDao.readAll(researchExperiment, experimentGroup).stream().map(event -> event.getAndroidId()),
        literacyLearningEventDao.readAll(researchExperiment, experimentGroup).stream().map(event -> event.getAndroidId()),
        numeracyAssessmentEventDao.readAll(researchExperiment, experimentGroup).stream().map(event -> event.getAndroidId()),
        numeracyLearningEventDao.readAll(researchExperiment, experimentGroup).stream().map(event -> event.getAndroidId())
    ).flatMap(stream -> stream).collect(Collectors.toSet());
    return androidIds.size();
  }

  /**
   * Adds the average LETTER_IDENTIFICATION mastery of each experiment group, per day from 30 days ago until now.
   */
  private void addMasteryPerDay(ResearchExperiment researchExperiment, Model model) {
    List<Long> letterSoundIds = letterSoundDao.readAll().stream()
        .filter(ls -> ls.getUsageCount() > 0)
        .map(LetterSound::getId)
        .toList();
    List<LiteracyAssessmentEvent> events_CONTROL = readLetterIdentificationEvents(researchExperiment, ExperimentGroup.CONTROL);
    List<LiteracyAssessmentEvent> events_TREATMENT = readLetterIdentificationEvents(researchExperiment, ExperimentGroup.TREATMENT);

    List<String> dayList = new ArrayList<>();
    List<Integer> masteryPerDayList_CONTROL = new ArrayList<>();
    List<Integer> masteryPerDayList_TREATMENT = new ArrayList<>();
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Calendar calendarNow = Calendar.getInstance();
    Calendar day = (Calendar) calendarNow.clone();
    day.add(Calendar.DAY_OF_YEAR, -30);
    while (!day.after(calendarNow)) {
      dayList.add(simpleDateFormat.format(day.getTime()));
      masteryPerDayList_CONTROL.add(ExperimentMasteryHelper.getAverageMasteryPercentage(events_CONTROL, letterSoundIds, day));
      masteryPerDayList_TREATMENT.add(ExperimentMasteryHelper.getAverageMasteryPercentage(events_TREATMENT, letterSoundIds, day));
      day.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("dayList", dayList);
    model.addAttribute("masteryPerDayList_CONTROL", masteryPerDayList_CONTROL);
    model.addAttribute("masteryPerDayList_TREATMENT", masteryPerDayList_TREATMENT);
  }

  /**
   * Adds the average PHONEMIC_AWARENESS mastery of each experiment group, per day from 30 days ago until now.
   */
  private void addPhonemicAwarenessMasteryPerDay(ResearchExperiment researchExperiment, Model model) {
    List<Long> soundIds = soundDao.readAll().stream()
        .filter(s -> s.getUsageCount() > 0)
        .map(Sound::getId)
        .toList();
    List<LiteracyAssessmentEvent> events_CONTROL = readPhonemicAwarenessEvents(researchExperiment, ExperimentGroup.CONTROL);
    List<LiteracyAssessmentEvent> events_TREATMENT = readPhonemicAwarenessEvents(researchExperiment, ExperimentGroup.TREATMENT);

    List<Integer> phonemicAwarenessMasteryPerDayList_CONTROL = new ArrayList<>();
    List<Integer> phonemicAwarenessMasteryPerDayList_TREATMENT = new ArrayList<>();
    Calendar calendarNow = Calendar.getInstance();
    Calendar day = (Calendar) calendarNow.clone();
    day.add(Calendar.DAY_OF_YEAR, -30);
    while (!day.after(calendarNow)) {
      phonemicAwarenessMasteryPerDayList_CONTROL.add(ExperimentMasteryHelper.getAverageSoundMasteryPercentage(events_CONTROL, soundIds, day));
      phonemicAwarenessMasteryPerDayList_TREATMENT.add(ExperimentMasteryHelper.getAverageSoundMasteryPercentage(events_TREATMENT, soundIds, day));
      day.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("phonemicAwarenessMasteryPerDayList_CONTROL", phonemicAwarenessMasteryPerDayList_CONTROL);
    model.addAttribute("phonemicAwarenessMasteryPerDayList_TREATMENT", phonemicAwarenessMasteryPerDayList_TREATMENT);
  }

  /**
   * Adds the average FAMILIAR_WORD_READING mastery of each experiment group, per day from 30 days ago until now.
   */
  private void addFamiliarWordReadingMasteryPerDay(ResearchExperiment researchExperiment, Model model) {
    List<Long> wordIds = wordDao.readAll().stream()
        .filter(w -> w.getUsageCount() > 0)
        .map(Word::getId)
        .toList();
    List<LiteracyAssessmentEvent> events_CONTROL = readFamiliarWordReadingEvents(researchExperiment, ExperimentGroup.CONTROL);
    List<LiteracyAssessmentEvent> events_TREATMENT = readFamiliarWordReadingEvents(researchExperiment, ExperimentGroup.TREATMENT);

    List<Integer> familiarWordReadingMasteryPerDayList_CONTROL = new ArrayList<>();
    List<Integer> familiarWordReadingMasteryPerDayList_TREATMENT = new ArrayList<>();
    Calendar calendarNow = Calendar.getInstance();
    Calendar day = (Calendar) calendarNow.clone();
    day.add(Calendar.DAY_OF_YEAR, -30);
    while (!day.after(calendarNow)) {
      familiarWordReadingMasteryPerDayList_CONTROL.add(ExperimentMasteryHelper.getAverageWordMasteryPercentage(events_CONTROL, wordIds, day));
      familiarWordReadingMasteryPerDayList_TREATMENT.add(ExperimentMasteryHelper.getAverageWordMasteryPercentage(events_TREATMENT, wordIds, day));
      day.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("familiarWordReadingMasteryPerDayList_CONTROL", familiarWordReadingMasteryPerDayList_CONTROL);
    model.addAttribute("familiarWordReadingMasteryPerDayList_TREATMENT", familiarWordReadingMasteryPerDayList_TREATMENT);
  }

  /**
   * Adds the average SYLLABLE_NAMING mastery of each experiment group, per day from 30 days ago until now.
   * <p>
   * Syllables are not stored as content, so the mastery is relative to all the syllables that have been
   * assessed in the experiment (in either group).
   */
  private void addSyllableNamingMasteryPerDay(ResearchExperiment researchExperiment, Model model) {
    List<LiteracyAssessmentEvent> events_CONTROL = readSyllableNamingEvents(researchExperiment, ExperimentGroup.CONTROL);
    List<LiteracyAssessmentEvent> events_TREATMENT = readSyllableNamingEvents(researchExperiment, ExperimentGroup.TREATMENT);
    List<String> syllableKeys = SyllableMasteryHelper.getSyllableKeys(
        Stream.concat(events_CONTROL.stream(), events_TREATMENT.stream()).toList());

    List<Integer> syllableNamingMasteryPerDayList_CONTROL = new ArrayList<>();
    List<Integer> syllableNamingMasteryPerDayList_TREATMENT = new ArrayList<>();
    Calendar calendarNow = Calendar.getInstance();
    Calendar day = (Calendar) calendarNow.clone();
    day.add(Calendar.DAY_OF_YEAR, -30);
    while (!day.after(calendarNow)) {
      syllableNamingMasteryPerDayList_CONTROL.add(ExperimentMasteryHelper.getAverageSyllableMasteryPercentage(events_CONTROL, syllableKeys, day));
      syllableNamingMasteryPerDayList_TREATMENT.add(ExperimentMasteryHelper.getAverageSyllableMasteryPercentage(events_TREATMENT, syllableKeys, day));
      day.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("syllableNamingMasteryPerDayList_CONTROL", syllableNamingMasteryPerDayList_CONTROL);
    model.addAttribute("syllableNamingMasteryPerDayList_TREATMENT", syllableNamingMasteryPerDayList_TREATMENT);
  }

  /**
   * Adds the words per minute of each experiment group, per day from 30 days ago until now. The
   * speed of a group is the total number of words read by all of its students, divided by the total
   * time they spent reading (see {@link OralReadingFluencyHelper#getWordsPerMinute}).
   */
  private void addOralReadingFluencyWordsPerMinutePerDay(ResearchExperiment researchExperiment, Model model) {
    List<String> dayList = new ArrayList<>();
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Calendar calendarNow = Calendar.getInstance();
    Calendar day = (Calendar) calendarNow.clone();
    day.add(Calendar.DAY_OF_YEAR, -30);
    while (!day.after(calendarNow)) {
      dayList.add(simpleDateFormat.format(day.getTime()));
      day.add(Calendar.DAY_OF_YEAR, 1);
    }

    // Share the lookup, so that each storybook is only loaded from the database once
    Function<Long, List<Integer>> wordsPerChapterLookup = storyBookWordCountService.createWordsPerChapterLookup();
    model.addAttribute("oralReadingFluencyWpmPerDayList_CONTROL", OralReadingFluencyHelper.getWordsPerMinute(
        readOralReadingFluencyEvents(researchExperiment, ExperimentGroup.CONTROL), dayList, wordsPerChapterLookup));
    model.addAttribute("oralReadingFluencyWpmPerDayList_TREATMENT", OralReadingFluencyHelper.getWordsPerMinute(
        readOralReadingFluencyEvents(researchExperiment, ExperimentGroup.TREATMENT), dayList, wordsPerChapterLookup));
  }

  private List<LiteracyLearningEvent> readOralReadingFluencyEvents(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) {
    return literacyLearningEventDao.readAll(researchExperiment, experimentGroup).stream()
        .filter(event -> event.getLiteracySkill() == LiteracySkill.ORAL_READING_FLUENCY)
        .toList();
  }

  private List<LiteracyAssessmentEvent> readSyllableNamingEvents(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) {
    return literacyAssessmentEventDao.readAll(researchExperiment, experimentGroup).stream()
        .filter(event -> event.getLiteracySkill() == LiteracySkill.SYLLABLE_NAMING)
        .toList();
  }

  private List<LiteracyAssessmentEvent> readFamiliarWordReadingEvents(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) {
    return literacyAssessmentEventDao.readAll(researchExperiment, experimentGroup).stream()
        .filter(event -> event.getLiteracySkill() == LiteracySkill.FAMILIAR_WORD_READING)
        .toList();
  }

  private List<LiteracyAssessmentEvent> readPhonemicAwarenessEvents(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) {
    return literacyAssessmentEventDao.readAll(researchExperiment, experimentGroup).stream()
        .filter(event -> event.getLiteracySkill() == LiteracySkill.PHONEMIC_AWARENESS)
        .toList();
  }

  private List<LiteracyAssessmentEvent> readLetterIdentificationEvents(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) {
    return literacyAssessmentEventDao.readAll(researchExperiment, experimentGroup).stream()
        .filter(event -> event.getLiteracySkill() == LiteracySkill.LETTER_IDENTIFICATION)
        .toList();
  }
}
