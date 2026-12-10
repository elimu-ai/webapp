package ai.elimu.web.analytics.students;

import ai.elimu.dao.LetterSoundDao;
import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Sound;
import ai.elimu.model.v2.enums.content.LiteracySkill;

import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}/LETTER_IDENTIFICATION")
@RequiredArgsConstructor
@Slf4j
public class StudentLetterIdentificationController {

  private final StudentDao studentDao;
  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;
  private final LetterSoundDao letterSoundDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);

    List<LiteracyAssessmentEvent> literacyAssessmentEvents = literacyAssessmentEventDao.readAll(student.getAndroidId(), LiteracySkill.LETTER_IDENTIFICATION);
    model.addAttribute("literacyAssessmentEvents", literacyAssessmentEvents);

    

    return "analytics/students/LETTER_IDENTIFICATION";
  }

  /**
   * E.g. "/ʃ/ → sh"
   */
  private String getLabel(Long letterSoundId) {
    LetterSound letterSound = letterSoundDao.read(letterSoundId);
    if (letterSound == null) {
      return "LetterSound #" + letterSoundId;
    }
    String sounds = letterSound.getSounds().stream().map(Sound::getValueIpa).collect(Collectors.joining());
    String letters = letterSound.getLetters().stream().map(Letter::getText).collect(Collectors.joining());
    return "/" + sounds + "/ → " + letters;
  }

  private static Long extractLetterSoundId(String additionalData) {
    if (additionalData == null) {
      return null;
    }
    try {
      return new JSONObject(additionalData).getLong("letter_sound_id");
    } catch (JSONException e) {
      return null;
    }
  }
}
