package ai.elimu.dao;

import ai.elimu.entity.analytics.LiteracyLearningEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import java.util.Calendar;
import java.util.List;
import org.springframework.dao.DataAccessException;

public interface LiteracyLearningEventDao extends GenericDao<LiteracyLearningEvent> {

  LiteracyLearningEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException;

  List<LiteracyLearningEvent> readAll(String androidId) throws DataAccessException;

  List<LiteracyLearningEvent> readAll(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) throws DataAccessException;
}
