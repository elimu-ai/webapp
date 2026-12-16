package ai.elimu.web.analytics.students;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import java.util.Calendar;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@SpringJUnitConfig(locations = {
    "file:src/main/webapp/WEB-INF/spring/applicationContext.xml",
    "file:src/main/webapp/WEB-INF/spring/applicationContext-jpa.xml"
})
public class StudentLiteracyAssessmentEventsCsvExportControllerTest {

  private final StudentLiteracyAssessmentEventsCsvExportController controller;
  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;

  private MockMvc mockMvc;

  @Autowired
  public StudentLiteracyAssessmentEventsCsvExportControllerTest(
      StudentLiteracyAssessmentEventsCsvExportController controller,
      StudentDao studentDao,
      LiteracyAssessmentEventDao literacyAssessmentEventDao
  ) {
    this.controller = controller;
    this.studentDao = studentDao;
    this.literacyAssessmentEventDao = literacyAssessmentEventDao;
  }

  @BeforeEach
  public void setup() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  public void testExportsOnlyTheStudentsEvents() throws Exception {
    Student student = new Student();
    student.setAndroidId("e387e38724780001");
    studentDao.create(student);

    LiteracyAssessmentEvent event = createEvent("e387e38724780001");
    createEvent("e387e38724780002");

    MockHttpServletResponse response = get(student.getId());
    assertEquals(HttpStatus.OK.value(), response.getStatus());
    assertEquals(
        "id,timestamp,package_name,package_version,mastery_score,time_spent_ms,additional_data,research_experiment,experiment_group,literacy_skill\r\n"
            + event.getId() + ",1700000000000,ai.elimu.test,1002003,0.5,15000,"
            + "\"{'a': 1, 'b': 2}\"," + event.getResearchExperiment() + ",TREATMENT,LETTER_IDENTIFICATION\r\n",
        response.getContentAsString()
    );
  }

  @Test
  public void testUnknownStudent() throws Exception {
    assertEquals(HttpStatus.NOT_FOUND.value(), get(Long.MAX_VALUE).getStatus());
  }

  private MockHttpServletResponse get(Long studentId) throws Exception {
    return mockMvc
        .perform(MockMvcRequestBuilders.get("/analytics/students/" + studentId + "/literacy-assessment-events.csv"))
        .andReturn()
        .getResponse();
  }

  private LiteracyAssessmentEvent createEvent(String androidId) {
    Calendar timestamp = Calendar.getInstance();
    timestamp.setTimeInMillis(1_700_000_000_000L);

    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    event.setTimestamp(timestamp);
    event.setAndroidId(androidId);
    event.setPackageName("ai.elimu.test");
    event.setPackageVersion(1002003);
    event.setMasteryScore(0.5f);
    event.setTimeSpentMs(15000L);
    event.setAdditionalData("{'a': 1, 'b': 2}");
    event.setResearchExperiment(ResearchExperiment.values()[0]);
    event.setExperimentGroup(ExperimentGroup.TREATMENT);
    event.setLiteracySkill(LiteracySkill.LETTER_IDENTIFICATION);
    literacyAssessmentEventDao.create(event);
    return event;
  }
}
