package ai.elimu.web.analytics.students;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}/literacy-assessment-events.csv")
@RequiredArgsConstructor
@Slf4j
public class StudentLiteracyAssessmentEventsCsvExportController {

  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;

  @GetMapping
  public void handleRequest(
      @PathVariable Long studentId,
      HttpServletResponse response,
      OutputStream outputStream
  ) throws IOException {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);
    if (student == null) {
      response.setStatus(HttpStatus.NOT_FOUND.value());
      return;
    }

    List<LiteracyAssessmentEvent> literacyAssessmentEvents = literacyAssessmentEventDao.readAll(student.getAndroidId());
    log.info("literacyAssessmentEvents.size(): " + literacyAssessmentEvents.size());

    CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
        .setHeader(
            "id",
            "timestamp",
            "package_name",
            "package_version",
            "mastery_score",
            "time_spent_ms",
            "additional_data",
            "research_experiment",
            "experiment_group",
            "literacy_skill"
        ).build();
    StringWriter stringWriter = new StringWriter();
    CSVPrinter csvPrinter = new CSVPrinter(stringWriter, csvFormat);
    for (LiteracyAssessmentEvent literacyAssessmentEvent : literacyAssessmentEvents) {
      csvPrinter.printRecord(
          literacyAssessmentEvent.getId(),
          literacyAssessmentEvent.getTimestamp().getTimeInMillis(),
          literacyAssessmentEvent.getPackageName(),
          literacyAssessmentEvent.getPackageVersion(),
          literacyAssessmentEvent.getMasteryScore(),
          literacyAssessmentEvent.getTimeSpentMs(),
          literacyAssessmentEvent.getAdditionalData(),
          literacyAssessmentEvent.getResearchExperiment(),
          literacyAssessmentEvent.getExperimentGroup(),
          literacyAssessmentEvent.getLiteracySkill()
      );
    }
    csvPrinter.flush();
    csvPrinter.close();

    byte[] bytes = stringWriter.toString().getBytes(StandardCharsets.UTF_8);
    response.setContentType("text/csv");
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    response.setContentLength(bytes.length);
    outputStream.write(bytes);
    outputStream.flush();
  }
}
