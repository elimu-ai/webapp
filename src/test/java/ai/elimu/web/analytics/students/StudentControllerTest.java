package ai.elimu.web.analytics.students;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import ai.elimu.dao.*;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.entity.content.*;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

public class StudentControllerTest {

  @Test
  public void testUnusedContentExcludedFromMastery() {
    StudentDao studentDao = mock(StudentDao.class);
    LiteracyAssessmentEventDao eventDao =
        mock(LiteracyAssessmentEventDao.class);
    LetterSoundDao letterSoundDao = mock(LetterSoundDao.class);
    SoundDao soundDao = mock(SoundDao.class);
    WordDao wordDao = mock(WordDao.class);

    Student student = new Student();
    String androidId = "7161a85a0e4751cd";
    student.setAndroidId(androidId);

    when(studentDao.read(1L)).thenReturn(student);

    when(letterSoundDao.readAll()).thenReturn(List.of(
        content(new LetterSound(), 1L, 5),
        content(new LetterSound(), 2L, 0)));

    when(soundDao.readAll()).thenReturn(List.of(
        content(new Sound(), 1L, 5),
        content(new Sound(), 2L, 0)));

    when(wordDao.readAll()).thenReturn(List.of(
        content(new Word(), 1L, 5),
        content(new Word(), 2L, 0)));

    when(eventDao.readAll(androidId, LiteracySkill.LETTER_IDENTIFICATION))
        .thenReturn(List.of(event("letter_sound_id")));

    when(eventDao.readAll(androidId, LiteracySkill.PHONEMIC_AWARENESS))
        .thenReturn(List.of(event("sound_id")));

    when(eventDao.readAll(androidId, LiteracySkill.FAMILIAR_WORD_READING))
        .thenReturn(List.of(event("word_id")));

    StudentController controller = new StudentController(
        studentDao,
        eventDao,
        mock(LiteracyLearningEventDao.class),
        mock(NumeracyAssessmentEventDao.class),
        mock(NumeracyLearningEventDao.class),
        letterSoundDao,
        soundDao,
        wordDao);

    ExtendedModelMap model = new ExtendedModelMap();
    controller.handleRequest(1L, model);

    Map<?, ?> mastery = (Map<?, ?>) model.get("masteryPercentages");

    assertEquals(100, mastery.get("LETTER_IDENTIFICATION"));
    assertEquals(100, mastery.get("PHONEMIC_AWARENESS"));
    assertEquals(100, mastery.get("FAMILIAR_WORD_READING"));
  }

  private <T extends Content> T content(T value, long id, int usageCount) {
    value.setId(id);
    value.setUsageCount(usageCount);
    return value;
  }

  private LiteracyAssessmentEvent event(String key) {
    LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
    Calendar timestamp = Calendar.getInstance();
    timestamp.add(Calendar.MINUTE, -1);
    event.setTimestamp(timestamp);
    event.setMasteryScore(1.0f);
    event.setAdditionalData("{\"" + key + "\":1}");
    return event;
  }
}