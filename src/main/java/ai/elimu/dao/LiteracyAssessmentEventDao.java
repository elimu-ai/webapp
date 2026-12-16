package ai.elimu.dao;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import java.util.Calendar;
import java.util.List;
import org.springframework.dao.DataAccessException;

public interface LiteracyAssessmentEventDao extends GenericDao<LiteracyAssessmentEvent> {

  LiteracyAssessmentEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException;

  List<LiteracyAssessmentEvent> readAll(String androidId, LiteracySkill literacySkill) throws DataAccessException;

  List<LiteracyAssessmentEvent> readAll(String androidId) throws DataAccessException;

  List<LiteracyAssessmentEvent> readAll(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) throws DataAccessException;
}
