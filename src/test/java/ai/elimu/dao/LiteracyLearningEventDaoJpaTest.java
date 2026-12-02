package ai.elimu.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import java.util.Calendar;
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
    event.setLiteracySkill(LiteracySkill.PHONEMIC_AWARENESS);
    literacyLearningEventDao.create(event);

    existingEvent = literacyLearningEventDao.read(timestamp, androidId, packageName);
    assertNotNull(existingEvent);
    assertEquals(LiteracySkill.PHONEMIC_AWARENESS, existingEvent.getLiteracySkill());
  }
}
