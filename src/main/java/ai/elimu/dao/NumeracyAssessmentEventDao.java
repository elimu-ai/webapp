package ai.elimu.dao;

import ai.elimu.entity.analytics.NumeracyAssessmentEvent;
import java.util.Calendar;
import org.springframework.dao.DataAccessException;

public interface NumeracyAssessmentEventDao extends GenericDao<NumeracyAssessmentEvent> {

  NumeracyAssessmentEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException;
}
