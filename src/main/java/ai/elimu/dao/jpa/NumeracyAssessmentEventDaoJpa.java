package ai.elimu.dao.jpa;

import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import jakarta.persistence.NoResultException;
import java.util.Calendar;
import org.springframework.dao.DataAccessException;

public class NumeracyAssessmentEventDaoJpa extends GenericDaoJpa<NumeracyAssessmentEvent> implements NumeracyAssessmentEventDao {

  @Override
  public NumeracyAssessmentEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException {
    try {
      return (NumeracyAssessmentEvent) em.createQuery(
          "SELECT event " +
          "FROM NumeracyAssessmentEvent event " +
          "WHERE event.timestamp = :timestamp " +
          "AND event.androidId = :androidId " +
          "AND event.packageName = :packageName")
          .setParameter("timestamp", timestamp)
          .setParameter("androidId", androidId)
          .setParameter("packageName", packageName)
          .getSingleResult();
    } catch (NoResultException e) {
      logger.info("NumeracyAssessmentEvent (" + timestamp.getTime() + ", " + androidId + ", " + packageName + ") was not found");
      return null;
    }
  }
}
