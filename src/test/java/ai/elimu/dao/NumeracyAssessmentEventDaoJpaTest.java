package ai.elimu.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.NumeracySkill;
import java.util.Calendar;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(locations = {
    "file:src/main/webapp/WEB-INF/spring/applicationContext.xml",
    "file:src/main/webapp/WEB-INF/spring/applicationContext-jpa.xml"
})
public class NumeracyAssessmentEventDaoJpaTest {

  private final NumeracyAssessmentEventDao numeracyAssessmentEventDao;

  @Autowired
  public NumeracyAssessmentEventDaoJpaTest(NumeracyAssessmentEventDao numeracyAssessmentEventDao) {
    this.numeracyAssessmentEventDao = numeracyAssessmentEventDao;
  }

  @Test
  public void testRead() {
    Calendar timestamp = Calendar.getInstance();
    String androidId = "e387e38700000001";
    String packageName = "ai.elimu.calculator";

    NumeracyAssessmentEvent existingEvent = numeracyAssessmentEventDao.read(timestamp, androidId, packageName);
    assertNull(existingEvent);

    NumeracyAssessmentEvent event = new NumeracyAssessmentEvent();
    event.setTimestamp(timestamp);
    event.setAndroidId(androidId);
    event.setPackageName(packageName);
    event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
    event.setExperimentGroup(ExperimentGroup.values()[0]);
    event.setNumeracySkill(NumeracySkill.NUMBER_IDENTIFICATION);
    numeracyAssessmentEventDao.create(event);

    existingEvent = numeracyAssessmentEventDao.read(timestamp, androidId, packageName);
    assertNotNull(existingEvent);
    assertEquals(NumeracySkill.NUMBER_IDENTIFICATION, existingEvent.getNumeracySkill());
  }

  @Test
  public void testCreate_missingResearchExperiment() {
    NumeracyAssessmentEvent event = new NumeracyAssessmentEvent();
    event.setTimestamp(Calendar.getInstance());
    event.setAndroidId("e387e38700000002");
    event.setPackageName("ai.elimu.calculator");
    event.setExperimentGroup(ExperimentGroup.values()[0]);
    event.setNumeracySkill(NumeracySkill.NUMBER_IDENTIFICATION);

    assertThrows(DataIntegrityViolationException.class, () -> numeracyAssessmentEventDao.create(event));
  }

  @Test
  public void testReadAllByNumeracySkill() {
    String androidId = "e387e38700000004";

    NumeracyAssessmentEvent event = new NumeracyAssessmentEvent();
    event.setTimestamp(Calendar.getInstance());
    event.setAndroidId(androidId);
    event.setPackageName("ai.elimu.hesabu");
    event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
    event.setExperimentGroup(ExperimentGroup.values()[0]);
    event.setNumeracySkill(NumeracySkill.ORAL_COUNTING);
    numeracyAssessmentEventDao.create(event);

    List<NumeracyAssessmentEvent> events = numeracyAssessmentEventDao.readAll(androidId, NumeracySkill.ORAL_COUNTING);
    assertEquals(1, events.size());

    events = numeracyAssessmentEventDao.readAll(androidId, NumeracySkill.NUMBER_IDENTIFICATION);
    assertEquals(0, events.size());
  }

  @Test
  public void testReadAllByResearchExperiment() {
    NumeracyAssessmentEvent event = new NumeracyAssessmentEvent();
    event.setTimestamp(Calendar.getInstance());
    event.setAndroidId("e387e38700000003");
    event.setPackageName("ai.elimu.calculator");
    event.setResearchExperiment(ResearchExperiment.values()[ResearchExperiment.values().length - 1]);
    event.setExperimentGroup(ExperimentGroup.TREATMENT);
    event.setNumeracySkill(NumeracySkill.NUMBER_IDENTIFICATION);
    numeracyAssessmentEventDao.create(event);

    List<NumeracyAssessmentEvent> events = numeracyAssessmentEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.TREATMENT);
    assertEquals(1, events.size());

    events = numeracyAssessmentEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.CONTROL);
    assertEquals(0, events.size());
  }
}
