package ai.elimu.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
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
public class LiteracyAssessmentEventDaoJpaTest {

  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;

  @Autowired
  public LiteracyAssessmentEventDaoJpaTest(LiteracyAssessmentEventDao literacyAssessmentEventDao) {
    this.literacyAssessmentEventDao = literacyAssessmentEventDao;
  }

  @Test
  public void testRead() {
    Calendar timestamp = Calendar.getInstance();
    String androidId = "e387e38700000001";
    String packageName = "ai.elimu.herufi";

    LiteracyAssessmentEvent existingEvent = literacyAssessmentEventDao.read(timestamp, androidId, packageName);
    assertNull(existingEvent);

    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    event.setTimestamp(timestamp);
    event.setAndroidId(androidId);
    event.setPackageName(packageName);
    event.setPackageVersion(1002003);
    event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
    event.setExperimentGroup(ExperimentGroup.values()[0]);
    event.setLiteracySkill(LiteracySkill.PHONEMIC_AWARENESS);
    literacyAssessmentEventDao.create(event);

    existingEvent = literacyAssessmentEventDao.read(timestamp, androidId, packageName);
    assertNotNull(existingEvent);
    assertEquals(LiteracySkill.PHONEMIC_AWARENESS, existingEvent.getLiteracySkill());
    assertEquals(1002003, existingEvent.getPackageVersion());
  }

  @Test
  public void testReadAllByLiteracySkill() {
    String androidId = "e387e38700000002";

    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    event.setTimestamp(Calendar.getInstance());
    event.setAndroidId(androidId);
    event.setPackageName("ai.elimu.soundcards");
    event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
    event.setExperimentGroup(ExperimentGroup.values()[0]);
    event.setLiteracySkill(LiteracySkill.PHONEMIC_AWARENESS);
    literacyAssessmentEventDao.create(event);

    List<LiteracyAssessmentEvent> events = literacyAssessmentEventDao.readAll(androidId, LiteracySkill.PHONEMIC_AWARENESS);
    assertEquals(1, events.size());

    events = literacyAssessmentEventDao.readAll(androidId, LiteracySkill.LETTER_IDENTIFICATION);
    assertEquals(0, events.size());
  }

  @Test
  public void testReadAllByResearchExperiment() {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    event.setTimestamp(Calendar.getInstance());
    event.setAndroidId("e387e38700000003");
    event.setPackageName("ai.elimu.soundcards");
    event.setResearchExperiment(ResearchExperiment.values()[ResearchExperiment.values().length - 1]);
    event.setExperimentGroup(ExperimentGroup.TREATMENT);
    event.setLiteracySkill(LiteracySkill.PHONEMIC_AWARENESS);
    literacyAssessmentEventDao.create(event);

    List<LiteracyAssessmentEvent> events = literacyAssessmentEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.TREATMENT);
    assertEquals(1, events.size());

    events = literacyAssessmentEventDao.readAll(event.getResearchExperiment(), ExperimentGroup.CONTROL);
    assertEquals(0, events.size());
  }
}
