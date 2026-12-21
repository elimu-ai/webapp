package ai.elimu.web.analytics.students;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import ai.elimu.util.AnalyticsHelper;
import ai.elimu.util.SyllableMasteryHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}/SYLLABLE_NAMING")
@RequiredArgsConstructor
@Slf4j
public class StudentSyllableNamingController {

  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;
  private final LiteracyLearningEventDao literacyLearningEventDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    List<LiteracyAssessmentEvent> literacyAssessmentEvents = literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.SYLLABLE_NAMING);
    model.addAttribute("literacyAssessmentEvents", literacyAssessmentEvents);

    List<LiteracyLearningEvent> literacyLearningEvents = literacyLearningEventDao.readAll(student.getAndroidId(), LiteracySkill.SYLLABLE_NAMING);
    model.addAttribute("literacyLearningEvents", literacyLearningEvents);

    // Generate a list of days from 30 days ago until now
    List<String> dayList = new ArrayList<>();
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Calendar calendar30DaysAgo = Calendar.getInstance();
    calendar30DaysAgo.add(Calendar.DAY_OF_YEAR, -30);
    Calendar calendarNow = Calendar.getInstance();
    Calendar day = (Calendar) calendar30DaysAgo.clone();
    while (!day.after(calendarNow)) {
      dayList.add(simpleDateFormat.format(day.getTime()));
      day.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("dayList", dayList);

    // Group the events by syllable. The events are already ordered by timestamp, newest first.
    Map<String, List<LiteracyAssessmentEvent>> eventsBySyllableTextMap = new TreeMap<>();
    for (LiteracyAssessmentEvent event : literacyAssessmentEvents) {
      String syllableText = SyllableMasteryHelper.extractSyllableText(event.getAdditionalData());
      if ((syllableText != null) && (event.getMasteryScore() != null)) {
        eventsBySyllableTextMap.computeIfAbsent(syllableText, text -> new ArrayList<>()).add(event);
      }
    }

    // Prepare one dataset per syllable, with mastery per day
    Map<String, List<Float>> datasets = new LinkedHashMap<>();
    eventsBySyllableTextMap.forEach((syllableText, syllableEvents) -> {
      List<Float> masteryPerDayList = new ArrayList<>();
      Calendar lastDayOfEvents = (Calendar) calendar30DaysAgo.clone();
      while (!lastDayOfEvents.after(calendarNow)) {
        // Lookup assessment events up until this day
        List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
        for (LiteracyAssessmentEvent event : syllableEvents) {
          if (event.getTimestamp().before(lastDayOfEvents)) {
            AssessmentEventGson assessmentEventGson = new LiteracyAssessmentEventGson();
            assessmentEventGson.setTimestamp(event.getTimestamp());
            assessmentEventGson.setMasteryScore(event.getMasteryScore());
            assessmentEventGsons.add(assessmentEventGson);
          }
        }
        masteryPerDayList.add(SpacedRepetitionHelper.getRecallProbability(assessmentEventGsons, lastDayOfEvents));

        lastDayOfEvents.add(Calendar.DAY_OF_YEAR, 1);
      }
      datasets.put(syllableText, masteryPerDayList);
    });
    model.addAttribute("datasets", datasets);

    // Syllables are not stored as content, so the mastery is relative to the syllables the student has been assessed on
    List<String> syllableTexts = SyllableMasteryHelper.getSyllableTexts(literacyAssessmentEvents);
    List<Integer> overallMasteryPerDayList = new ArrayList<>();
    Calendar timeOfMastery = (Calendar) calendar30DaysAgo.clone();
    while (!timeOfMastery.after(calendarNow)) {
      overallMasteryPerDayList.add(SyllableMasteryHelper.getMasteryPercentage(literacyAssessmentEvents, syllableTexts, timeOfMastery));
      timeOfMastery.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("overallMasteryPerDayList", overallMasteryPerDayList);
    model.addAttribute("masteryPercentage", SyllableMasteryHelper.getMasteryPercentage(literacyAssessmentEvents, syllableTexts, calendarNow));

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/SYLLABLE_NAMING";
  }
}
