package ai.elimu.dao.jpa;

import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.NumeracySkill;
import jakarta.persistence.NoResultException;
import java.util.Calendar;
import java.util.List;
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

  @Override
  public List<NumeracyAssessmentEvent> readAll(String androidId, NumeracySkill numeracySkill) throws DataAccessException {
    return em.createQuery(
        "SELECT event " +
        "FROM NumeracyAssessmentEvent event " +
        "WHERE event.androidId = :androidId " +
        "AND event.numeracySkill = :numeracySkill " +
        "ORDER BY event.timestamp DESC", NumeracyAssessmentEvent.class)
        .setParameter("androidId", androidId)
        .setParameter("numeracySkill", numeracySkill)
        .getResultList();
  }

  @Override
  public List<NumeracyAssessmentEvent> readAll(String androidId) throws DataAccessException {
    return em.createQuery(
        "SELECT event " +
        "FROM NumeracyAssessmentEvent event " +
        "WHERE event.androidId = :androidId " +
        "ORDER BY event.timestamp, event.id", NumeracyAssessmentEvent.class)
        .setParameter("androidId", androidId)
        .getResultList();
  }

  @Override
  public List<NumeracyAssessmentEvent> readAll(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) throws DataAccessException {
    return em.createQuery(
        "SELECT event " +
        "FROM NumeracyAssessmentEvent event " +
        "WHERE event.researchExperiment = :researchExperiment " +
        "AND event.experimentGroup = :experimentGroup " +
        "ORDER BY event.timestamp", NumeracyAssessmentEvent.class)
        .setParameter("researchExperiment", researchExperiment)
        .setParameter("experimentGroup", experimentGroup)
        .getResultList();
  }
}
