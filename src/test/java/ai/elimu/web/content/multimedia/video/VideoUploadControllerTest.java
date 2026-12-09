package ai.elimu.web.content.multimedia.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import ai.elimu.dao.ImageDao;
import ai.elimu.dao.VideoContributionEventDao;
import ai.elimu.dao.VideoDao;
import ai.elimu.entity.content.multimedia.Image;
import ai.elimu.entity.content.multimedia.Video;
import ai.elimu.model.v2.enums.content.ImageFormat;
import ai.elimu.util.DiscordHelper;
import ai.elimu.util.DomainHelper;
import ai.elimu.util.GitHubLfsHelper;
import ai.elimu.util.VideoThumbnailHelper;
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

  private final ImageDao imageDao = mock(ImageDao.class);

  private final VideoUploadController videoUploadController =
      new VideoUploadController(videoDao, imageDao, mock(VideoContributionEventDao.class));

  @Test
  public void testHandleSubmit_title() throws IOException {
    Video video = new Video();
    BindingResult result = new BeanPropertyBindingResult(video, "video");
    MockMultipartFile file = new MockMultipartFile("bytes", "My Lesson.mp4", "video/mp4", readResource("placeholder.mp4"));

    try (MockedStatic<GitHubLfsHelper> gitHubLfsHelper = mockStatic(GitHubLfsHelper.class);
        MockedStatic<DiscordHelper> discordHelper = mockStatic(DiscordHelper.class);
        MockedStatic<DomainHelper> domainHelper = mockStatic(DomainHelper.class)) {
      videoUploadController.handleSubmit(mock(HttpSession.class), video, result, file);
    }

    assertEquals("my lesson", video.getTitle());
    verify(videoDao).create(video);
  }

  @Test
  public void testHandleSubmit_thumbnailStoredAsPosterImage() throws IOException {
    Video video = new Video();
    BindingResult result = new BeanPropertyBindingResult(video, "video");
    MockMultipartFile file = new MockMultipartFile("bytes", "My Lesson.mp4", "video/mp4", readResource("placeholder.mp4"));

    try (MockedStatic<GitHubLfsHelper> gitHubLfsHelper = mockStatic(GitHubLfsHelper.class);
        MockedStatic<DiscordHelper> discordHelper = mockStatic(DiscordHelper.class);
        MockedStatic<DomainHelper> domainHelper = mockStatic(DomainHelper.class)) {
      videoUploadController.handleSubmit(mock(HttpSession.class), video, result, file);
    }

    Image thumbnail = video.getPosterImage();
    assertNotNull(thumbnail);
    assertEquals("my lesson_thumbnail", thumbnail.getTitle());
    assertEquals(ImageFormat.JPG, thumbnail.getImageFormat());
    assertEquals("image/jpeg", thumbnail.getContentType());
    assertNotNull(thumbnail.getChecksumMd5());
    assertNotNull(thumbnail.getDominantColor());
    verify(imageDao).create(thumbnail);
  }

  @Test
  public void testHandleSubmit_thumbnailUnavailable() throws IOException {
    Video video = new Video();
    BindingResult result = new BeanPropertyBindingResult(video, "video");
    MockMultipartFile file = new MockMultipartFile("bytes", "My Lesson.mp4", "video/mp4", readResource("placeholder.mp4"));

    try (MockedStatic<GitHubLfsHelper> gitHubLfsHelper = mockStatic(GitHubLfsHelper.class);
        MockedStatic<DiscordHelper> discordHelper = mockStatic(DiscordHelper.class);
        MockedStatic<DomainHelper> domainHelper = mockStatic(DomainHelper.class);
        MockedStatic<VideoThumbnailHelper> videoThumbnailHelper = mockStatic(VideoThumbnailHelper.class)) {
      videoUploadController.handleSubmit(mock(HttpSession.class), video, result, file);
    }

    // The video is still created, even if no thumbnail could be extracted
    assertNull(video.getPosterImage());
    verify(imageDao, never()).create(any());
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
