package ai.elimu.web.content.multimedia.video;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import ai.elimu.dao.VideoContributionEventDao;
import ai.elimu.dao.VideoDao;
import ai.elimu.entity.content.multimedia.Video;
import ai.elimu.util.DiscordHelper;
import ai.elimu.util.DomainHelper;
import ai.elimu.util.GitHubLfsHelper;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

public class VideoUploadControllerTest {

  private final VideoDao videoDao = mock(VideoDao.class);

  private final VideoUploadController videoUploadController =
      new VideoUploadController(videoDao, mock(VideoContributionEventDao.class));

  @Test
  public void testHandleSubmit_titleAndThumbnail() throws IOException {
    Video video = new Video();
    BindingResult result = new BeanPropertyBindingResult(video, "video");
    MockMultipartFile file = new MockMultipartFile("bytes", "My Lesson.mp4", "video/mp4", readResource("placeholder.mp4"));

    try (MockedStatic<GitHubLfsHelper> gitHubLfsHelper = mockStatic(GitHubLfsHelper.class);
        MockedStatic<DiscordHelper> discordHelper = mockStatic(DiscordHelper.class);
        MockedStatic<DomainHelper> domainHelper = mockStatic(DomainHelper.class)) {
      videoUploadController.handleSubmit(mock(HttpSession.class), video, result, file);
    }

    assertEquals("my lesson", video.getTitle());
    assertArrayEquals(readResource("placeholder.png"), video.getThumbnail());
    verify(videoDao).create(video);
  }

  @Test
  public void testHandleSubmit_notH264() throws IOException {
    Video video = new Video();
    BindingResult result = new BeanPropertyBindingResult(video, "video");

    String view = videoUploadController.handleSubmit(
        mock(HttpSession.class),
        video,
        result,
        new MockMultipartFile("bytes", "video.mp4", "video/mp4", new byte[] {1}));

    assertEquals("content/multimedia/video/upload", view);
    assertEquals("video.codec.unsupported", result.getGlobalError().getCode());
    verify(videoDao, never()).create(any());
  }

  private byte[] readResource(String filename) throws IOException {
    try (InputStream inputStream = getClass().getResourceAsStream("/ai/elimu/web/servlet/" + filename)) {
      return inputStream.readAllBytes();
    }
  }
}
