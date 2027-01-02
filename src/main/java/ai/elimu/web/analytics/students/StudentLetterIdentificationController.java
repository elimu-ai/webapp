package ai.elimu.web.analytics.students;

import ai.elimu.dao.LetterSoundDao;
import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Sound;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import ai.elimu.util.AnalyticsHelper;
import ai.elimu.util.LetterSoundMasteryHelper;
import ai.elimu.util.LetterSoundSpeedHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}/LETTER_IDENTIFICATION")
@RequiredArgsConstructor
@Slf4j
public class StudentLetterIdentificationController {

  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;
  private final LiteracyLearningEventDao literacyLearningEventDao;
  private final LetterSoundDao letterSoundDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    List<LiteracyAssessmentEvent> literacyAssessmentEvents = literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.LETTER_IDENTIFICATION);
    model.addAttribute("literacyAssessmentEvents", literacyAssessmentEvents);

    List<LiteracyLearningEvent> literacyLearningEvents = literacyLearningEventDao.readAll(student.getAndroidId(), LiteracySkill.LETTER_IDENTIFICATION);
    model.addAttribute("literacyLearningEvents", literacyLearningEvents);

    // Generate a list of days from 30 days ago until now
    List<String> dayList = new ArrayList<>();
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Calendar calendar30DaysAgo = Calendar.getInstance();
    calendar30DaysAgo.add(Calendar.DAY_OF_YEAR, -30);
    Calendar calendarNow = Calendar.getInstance();
    Calendar day = (Calendar) calendar30DaysAgo.clone();
    while (!day.after(calendarNow)) {
      String dayAsString = simpleDateFormat.format(day.getTime());
      dayList.add(dayAsString);
      day.add(Calendar.DAY_OF_YEAR, 1);
    }
    log.info("dayList: " + dayList);
    model.addAttribute("dayList", dayList);

    model.addAttribute("clspmPerDayList", LetterSoundSpeedHelper.getCorrectLetterSoundsPerMinute(literacyAssessmentEvents, dayList));

    // Prepare one dataset per letter-sound, with mastery per day
    Map<String, List<Float>> datasets = new HashMap<>();
    for (LetterSound letterSound : letterSoundDao.readAll()) {
      // Calculate mastery per day for this letter-sound
      List<Float> masteryPerDayList = new ArrayList<>();
      Calendar lastDayOfEvents = (Calendar) calendar30DaysAgo.clone();
      while (!lastDayOfEvents.after(calendarNow)) {
        // Lookup assessment events up until this day
        List<LiteracyAssessmentEvent> assessmentEvents = literacyAssessmentEvents.stream()
            .filter(event -> event.getTimestamp().before(lastDayOfEvents))
            .filter(event -> letterSound.getId().equals(extractLetterSoundId(event.getAdditionalData())))
            .collect(Collectors.toList());
        
        // Convert from JPA to Gson
        List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
        for (LiteracyAssessmentEvent assessmentEvent : assessmentEvents) {
          AssessmentEventGson assessmentEventGson = new LiteracyAssessmentEventGson();
          assessmentEventGson.setTimestamp(assessmentEvent.getTimestamp());
          assessmentEventGson.setMasteryScore(assessmentEvent.getMasteryScore());
          assessmentEventGsons.add(assessmentEventGson);
        }
        float recallProbability = SpacedRepetitionHelper.getRecallProbability(assessmentEventGsons, lastDayOfEvents);
        masteryPerDayList.add(recallProbability);
        
        lastDayOfEvents.add(Calendar.DAY_OF_YEAR, 1);
      }
      datasets.put(getLabel(letterSound.getId()), masteryPerDayList);
    }
    model.addAttribute("datasets", datasets);

    List<Long> letterSoundIds = letterSoundDao.readAll().stream()
        .filter(ls -> ls.getUsageCount() > 0)
        .map(LetterSound::getId)
        .toList();
    List<Integer> overallMasteryPerDayList = new ArrayList<>();
    Calendar timeOfMastery = (Calendar) calendar30DaysAgo.clone();
    while (!timeOfMastery.after(calendarNow)) {
      overallMasteryPerDayList.add(LetterSoundMasteryHelper.getMasteryPercentage(literacyAssessmentEvents, letterSoundIds, timeOfMastery));
      timeOfMastery.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("overallMasteryPerDayList", overallMasteryPerDayList);
    model.addAttribute("masteryPercentage", LetterSoundMasteryHelper.getMasteryPercentage(literacyAssessmentEvents, letterSoundIds, calendarNow));

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/LETTER_IDENTIFICATION";
  }

  /**
   * E.g. "/ʃ/ → sh"
   */
  private String getLabel(Long letterSoundId) {
    LetterSound letterSound = letterSoundDao.read(letterSoundId);
    if (letterSound == null) {
      return "LetterSound #" + letterSoundId;
    }
    String sounds = letterSound.getSounds().stream().map(Sound::getValueIpa).collect(Collectors.joining());
    String letters = letterSound.getLetters().stream().map(Letter::getText).collect(Collectors.joining());
    return "/" + sounds + "/ → " + letters;
  }

  private static Long extractLetterSoundId(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      return new JSONObject(additionalData).getLong("letter_sound_id");
    } catch (JSONException e) {
      return null;
    }
  }
}
