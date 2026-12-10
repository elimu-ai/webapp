package ai.elimu.web.analytics.students;

import ai.elimu.dao.LetterSoundAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.util.AnalyticsHelper;
import ai.elimu.util.RecallProbabilityHelper;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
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
  private final LetterSoundAssessmentEventDao letterSoundAssessmentEventDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    Map<LocalDate, Map<String, Double>> estimatesByDay =
        RecallProbabilityHelper.estimateByDay(letterSoundAssessmentEventDao.readAll(student.getAndroidId()));

    // Prepare chart data - one value per day on the x-axis, and one line per letter-sound
    JSONArray days = new JSONArray();
    Map<String, JSONArray> valuesByLetterSound = new LinkedHashMap<>();
    if (!estimatesByDay.isEmpty()) {
      List<LocalDate> assessmentDays = List.copyOf(estimatesByDay.keySet());
      LocalDate lastDay = assessmentDays.get(assessmentDays.size() - 1);
      // The last day's estimates include every letter-sound
      estimatesByDay.get(lastDay).keySet().forEach(label -> valuesByLetterSound.put(label, new JSONArray()));

      Map<String, Double> estimates = Map.of();
      for (LocalDate day = assessmentDays.get(0); !day.isAfter(lastDay); day = day.plusDays(1)) {
        days.put(day.toString());
        // Days without assessments keep the previous estimates
        estimates = estimatesByDay.getOrDefault(day, estimates);
        for (Map.Entry<String, JSONArray> entry : valuesByLetterSound.entrySet()) {
          Double estimate = estimates.get(entry.getKey());
          entry.getValue().put(estimate != null ? estimate : JSONObject.NULL);
        }
      }
    }

    JSONArray datasets = new JSONArray();
    valuesByLetterSound.forEach((label, values) -> datasets.put(new JSONObject().put("label", label).put("data", values)));
    model.addAttribute("chartDataJson", new JSONObject().put("labels", days).put("datasets", datasets).toString());
    model.addAttribute("letterSoundCount", valuesByLetterSound.size());

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/letter-identification";
  }
}
