package ai.elimu.web.analytics.students;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.elimu.dao.NumeracyLearningEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.NumeracyLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.NumeracySkill;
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
public class StudentNumeracyLearningEventsCsvExportControllerTest {

  private final StudentNumeracyLearningEventsCsvExportController controller;
  private final StudentDao studentDao;
  private final NumeracyLearningEventDao numeracyLearningEventDao;

  private MockMvc mockMvc;

  @Autowired
  public StudentNumeracyLearningEventsCsvExportControllerTest(
      StudentNumeracyLearningEventsCsvExportController controller,
      StudentDao studentDao,
      NumeracyLearningEventDao numeracyLearningEventDao
  ) {
    this.controller = controller;
    this.studentDao = studentDao;
    this.numeracyLearningEventDao = numeracyLearningEventDao;
  }

  @BeforeEach
  public void setup() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  public void testExportsOnlyTheStudentsEvents() throws Exception {
    Student student = new Student();
    student.setAndroidId("e387e38724780301");
    studentDao.create(student);

    NumeracyLearningEvent event = createEvent("e387e38724780301");
    createEvent("e387e38724780302");

    MockHttpServletResponse response = get(student.getId());
    assertEquals(HttpStatus.OK.value(), response.getStatus());
    assertEquals(
        "id,timestamp,package_name,package_version,additional_data,research_experiment,experiment_group,numeracy_skill\r\n"
            + event.getId() + ",1700000000000,ai.elimu.test,1002003,"
            + "\"{'a': 1, 'b': 2}\"," + event.getResearchExperiment() + ",TREATMENT,NUMBER_IDENTIFICATION\r\n",
        response.getContentAsString()
    );
  }

  @Test
  public void testUnknownStudent() throws Exception {
    assertEquals(HttpStatus.NOT_FOUND.value(), get(Long.MAX_VALUE).getStatus());
  }

  private MockHttpServletResponse get(Long studentId) throws Exception {
    return mockMvc
        .perform(MockMvcRequestBuilders.get("/analytics/students/" + studentId + "/numeracy-learning-events.csv"))
        .andReturn()
        .getResponse();
  }

  private NumeracyLearningEvent createEvent(String androidId) {
    Calendar timestamp = Calendar.getInstance();
    timestamp.setTimeInMillis(1_700_000_000_000L);

    NumeracyLearningEvent event = new NumeracyLearningEvent();
    event.setTimestamp(timestamp);
    event.setAndroidId(androidId);
    event.setPackageName("ai.elimu.test");
    event.setPackageVersion(1002003);
    event.setAdditionalData("{'a': 1, 'b': 2}");
    event.setResearchExperiment(ResearchExperiment.values()[0]);
    event.setExperimentGroup(ExperimentGroup.TREATMENT);
    event.setNumeracySkill(NumeracySkill.NUMBER_IDENTIFICATION);
    numeracyLearningEventDao.create(event);
    return event;
  }
}
