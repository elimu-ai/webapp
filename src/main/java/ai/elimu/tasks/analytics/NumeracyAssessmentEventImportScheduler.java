package ai.elimu.tasks.analytics;

import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.Language;
import ai.elimu.rest.v2.analytics.NumeracyAssessmentEventsRestController;
import ai.elimu.util.ConfigHelper;
import ai.elimu.util.DiscordHelper;
import ai.elimu.util.DiscordHelper.Channel;
import ai.elimu.util.DomainHelper;
import ai.elimu.util.csv.CsvAnalyticsExtractionHelper;
import java.io.File;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Extracts assessment events from CSV files previously received by the {@link NumeracyAssessmentEventsRestController}, and imports them into the database.
 * <p/>
 * <p>
 * Expected folder structure:
 * <pre>
 * ├── lang-ENG
 * │   ├── analytics
 * │   │   ├── android-id-e387e38700000001
 * │   │   │   └── numeracy-assessment-events
 * │   │   │       ├── e387e38700000001_4003007_numeracy-assessment-events_2026-11-09.csv
 * │   │   │       ├── e387e38700000001_4003007_numeracy-assessment-events_2026-11-10.csv
 * │   │   │       ├── e387e38700000001_4003007_numeracy-assessment-events_2026-11-11.csv
 * │   │   │       ├── e387e38700000001_4003007_numeracy-assessment-events_2026-11-14.csv
 * │   │   │       ├── e387e38700000001_4003007_numeracy-assessment-events_2026-11-18.csv
 * │   │   │       └── e387e38700000001_4003007_numeracy-assessment-events_2026-11-20.csv
 * │   │   ├── android-id-e387e38700000002
 * │   │   │   └── numeracy-assessment-events
 * │   │   │       ├── e387e38700000002_4003007_numeracy-assessment-events_2026-11-09.csv
 * │   │   │       ├── e387e38700000002_4003007_numeracy-assessment-events_2026-11-10.csv
 * │   │   │       ├── e387e38700000002_4003007_numeracy-assessment-events_2026-11-11.csv
 * </pre>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NumeracyAssessmentEventImportScheduler {

  private final NumeracyAssessmentEventDao numeracyAssessmentEventDao;
  private final StudentDao studentDao;

  @Scheduled(cron = "00 05 * * * *") // 5 minutes past every hour
  public synchronized void execute() {
    log.info("execute");

    try {
      // Lookup CSV files stored on the filesystem
      File elimuAiDir = new File(System.getProperty("user.home"), ".elimu-ai");
      File languageDir = new File(elimuAiDir, "lang-" + Language.valueOf(ConfigHelper.getProperty("content.language")));
      File analyticsDir = new File(languageDir, "analytics");
      log.info("analyticsDir: " + analyticsDir);
      analyticsDir.mkdirs();
      for (File analyticsDirFile : analyticsDir.listFiles()) {
        if (analyticsDirFile.getName().startsWith("android-id-")) {
          File androidIdDir = new File(analyticsDir, analyticsDirFile.getName());
          for (File androidIdDirFile : androidIdDir.listFiles()) {
            Long studentId = null;
            Integer eventImportCount = 0;
            if (androidIdDirFile.getName().equals("numeracy-assessment-events")) {
              File numeracyAssessmentEventsDir = new File(androidIdDir, androidIdDirFile.getName());
              for (File csvFile : numeracyAssessmentEventsDir.listFiles()) {
                log.info("csvFile: " + csvFile);

                // Convert from CSV to Java
                List<NumeracyAssessmentEvent> events = CsvAnalyticsExtractionHelper.extractNumeracyAssessmentEvents(csvFile);
                log.info("events.size(): " + events.size());

                // Store in database
                for (NumeracyAssessmentEvent event : events) {
                  // Check if the event has already been stored in the database
                  NumeracyAssessmentEvent existingNumeracyAssessmentEvent = numeracyAssessmentEventDao.read(event.getTimestamp(), event.getAndroidId(), event.getPackageName());
                  if (existingNumeracyAssessmentEvent != null) {
                    log.warn("The event has already been stored in the database. Skipping data import.");
                    continue;
                  }

                  // Generate Student ID
                  Student existingStudent = studentDao.read(event.getAndroidId());
                  if (existingStudent == null) {
                    Student student = new Student();
                    student.setAndroidId(event.getAndroidId());
                    studentDao.create(student);
                    log.info("Stored Student in database with ID " + student.getId());
                    studentId = student.getId();
                  } else {
                    studentId = existingStudent.getId();
                  }

                  // Store the event in the database
                  numeracyAssessmentEventDao.create(event);
                  log.info("Stored event in database with ID " + event.getId());
                  eventImportCount++;
                }
              }
            }
            if ((studentId != null) && (eventImportCount > 0)) {
              String contentUrl = DomainHelper.getBaseUrl() + "/analytics/students/" + studentId;
              DiscordHelper.postToChannel(Channel.ANALYTICS, "Imported " + eventImportCount + " numeracy assessment events: " + contentUrl);
            }
          }
        }
      }
    } catch (Exception e) {
      log.error("Error during data import:", e);
      DiscordHelper.postToChannel(Channel.ANALYTICS, "Error during import of numeracy assessment events: `" + e.getClass() + ": " + e.getMessage() + "`");
    }

    log.info("execute complete");
  }
}
