package ai.elimu.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.elimu.entity.analytics.NumeracyLearningEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.NumeracySkill;
import java.util.Calendar;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(locations = {
    "file:src/main/webapp/WEB-INF/spring/applicationContext.xml",
    "file:src/main/webapp/WEB-INF/spring/applicationContext-jpa.xml"
})
public class NumeracyLearningEventDaoJpaTest {

  private final NumeracyLearningEventDao numeracyLearningEventDao;

  @Autowired
  public NumeracyLearningEventDaoJpaTest(NumeracyLearningEventDao numeracyLearningEventDao) {
    this.numeracyLearningEventDao = numeracyLearningEventDao;
  }

  @Test
  public void testRead() {
    Calendar timestamp = Calendar.getInstance();
    String androidId = "e387e38700000001";
    String packageName = "ai.elimu.calculator";

    NumeracyLearningEvent existingEvent = numeracyLearningEventDao.read(timestamp, androidId, packageName);
    assertNull(existingEvent);

    NumeracyLearningEvent event = new NumeracyLearningEvent();
    event.setTimestamp(timestamp);
    event.setAndroidId(androidId);
    event.setPackageName(packageName);
    event.setNumeracySkill(NumeracySkill.NUMBER_IDENTIFICATION);
    numeracyLearningEventDao.create(event);

    existingEvent = numeracyLearningEventDao.read(timestamp, androidId, packageName);
    assertNotNull(existingEvent);
    assertEquals(NumeracySkill.NUMBER_IDENTIFICATION, existingEvent.getNumeracySkill());
  }

  @Test
  public void testReadAllByResearchExperiment() {
    NumeracyLearningEvent event = new NumeracyLearningEvent();
    event.setTimestamp(Calendar.getInstance());
    event.setAndroidId("e387e38700000003");
    event.setPackageName("ai.elimu.calculator");
    event.setResearchExperiment(ResearchExperiment.values()[ResearchExperiment.values().length - 1]);
    event.setExperimentGroup(ExperimentGroup.TREATMENT);
    event.setNumeracySkill(NumeracySkill.NUMBER_IDENTIFICATION);
    numeracyLearningEventDao.create(event);

    List<NumeracyLearningEvent> events = numeracyLearningEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.TREATMENT);
    assertEquals(1, events.size());

    events = numeracyLearningEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.CONTROL);
    assertEquals(0, events.size());
  }

  @Test
  public void testReadAllByAndroidIdAndNumeracySkill() {
    String androidId = "e387e38700000004";

    Calendar older = Calendar.getInstance();
    older.add(Calendar.MINUTE, -10);
    Calendar newer = Calendar.getInstance();

    NumeracyLearningEvent olderEvent = new NumeracyLearningEvent();
    olderEvent.setTimestamp(older);
    olderEvent.setAndroidId(androidId);
    olderEvent.setPackageName("ai.elimu.calculator");
    olderEvent.setNumeracySkill(NumeracySkill.ORAL_COUNTING);
    numeracyLearningEventDao.create(olderEvent);

    NumeracyLearningEvent newerEvent = new NumeracyLearningEvent();
    newerEvent.setTimestamp(newer);
    newerEvent.setAndroidId(androidId);
    newerEvent.setPackageName("ai.elimu.calculator");
    newerEvent.setNumeracySkill(NumeracySkill.ORAL_COUNTING);
    numeracyLearningEventDao.create(newerEvent);

    NumeracyLearningEvent otherSkillEvent = new NumeracyLearningEvent();
    otherSkillEvent.setTimestamp(newer);
    otherSkillEvent.setAndroidId(androidId);
    otherSkillEvent.setPackageName("ai.elimu.calculator");
    otherSkillEvent.setNumeracySkill(NumeracySkill.NUMBER_IDENTIFICATION);
    numeracyLearningEventDao.create(otherSkillEvent);

    // Only events for the requested skill are returned, newest first
    List<NumeracyLearningEvent> events = numeracyLearningEventDao.readAll(androidId, NumeracySkill.ORAL_COUNTING);
    assertEquals(2, events.size());
    assertEquals(newerEvent.getId(), events.get(0).getId());
    assertEquals(olderEvent.getId(), events.get(1).getId());
  }
}
