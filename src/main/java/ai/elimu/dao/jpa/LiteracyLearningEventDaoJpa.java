package ai.elimu.dao.jpa;

import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import jakarta.persistence.NoResultException;
import java.util.Calendar;
import org.springframework.dao.DataAccessException;

public class LiteracyLearningEventDaoJpa extends GenericDaoJpa<LiteracyLearningEvent> implements LiteracyLearningEventDao {

  @Override
  public LiteracyLearningEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException {
    try {
      return (LiteracyLearningEvent) em.createQuery(
          "SELECT event " +
          "FROM LiteracyLearningEvent event " +
          "WHERE event.timestamp = :timestamp " +
          "AND event.androidId = :androidId " +
          "AND event.packageName = :packageName")
          .setParameter("timestamp", timestamp)
          .setParameter("androidId", androidId)
          .setParameter("packageName", packageName)
          .getSingleResult();
    } catch (NoResultException e) {
      logger.info("LiteracyLearningEvent (" + timestamp.getTime() + ", " + androidId + ", " + packageName + ") was not found");
      return null;
    }
  }
}
