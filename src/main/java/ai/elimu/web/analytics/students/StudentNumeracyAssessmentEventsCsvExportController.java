package ai.elimu.web.analytics.students;

import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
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
@RequestMapping("/analytics/students/{studentId}/numeracy-assessment-events.csv")
@RequiredArgsConstructor
@Slf4j
public class StudentNumeracyAssessmentEventsCsvExportController {

  private final StudentDao studentDao;
  private final NumeracyAssessmentEventDao numeracyAssessmentEventDao;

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

    List<NumeracyAssessmentEvent> numeracyAssessmentEvents = numeracyAssessmentEventDao.readAll(student.getAndroidId());
    log.info("numeracyAssessmentEvents.size(): " + numeracyAssessmentEvents.size());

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
            "numeracy_skill"
        ).build();
    StringWriter stringWriter = new StringWriter();
    CSVPrinter csvPrinter = new CSVPrinter(stringWriter, csvFormat);
    for (NumeracyAssessmentEvent numeracyAssessmentEvent : numeracyAssessmentEvents) {
      csvPrinter.printRecord(
          numeracyAssessmentEvent.getId(),
          numeracyAssessmentEvent.getTimestamp().getTimeInMillis(),
          numeracyAssessmentEvent.getPackageName(),
          numeracyAssessmentEvent.getPackageVersion(),
          numeracyAssessmentEvent.getMasteryScore(),
          numeracyAssessmentEvent.getTimeSpentMs(),
          numeracyAssessmentEvent.getAdditionalData(),
          numeracyAssessmentEvent.getResearchExperiment(),
          numeracyAssessmentEvent.getExperimentGroup(),
          numeracyAssessmentEvent.getNumeracySkill()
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
