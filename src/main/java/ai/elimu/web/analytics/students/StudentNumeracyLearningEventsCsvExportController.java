package ai.elimu.web.analytics.students;

import ai.elimu.dao.NumeracyLearningEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.NumeracyLearningEvent;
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
@RequestMapping("/analytics/students/{studentId}/numeracy-learning-events.csv")
@RequiredArgsConstructor
@Slf4j
public class StudentNumeracyLearningEventsCsvExportController {

  private final StudentDao studentDao;
  private final NumeracyLearningEventDao numeracyLearningEventDao;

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

    List<NumeracyLearningEvent> numeracyLearningEvents = numeracyLearningEventDao.readAll(student.getAndroidId());
    log.info("numeracyLearningEvents.size(): " + numeracyLearningEvents.size());

    CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
        .setHeader(
            "id",
            "timestamp",
            "package_name",
            "package_version",
            "additional_data",
            "research_experiment",
            "experiment_group",
            "numeracy_skill"
        ).build();
    StringWriter stringWriter = new StringWriter();
    CSVPrinter csvPrinter = new CSVPrinter(stringWriter, csvFormat);
    for (NumeracyLearningEvent numeracyLearningEvent : numeracyLearningEvents) {
      csvPrinter.printRecord(
          numeracyLearningEvent.getId(),
          numeracyLearningEvent.getTimestamp().getTimeInMillis(),
          numeracyLearningEvent.getPackageName(),
          numeracyLearningEvent.getPackageVersion(),
          numeracyLearningEvent.getAdditionalData(),
          numeracyLearningEvent.getResearchExperiment(),
          numeracyLearningEvent.getExperimentGroup(),
          numeracyLearningEvent.getNumeracySkill()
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
