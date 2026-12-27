package ai.elimu.web.analytics.students;

import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.dao.NumeracyLearningEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import ai.elimu.entity.analytics.NumeracyLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.content.NumeracySkill;
import ai.elimu.model.v2.gson.analytics.AssessmentEventGson;
import ai.elimu.model.v2.gson.analytics.NumeracyAssessmentEventGson;
import ai.elimu.model.v2.srs.SpacedRepetitionHelper;
import ai.elimu.util.AnalyticsHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}/ONE_TO_ONE_CORRESPONDENCE")
@RequiredArgsConstructor
@Slf4j
public class StudentOneToOneCorrespondenceController {

  private final StudentDao studentDao;
  private final NumeracyAssessmentEventDao numeracyAssessmentEventDao;
  private final NumeracyLearningEventDao numeracyLearningEventDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    List<NumeracyAssessmentEvent> numeracyAssessmentEvents = numeracyAssessmentEventDao.readAll(student.getAndroidId(), NumeracySkill.ONE_TO_ONE_CORRESPONDENCE);
    model.addAttribute("numeracyAssessmentEvents", numeracyAssessmentEvents);

    List<NumeracyLearningEvent> numeracyLearningEvents = numeracyLearningEventDao.readAll(student.getAndroidId(), NumeracySkill.ONE_TO_ONE_CORRESPONDENCE);
    model.addAttribute("numeracyLearningEvents", numeracyLearningEvents);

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

    // Group the events by number (the quantity of objects), smallest first. The events are already ordered by timestamp, newest first.
    Map<List<Integer>, List<NumeracyAssessmentEvent>> eventsByNumberValuesMap = new TreeMap<>(
        (first, second) -> first.size() != second.size()
            ? Integer.compare(first.size(), second.size())
            : Arrays.compare(first.toArray(new Integer[0]), second.toArray(new Integer[0])));
    for (NumeracyAssessmentEvent event : numeracyAssessmentEvents) {
      List<Integer> numberValues = extractNumberValues(event.getAdditionalData());
      if ((numberValues != null) && (event.getMasteryScore() != null)) {
        eventsByNumberValuesMap.computeIfAbsent(numberValues, values -> new ArrayList<>()).add(event);
      }
    }

    // Prepare one dataset per number, with mastery per day
    Map<String, List<Float>> datasets = new LinkedHashMap<>();
    eventsByNumberValuesMap.forEach((numberValues, numberEvents) -> {
      List<Float> masteryPerDayList = new ArrayList<>();
      Calendar lastDayOfEvents = (Calendar) calendar30DaysAgo.clone();
      while (!lastDayOfEvents.after(calendarNow)) {
        // Lookup assessment events up until this day
        List<AssessmentEventGson> assessmentEventGsons = new ArrayList<>();
        for (NumeracyAssessmentEvent event : numberEvents) {
          if (event.getTimestamp().before(lastDayOfEvents)) {
            AssessmentEventGson assessmentEventGson = new NumeracyAssessmentEventGson();
            assessmentEventGson.setTimestamp(event.getTimestamp());
            assessmentEventGson.setMasteryScore(event.getMasteryScore());
            assessmentEventGsons.add(assessmentEventGson);
          }
        }
        masteryPerDayList.add(SpacedRepetitionHelper.getRecallProbability(assessmentEventGsons, lastDayOfEvents));

        lastDayOfEvents.add(Calendar.DAY_OF_YEAR, 1);
      }
      datasets.put(getLabel(numberValues), masteryPerDayList);
    });
    model.addAttribute("datasets", datasets);

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/ONE_TO_ONE_CORRESPONDENCE";
  }

  /**
   * E.g. "7"
   */
  private static String getLabel(List<Integer> numberValues) {
    return numberValues.stream().map(String::valueOf).collect(Collectors.joining(", "));
  }

  private static List<Integer> extractNumberValues(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      JSONArray jsonArray = new JSONObject(additionalData).getJSONArray("number_values");
      List<Integer> numberValues = new ArrayList<>();
      for (int i = 0; i < jsonArray.length(); i++) {
        numberValues.add(jsonArray.getInt(i));
      }
      return numberValues;
    } catch (JSONException e) {
      return null;
    }
  }
}
