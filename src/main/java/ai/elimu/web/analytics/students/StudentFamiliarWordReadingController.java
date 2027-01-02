package ai.elimu.web.analytics.students;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.dao.WordDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.entity.content.Word;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.LiteracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import ai.elimu.util.AnalyticsHelper;
import ai.elimu.util.WordMasteryHelper;
import ai.elimu.util.WordSpeedHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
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
@RequestMapping("/analytics/students/{studentId}/FAMILIAR_WORD_READING")
@RequiredArgsConstructor
@Slf4j
public class StudentFamiliarWordReadingController {

  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;
  private final LiteracyLearningEventDao literacyLearningEventDao;
  private final WordDao wordDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    List<LiteracyAssessmentEvent> literacyAssessmentEvents = literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.FAMILIAR_WORD_READING);
    model.addAttribute("literacyAssessmentEvents", literacyAssessmentEvents);

    List<LiteracyLearningEvent> literacyLearningEvents = literacyLearningEventDao.readAll(student.getAndroidId(), LiteracySkill.FAMILIAR_WORD_READING);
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

    // Group the events by word. The events are already ordered by timestamp, newest first.
    Map<Long, List<LiteracyAssessmentEvent>> eventsByWordIdMap = new TreeMap<>();
    for (LiteracyAssessmentEvent event : literacyAssessmentEvents) {
      Long wordId = extractWordId(event.getAdditionalData());
      if ((wordId != null) && (event.getMasteryScore() != null)) {
        eventsByWordIdMap.computeIfAbsent(wordId, id -> new ArrayList<>()).add(event);
      }
    }

    // Prepare one dataset per word, with mastery per day
    Map<String, List<Float>> datasets = new LinkedHashMap<>();
    eventsByWordIdMap.forEach((wordId, wordEvents) -> {
      List<Float> masteryPerDayList = new ArrayList<>();
      Calendar lastDayOfEvents = (Calendar) calendar30DaysAgo.clone();
      while (!lastDayOfEvents.after(calendarNow)) {
        // Lookup assessment events up until this day
        List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
        for (LiteracyAssessmentEvent event : wordEvents) {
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
      datasets.put(getLabel(wordId), masteryPerDayList);
    });
    model.addAttribute("datasets", datasets);

    List<Long> wordIds = wordDao.readAll().stream()
        .filter(w -> w.getUsageCount() > 0)
        .map(Word::getId)
        .toList();
    List<Integer> overallMasteryPerDayList = new ArrayList<>();
    Calendar timeOfMastery = (Calendar) calendar30DaysAgo.clone();
    while (!timeOfMastery.after(calendarNow)) {
      overallMasteryPerDayList.add(WordMasteryHelper.getMasteryPercentage(literacyAssessmentEvents, wordIds, timeOfMastery));
      timeOfMastery.add(Calendar.DAY_OF_YEAR, 1);
    }
    model.addAttribute("overallMasteryPerDayList", overallMasteryPerDayList);
    model.addAttribute("masteryPercentage", WordMasteryHelper.getMasteryPercentage(literacyAssessmentEvents, wordIds, calendarNow));
    model.addAttribute("cwpmPerDayList", WordSpeedHelper.getCorrectWordsPerMinute(literacyAssessmentEvents, dayList));

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/FAMILIAR_WORD_READING";
  }

  /**
   * E.g. "cat"
   */
  private String getLabel(Long wordId) {
    Word word = wordDao.read(wordId);
    if (word == null) {
      return "Word #" + wordId;
    }
    return word.getText();
  }

  private static Long extractWordId(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      return new JSONObject(additionalData).getLong("word_id");
    } catch (JSONException e) {
      return null;
    }
  }
}
