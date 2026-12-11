package ai.elimu.web.content.multimedia.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ai.elimu.dao.VideoDao;
import ai.elimu.entity.content.multimedia.Video;
import ai.elimu.rest.v2.content.VideosRestController;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class VideoSubtitlesRequestTest {

  private final VideoDao videoDao = mock(VideoDao.class);

  private final VideosRestController videosRestController = new VideosRestController(videoDao);

  @Test
  public void testHandleGetSubtitlesRequest() {
    Video video = new Video();
    video.setSubtitles("WEBVTT\n\n00:00.000 --> 00:01.000\nएक\n");
    when(videoDao.read(1L)).thenReturn(video);

    ResponseEntity<String> response = videosRestController.handleGetSubtitlesRequest(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(video.getSubtitles(), response.getBody());
  }

  @Test
  public void testHandleGetSubtitlesRequest_noSubtitles() {
    when(videoDao.read(1L)).thenReturn(new Video());

    assertEquals(HttpStatus.NOT_FOUND, videosRestController.handleGetSubtitlesRequest(1L).getStatusCode());
  }
}
