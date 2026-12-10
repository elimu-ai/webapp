package ai.elimu.web.analytics.students;

import ai.elimu.dao.LetterSoundDao;
import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Sound;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.util.AnalyticsHelper;
import ai.elimu.util.RecallProbabilityHelper;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;
  private final LetterSoundDao letterSoundDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    Map<LocalDate, Map<Long, Double>> estimatesByDay = RecallProbabilityHelper.estimateByDay(
        literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.LETTER_IDENTIFICATION));

    // Prepare chart data - one value per day on the x-axis, and one line per letter-sound
    JSONArray days = new JSONArray();
    Map<Long, JSONArray> valuesByLetterSound = new LinkedHashMap<>();
    if (!estimatesByDay.isEmpty()) {
      List<LocalDate> assessmentDays = List.copyOf(estimatesByDay.keySet());
      LocalDate lastDay = assessmentDays.get(assessmentDays.size() - 1);
      // The last day's estimates include every letter-sound
      estimatesByDay.get(lastDay).keySet().forEach(id -> valuesByLetterSound.put(id, new JSONArray()));

      Map<Long, Double> estimates = Map.of();
      for (LocalDate day = assessmentDays.get(0); !day.isAfter(lastDay); day = day.plusDays(1)) {
        days.put(day.toString());
        // Days without assessments keep the previous estimates
        estimates = estimatesByDay.getOrDefault(day, estimates);
        for (Map.Entry<Long, JSONArray> entry : valuesByLetterSound.entrySet()) {
          Double estimate = estimates.get(entry.getKey());
          entry.getValue().put(estimate != null ? estimate : JSONObject.NULL);
        }
      }
    }

    JSONArray datasets = new JSONArray();
    valuesByLetterSound.forEach((id, values) ->
        datasets.put(new JSONObject().put("label", getLabel(id)).put("data", values)));
    model.addAttribute("chartDataJson", new JSONObject().put("labels", days).put("datasets", datasets).toString());
    model.addAttribute("letterSoundCount", valuesByLetterSound.size());

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/letter-identification";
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
}
