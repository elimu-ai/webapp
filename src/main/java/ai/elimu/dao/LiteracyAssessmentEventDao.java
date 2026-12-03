package ai.elimu.dao;

import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import java.util.Calendar;
import org.springframework.dao.DataAccessException;

public interface LiteracyAssessmentEventDao extends GenericDao<LiteracyAssessmentEvent> {

  LiteracyAssessmentEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException;
}
