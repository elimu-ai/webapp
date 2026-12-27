package ai.elimu.dao.jpa;

import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import jakarta.persistence.NoResultException;
import java.util.Calendar;
import java.util.List;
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

  @Override
  public List<LiteracyLearningEvent> readAll(String androidId) throws DataAccessException {
    return em.createQuery(
        "SELECT event " +
        "FROM LiteracyLearningEvent event " +
        "WHERE event.androidId = :androidId " +
        "ORDER BY event.timestamp, event.id", LiteracyLearningEvent.class)
        .setParameter("androidId", androidId)
        .getResultList();
  }

  @Override
  public List<LiteracyLearningEvent> readAll(String androidId, LiteracySkill literacySkill) throws DataAccessException {
    return em.createQuery(
        "SELECT event " +
        "FROM LiteracyLearningEvent event " +
        "WHERE event.androidId = :androidId " +
        "AND event.literacySkill = :literacySkill " +
        "ORDER BY event.timestamp DESC, event.id DESC", LiteracyLearningEvent.class)
        .setParameter("androidId", androidId)
        .setParameter("literacySkill", literacySkill)
        .getResultList();
  }

  @Override
  public List<LiteracyLearningEvent> readAll(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) throws DataAccessException {
    return em.createQuery(
        "SELECT event " +
        "FROM LiteracyLearningEvent event " +
        "WHERE event.researchExperiment = :researchExperiment " +
        "AND event.experimentGroup = :experimentGroup " +
        "ORDER BY event.timestamp", LiteracyLearningEvent.class)
        .setParameter("researchExperiment", researchExperiment)
        .setParameter("experimentGroup", experimentGroup)
        .getResultList();
  }
}
