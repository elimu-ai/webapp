package ai.elimu.web.content.multimedia.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import ai.elimu.dao.VideoContributionEventDao;
import ai.elimu.dao.VideoDao;
import ai.elimu.entity.content.multimedia.Video;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

public class VideoUploadControllerTest {

  private final VideoDao videoDao = mock(VideoDao.class);

  private final VideoUploadController videoUploadController =
      new VideoUploadController(new VideoCreateController(videoDao, mock(VideoContributionEventDao.class)));

  @Test
  public void testHandleRequest() {
    Model model = new ExtendedModelMap();

    String view = videoUploadController.handleRequest(model);

    assertEquals("content/multimedia/video/create", view);
    assertEquals(true, model.getAttribute("dragAndDrop"));
  }

  @Test
  public void testHandleSubmit_notH264() {
    Video video = new Video();
    video.setTitle("title");
    BindingResult result = new BeanPropertyBindingResult(video, "video");

    String view = videoUploadController.handleSubmit(
        mock(HttpSession.class),
        video,
        result,
        new MockMultipartFile("bytes", "video.mp4", "video/mp4", new byte[] {1}),
        new MockMultipartFile("thumbnail", "thumbnail.png", "image/png", new byte[] {1}),
        new ExtendedModelMap());

    assertEquals("content/multimedia/video/create", view);
    assertEquals("video.codec.unsupported", result.getGlobalError().getCode());
    verify(videoDao, never()).create(any());
  }
}
