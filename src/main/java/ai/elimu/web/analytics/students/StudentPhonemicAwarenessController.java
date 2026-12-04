package ai.elimu.web.analytics.students;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.util.AnalyticsHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}/PHONEMIC_AWARENESS")
@RequiredArgsConstructor
@Slf4j
public class StudentPhonemicAwarenessController {

  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    List<LiteracyAssessmentEvent> literacyAssessmentEvents = literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.PHONEMIC_AWARENESS);
    model.addAttribute("literacyAssessmentEvents", literacyAssessmentEvents);

    // Prepare chart data - average mastery score per day. The events are already ordered by timestamp.
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Map<String, List<Float>> masteryScoresByDayMap = new LinkedHashMap<>();
    for (LiteracyAssessmentEvent event : literacyAssessmentEvents) {
      if (event.getMasteryScore() != null) {
        String eventDay = simpleDateFormat.format(event.getTimestamp().getTime());
        masteryScoresByDayMap.computeIfAbsent(eventDay, day -> new ArrayList<>()).add(event.getMasteryScore());
      }
    }
    List<Double> averageMasteryScoreList = masteryScoresByDayMap.values().stream()
        .map(masteryScores -> masteryScores.stream().collect(Collectors.averagingDouble(Float::doubleValue)))
        .collect(Collectors.toList());
    model.addAttribute("dayList", masteryScoresByDayMap.keySet());
    model.addAttribute("averageMasteryScoreList", averageMasteryScoreList);

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/phonemic-awareness";
  }
}
