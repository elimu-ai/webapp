package ai.elimu.dao.jpa;

import ai.elimu.dao.NumeracyLearningEventDao;
import ai.elimu.entity.analytics.NumeracyLearningEvent;
import jakarta.persistence.NoResultException;
import java.util.Calendar;
import org.springframework.dao.DataAccessException;

public class NumeracyLearningEventDaoJpa extends GenericDaoJpa<NumeracyLearningEvent> implements NumeracyLearningEventDao {

  @Override
  public NumeracyLearningEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException {
    try {
      return (NumeracyLearningEvent) em.createQuery(
          "SELECT event " +
          "FROM NumeracyLearningEvent event " +
          "WHERE event.timestamp = :timestamp " +
          "AND event.androidId = :androidId " +
          "AND event.packageName = :packageName")
          .setParameter("timestamp", timestamp)
          .setParameter("androidId", androidId)
          .setParameter("packageName", packageName)
          .getSingleResult();
    } catch (NoResultException e) {
      logger.info("NumeracyLearningEvent (" + timestamp.getTime() + ", " + androidId + ", " + packageName + ") was not found");
      return null;
    }
  }
}
