package ai.elimu.web.content.multimedia.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ai.elimu.dao.EmojiDao;
import ai.elimu.dao.ImageDao;
import ai.elimu.dao.LetterDao;
import ai.elimu.dao.NumberDao;
import ai.elimu.dao.VideoContributionEventDao;
import ai.elimu.dao.VideoDao;
import ai.elimu.dao.WordDao;
import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.Number;
import ai.elimu.entity.content.Word;
import ai.elimu.entity.content.multimedia.Video;
import ai.elimu.util.DiscordHelper;
import ai.elimu.util.DomainHelper;
import jakarta.servlet.http.HttpSession;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

public class VideoEditControllerTest {

  private final VideoDao videoDao = mock(VideoDao.class);

  private final VideoEditController videoEditController = new VideoEditController(
      videoDao,
      mock(VideoContributionEventDao.class),
      mock(LetterDao.class),
      mock(NumberDao.class),
      mock(WordDao.class),
      mock(EmojiDao.class),
      mock(ImageDao.class));

  @Test
  public void testHandleSubmit_contentLabelsPreserved() {
    Video storedVideo = new Video();
    storedVideo.setLetters(Set.of(new Letter()));
    storedVideo.setNumbers(Set.of(new Number()));
    storedVideo.setWords(Set.of(new Word()));
    when(videoDao.read(1L)).thenReturn(storedVideo);

    // The form does not post any content labels
    Video video = new Video();
    video.setId(1L);
    video.setTitle("my lesson");

    try (MockedStatic<DiscordHelper> discordHelper = mockStatic(DiscordHelper.class);
        MockedStatic<DomainHelper> domainHelper = mockStatic(DomainHelper.class)) {
      videoEditController.handleSubmit(
          mock(HttpSession.class),
          video,
          new BeanPropertyBindingResult(video, "video"),
          new ExtendedModelMap());
    }

    assertEquals(storedVideo.getLetters(), video.getLetters());
    assertEquals(storedVideo.getNumbers(), video.getNumbers());
    assertEquals(storedVideo.getWords(), video.getWords());
    verify(videoDao).update(video);
  }
}
