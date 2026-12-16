package ai.elimu.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import java.util.Calendar;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(locations = {
    "file:src/main/webapp/WEB-INF/spring/applicationContext.xml",
    "file:src/main/webapp/WEB-INF/spring/applicationContext-jpa.xml"
})
public class LiteracyLearningEventDaoJpaTest {

  private final LiteracyLearningEventDao literacyLearningEventDao;

  @Autowired
  public LiteracyLearningEventDaoJpaTest(LiteracyLearningEventDao literacyLearningEventDao) {
    this.literacyLearningEventDao = literacyLearningEventDao;
  }

  @Test
  public void testRead() {
    Calendar timestamp = Calendar.getInstance();
    String androidId = "e387e38700000001";
    String packageName = "ai.elimu.herufi";

    LiteracyLearningEvent existingEvent = literacyLearningEventDao.read(timestamp, androidId, packageName);
    assertNull(existingEvent);

    LiteracyLearningEvent event = new LiteracyLearningEvent();
    event.setTimestamp(timestamp);
    event.setAndroidId(androidId);
    event.setPackageName(packageName);
    event.setPackageVersion(1002003);
    event.setLiteracySkill(LiteracySkill.PHONEMIC_AWARENESS);
    literacyLearningEventDao.create(event);

    existingEvent = literacyLearningEventDao.read(timestamp, androidId, packageName);
    assertNotNull(existingEvent);
    assertEquals(LiteracySkill.PHONEMIC_AWARENESS, existingEvent.getLiteracySkill());
    assertEquals(1002003, existingEvent.getPackageVersion());
  }

  @Test
  public void testReadAllByResearchExperiment() {
    LiteracyLearningEvent event = new LiteracyLearningEvent();
    event.setTimestamp(Calendar.getInstance());
    event.setAndroidId("e387e38700000003");
    event.setPackageName("ai.elimu.vitabu");
    event.setResearchExperiment(ResearchExperiment.values()[ResearchExperiment.values().length - 1]);
    event.setExperimentGroup(ExperimentGroup.TREATMENT);
    event.setLiteracySkill(LiteracySkill.PHONEMIC_AWARENESS);
    literacyLearningEventDao.create(event);

    List<LiteracyLearningEvent> events = literacyLearningEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.TREATMENT);
    assertEquals(1, events.size());

    events = literacyLearningEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.CONTROL);
    assertEquals(0, events.size());
  }
}
