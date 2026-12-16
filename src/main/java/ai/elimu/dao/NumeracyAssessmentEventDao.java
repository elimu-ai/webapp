package ai.elimu.dao;

import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.NumeracySkill;
import java.util.Calendar;
import java.util.List;
import org.springframework.dao.DataAccessException;

public interface NumeracyAssessmentEventDao extends GenericDao<NumeracyAssessmentEvent> {

  NumeracyAssessmentEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException;

  List<NumeracyAssessmentEvent> readAll(String androidId, NumeracySkill numeracySkill) throws DataAccessException;

  List<NumeracyAssessmentEvent> readAll(String androidId) throws DataAccessException;

  List<NumeracyAssessmentEvent> readAll(ResearchExperiment researchExperiment, ExperimentGroup experimentGroup) throws DataAccessException;
}
