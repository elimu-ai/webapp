package ai.elimu.dao;

import ai.elimu.entity.analytics.LiteracyLearningEvent;
import java.util.Calendar;
import org.springframework.dao.DataAccessException;

public interface LiteracyLearningEventDao extends GenericDao<LiteracyLearningEvent> {

  LiteracyLearningEvent read(Calendar timestamp, String androidId, String packageName) throws DataAccessException;
}
