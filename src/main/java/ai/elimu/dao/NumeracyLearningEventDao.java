package ai.elimu.dao;

import ai.elimu.entity.analytics.NumeracyLearningEvent;
import java.util.Calendar;
import org.springframework.dao.DataAccessException;

public interface NumeracyLearningEventDao extends GenericDao<NumeracyLearningEvent> {

  NumeracyLearningEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException;
}
