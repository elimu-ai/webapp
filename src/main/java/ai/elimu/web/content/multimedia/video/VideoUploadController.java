package ai.elimu.web.content.multimedia.video;

import ai.elimu.dao.VideoContributionEventDao;
import ai.elimu.dao.VideoDao;
import ai.elimu.entity.content.multimedia.Video;
import ai.elimu.entity.contributor.Contributor;
import ai.elimu.entity.contributor.VideoContributionEvent;
import ai.elimu.model.v2.enums.content.VideoFormat;
import ai.elimu.util.ChecksumHelper;
import ai.elimu.util.DiscordHelper;
import ai.elimu.util.DiscordHelper.Channel;
import ai.elimu.util.DomainHelper;
import ai.elimu.util.GitHubLfsHelper;
import ai.elimu.util.VideoCodecHelper;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * Lets content creators add a video by only providing the video file. The title is taken from the filename.
 */
@Controller
@RequestMapping("/content/multimedia/video/upload")
@RequiredArgsConstructor
@Slf4j
public class VideoUploadController {

  private final VideoDao videoDao;

  private final VideoContributionEventDao videoContributionEventDao;

  @GetMapping
  public String handleRequest(Model model) {
    log.info("handleRequest");

    model.addAttribute("video", new Video());

    return "content/multimedia/video/upload";
  }

  @PostMapping
  public String handleSubmit(
      HttpSession session,
      Video video,
      BindingResult result,
      @RequestParam("bytes") MultipartFile multipartFile) throws IOException {
    log.info("handleSubmit");

    byte[] bytes = multipartFile.getBytes();
    String originalFileName = multipartFile.getOriginalFilename();
    log.info("originalFileName: " + originalFileName);

    if (multipartFile.isEmpty()) {
      result.reject("NotNull.bytes");
    } else if (!StringUtils.endsWithIgnoreCase(originalFileName, ".m4v") && !StringUtils.endsWithIgnoreCase(originalFileName, ".mp4")) {
      result.reject("typeMismatch.video.bytes");
    } else if (!VideoCodecHelper.isH264(bytes)) {
      result.reject("video.codec.unsupported");
    } else {
      video.setTitle(StringUtils.substringBeforeLast(originalFileName, ".").toLowerCase());
      if (videoDao.read(video.getTitle()) != null) {
        result.rejectValue("title", "NonUnique");
      }
    }

    if (result.hasErrors()) {
      return "content/multimedia/video/upload";
    }

    video.setVideoFormat(StringUtils.endsWithIgnoreCase(originalFileName, ".m4v") ? VideoFormat.M4V : VideoFormat.MP4);
    video.setContentType(multipartFile.getContentType());
    video.setFileSize(bytes.length);
    video.setChecksumMd5(ChecksumHelper.calculateMD5(bytes));
    // TODO: replace the placeholder with a thumbnail of the uploaded video
    try (InputStream inputStream = new ClassPathResource("ai/elimu/web/servlet/placeholder.png").getInputStream()) {
      video.setThumbnail(inputStream.readAllBytes());
    }
    video.setChecksumGitHub(GitHubLfsHelper.uploadVideoToLfs(video, bytes));
    videoDao.create(video);

    VideoContributionEvent videoContributionEvent = new VideoContributionEvent();
    videoContributionEvent.setContributor((Contributor) session.getAttribute("contributor"));
    videoContributionEvent.setTimestamp(Calendar.getInstance());
    videoContributionEvent.setVideo(video);
    videoContributionEvent.setRevisionNumber(video.getRevisionNumber());
    videoContributionEventDao.create(videoContributionEvent);

    DiscordHelper.postToChannel(Channel.CONTENT, "Video created: " + DomainHelper.getBaseUrl() + "/content/multimedia/video/edit/" + video.getId());

    return "redirect:/content/multimedia/video/list#" + video.getId();
  }
}
