package ai.elimu.dao.jpa;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import jakarta.persistence.NoResultException;
import java.util.Calendar;
import java.util.List;
import org.springframework.dao.DataAccessException;

public class LiteracyAssessmentEventDaoJpa extends GenericDaoJpa<LiteracyAssessmentEvent> implements LiteracyAssessmentEventDao {

  @Override
  public LiteracyAssessmentEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException {
    try {
      return (LiteracyAssessmentEvent) em.createQuery(
          "SELECT event " +
          "FROM LiteracyAssessmentEvent event " +
          "WHERE event.timestamp = :timestamp " +
          "AND event.androidId = :androidId " +
          "AND event.packageName = :packageName")
          .setParameter("timestamp", timestamp)
          .setParameter("androidId", androidId)
          .setParameter("packageName", packageName)
          .getSingleResult();
    } catch (NoResultException e) {
      logger.info("LiteracyAssessmentEvent (" + timestamp.getTime() + ", " + androidId + ", " + packageName + ") was not found");
      return null;
    }
  }

  @Override
  public List<LiteracyAssessmentEvent> readAll(String androidId, LiteracySkill literacySkill) throws DataAccessException {
    return em.createQuery(
        "SELECT event " +
        "FROM LiteracyAssessmentEvent event " +
        "WHERE event.androidId = :androidId " +
        "AND event.literacySkill = :literacySkill " +
        "ORDER BY event.timestamp", LiteracyAssessmentEvent.class)
        .setParameter("androidId", androidId)
        .setParameter("literacySkill", literacySkill)
        .getResultList();
  }
}
