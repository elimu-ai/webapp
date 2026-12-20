package ai.elimu.web.analytics.students;

import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.util.AnalyticsHelper;
import ai.elimu.util.OralReadingFluencyHelper;
import ai.elimu.web.analytics.StoryBookWordCountService;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}/ORAL_READING_FLUENCY")
@RequiredArgsConstructor
@Slf4j
public class StudentOralReadingFluencyController {

  private final StudentDao studentDao;
  private final LiteracyLearningEventDao literacyLearningEventDao;
  private final StoryBookWordCountService storyBookWordCountService;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    List<LiteracyLearningEvent> literacyLearningEvents = literacyLearningEventDao.readAll(student.getAndroidId(), LiteracySkill.ORAL_READING_FLUENCY);
    model.addAttribute("literacyLearningEvents", literacyLearningEvents);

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

    model.addAttribute("wpmPerDayList", OralReadingFluencyHelper.getWordsPerMinute(
        literacyLearningEvents, dayList, storyBookWordCountService.createWordsPerChapterLookup()));

    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/ORAL_READING_FLUENCY";
  }
}
