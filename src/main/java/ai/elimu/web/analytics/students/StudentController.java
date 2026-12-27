package ai.elimu.web.analytics.students;

import ai.elimu.dao.LetterSoundDao;
import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.dao.NumeracyLearningEventDao;
import ai.elimu.dao.SoundDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.dao.WordDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import ai.elimu.entity.analytics.NumeracyLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Sound;
import ai.elimu.entity.content.Word;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.model.v2.enums.content.NumeracySkill;
import ai.elimu.util.AnalyticsHelper;
import ai.elimu.util.AssessmentEventCountHelper;
import ai.elimu.util.LearningEventCountHelper;
import ai.elimu.util.LetterSoundMasteryHelper;
import ai.elimu.util.SoundMasteryHelper;
import ai.elimu.util.SyllableMasteryHelper;
import ai.elimu.util.WordMasteryHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}")
@RequiredArgsConstructor
@Slf4j
public class StudentController {

  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;
  private final LiteracyLearningEventDao literacyLearningEventDao;
  private final NumeracyAssessmentEventDao numeracyAssessmentEventDao;
  private final NumeracyLearningEventDao numeracyLearningEventDao;
  private final LetterSoundDao letterSoundDao;
  private final SoundDao soundDao;
  private final WordDao wordDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);
    log.info("student.getAndroidId(): " + student.getAndroidId());


    model.addAttribute("literacySkills", LiteracySkill.values());
    model.addAttribute("numeracySkills", NumeracySkill.values());

    List<LiteracyAssessmentEvent> allLiteracyAssessmentEvents = literacyAssessmentEventDao.readAll(student.getAndroidId());
    List<NumeracyAssessmentEvent> allNumeracyAssessmentEvents = numeracyAssessmentEventDao.readAll(student.getAndroidId());


    Map<String, Integer> assessmentEventCounts = new HashMap<>();
    for (LiteracySkill literacySkill : LiteracySkill.values()) {
      assessmentEventCounts.put(literacySkill.name(), 0);
    }
    for (NumeracySkill numeracySkill : NumeracySkill.values()) {
      assessmentEventCounts.put(numeracySkill.name(), 0);
    }
    for (LiteracyAssessmentEvent event : allLiteracyAssessmentEvents) {
      assessmentEventCounts.merge(event.getLiteracySkill().name(), 1, Integer::sum);
    }
    for (NumeracyAssessmentEvent event : allNumeracyAssessmentEvents) {
      assessmentEventCounts.merge(event.getNumeracySkill().name(), 1, Integer::sum);
    }
    model.addAttribute("assessmentEventCounts", assessmentEventCounts);

    List<LiteracyAssessmentEvent> literacyAssessmentEvents = allLiteracyAssessmentEvents.stream()
        .filter(event -> event.getLiteracySkill() == LiteracySkill.LETTER_IDENTIFICATION).toList();
    List<Long> letterSoundIds = letterSoundDao.readAll().stream().map(LetterSound::getId).toList();
    List<LiteracyAssessmentEvent> phonemicAwarenessEvents = allLiteracyAssessmentEvents.stream()
        .filter(event -> event.getLiteracySkill() == LiteracySkill.PHONEMIC_AWARENESS).toList();
    List<Long> soundIds = soundDao.readAll().stream().map(Sound::getId).toList();
    List<LiteracyAssessmentEvent> familiarWordReadingEvents = literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.FAMILIAR_WORD_READING);
    List<Long> wordIds = wordDao.readAll().stream().map(Word::getId).toList();
    List<LiteracyAssessmentEvent> syllableNamingEvents = literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.SYLLABLE_NAMING);
    List<String> syllableKeys = SyllableMasteryHelper.getSyllableKeys(syllableNamingEvents);
    model.addAttribute("masteryPercentages", Map.of(
        LiteracySkill.LETTER_IDENTIFICATION.name(),
        LetterSoundMasteryHelper.getMasteryPercentage(literacyAssessmentEvents, letterSoundIds, Calendar.getInstance()),
        LiteracySkill.PHONEMIC_AWARENESS.name(),
        SoundMasteryHelper.getMasteryPercentage(phonemicAwarenessEvents, soundIds, Calendar.getInstance()),
        LiteracySkill.FAMILIAR_WORD_READING.name(),
        WordMasteryHelper.getMasteryPercentage(familiarWordReadingEvents, wordIds, Calendar.getInstance()),
        LiteracySkill.SYLLABLE_NAMING.name(),
        SyllableMasteryHelper.getMasteryPercentage(syllableNamingEvents, syllableKeys, Calendar.getInstance())));

    // Generate a list of days from 30 days ago until now
    List<String> dayList = new ArrayList<>();
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Calendar day = Calendar.getInstance();
    day.add(Calendar.DAY_OF_YEAR, -30);
    Calendar calendarNow = Calendar.getInstance();
    while (!day.after(calendarNow)) {
      dayList.add(simpleDateFormat.format(day.getTime()));
      day.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("dayList", dayList);

    model.addAttribute("masteryScore0CountPerDayList", AssessmentEventCountHelper.getEventCountPerDay(allLiteracyAssessmentEvents, dayList, 0));
    model.addAttribute("masteryScore1CountPerDayList", AssessmentEventCountHelper.getEventCountPerDay(allLiteracyAssessmentEvents, dayList, 1));

    List<LiteracyLearningEvent> literacyLearningEvents = literacyLearningEventDao.readAll(student.getAndroidId());
    model.addAttribute("literacyLearningEventCountPerDayList", LearningEventCountHelper.getEventCountPerDay(literacyLearningEvents, dayList));

    model.addAttribute("numeracyMasteryScore0CountPerDayList", AssessmentEventCountHelper.getEventCountPerDay(allNumeracyAssessmentEvents, dayList, 0));
    model.addAttribute("numeracyMasteryScore1CountPerDayList", AssessmentEventCountHelper.getEventCountPerDay(allNumeracyAssessmentEvents, dayList, 1));

    List<NumeracyLearningEvent> numeracyLearningEvents = numeracyLearningEventDao.readAll(student.getAndroidId());
    model.addAttribute("numeracyLearningEventCountPerDayList", LearningEventCountHelper.getEventCountPerDay(numeracyLearningEvents, dayList));

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/id";
  }
}
