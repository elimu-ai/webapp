package ai.elimu.web.analytics.students;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.util.AnalyticsHelper;
import java.util.List;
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

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/phonemic-awareness";
  }
}
