package ai.elimu.web.content.multimedia.video;

import ai.elimu.dao.ImageDao;
import ai.elimu.dao.VideoContributionEventDao;
import ai.elimu.dao.VideoDao;
import ai.elimu.entity.content.multimedia.Image;
import ai.elimu.entity.content.multimedia.Video;
import ai.elimu.entity.contributor.Contributor;
import ai.elimu.entity.contributor.VideoContributionEvent;
import ai.elimu.model.v2.enums.content.ImageFormat;
import ai.elimu.model.v2.enums.content.VideoFormat;
import ai.elimu.util.ChecksumHelper;
import ai.elimu.util.DiscordHelper;
import ai.elimu.util.DiscordHelper.Channel;
import ai.elimu.util.DomainHelper;
import ai.elimu.util.GitHubLfsHelper;
import ai.elimu.util.ImageColorHelper;
import ai.elimu.util.VideoCodecHelper;
import ai.elimu.util.VideoThumbnailHelper;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Calendar;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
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
 * <p>
 * A thumbnail is extracted from the video file and stored as an {@link Image}, which is set as the video's poster image.
 */
@Controller
@RequestMapping("/content/multimedia/video/upload")
@RequiredArgsConstructor
@Slf4j
public class VideoUploadController {

  private final VideoDao videoDao;

  private final ImageDao imageDao;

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
    } else if (!StringUtils.endsWithIgnoreCase(originalFileName, ".m4v") &&
               !StringUtils.endsWithIgnoreCase(originalFileName, ".mp4") &&
               !StringUtils.endsWithIgnoreCase(originalFileName, ".mov")) {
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

    if (originalFileName.toLowerCase().endsWith(".m4v")) {
      video.setVideoFormat(VideoFormat.M4V);
    } else if (originalFileName.toLowerCase().endsWith(".mp4")) {
      video.setVideoFormat(VideoFormat.MP4);
    } else if (originalFileName.toLowerCase().endsWith(".mov")) {
      video.setVideoFormat(VideoFormat.MOV);
    }
    video.setContentType(multipartFile.getContentType());
    video.setFileSize(bytes.length);
    video.setChecksumMd5(ChecksumHelper.calculateMD5(bytes));
    video.setChecksumGitHub(GitHubLfsHelper.uploadVideoToLfs(video, bytes));
    video.setPosterImage(createThumbnailImage(video, bytes));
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

  /**
   * Extracts a thumbnail from the video file, and stores it as an {@link Image}. The same approach is used for the
   * cover images of storybooks (see {@code StoryBookCreateFromEPubController}), which enables the Content Provider to
   * re-use existing code for downloading, storing and providing images.
   * <p>
   * A missing thumbnail should not prevent the video from being uploaded, so {@code null} is returned if the
   * thumbnail could not be created.
   *
   * @param video The video that was uploaded.
   * @param videoBytes The content of the video file.
   * @return The stored thumbnail image, or {@code null}.
   */
  private Image createThumbnailImage(Video video, byte[] videoBytes) {
    log.info("createThumbnailImage");

    byte[] thumbnailBytes = VideoThumbnailHelper.extractThumbnailAsJpeg(videoBytes);
    if (thumbnailBytes == null) {
      return null;
    }

    Image thumbnailImage = new Image();
    thumbnailImage.setTitle(video.getTitle() + "_thumbnail");
    if (imageDao.read(thumbnailImage.getTitle()) != null) {
      log.warn("An image with the title \"" + thumbnailImage.getTitle() + "\" already exists. Skipping thumbnail.");
      return null;
    }
    thumbnailImage.setContentType("image/jpeg");
    thumbnailImage.setImageFormat(ImageFormat.JPG);
    thumbnailImage.setFileSize(thumbnailBytes.length);
    thumbnailImage.setChecksumMd5(ChecksumHelper.calculateMD5(thumbnailBytes));
    try {
      int[] dominantColor = ImageColorHelper.getDominantColor(thumbnailBytes);
      thumbnailImage.setDominantColor(dominantColor[0] + "," + dominantColor[1] + "," + dominantColor[2]);
    } catch (NullPointerException ex) {
      // The dominant color could not be determined. It is required for Images, so skip the thumbnail.
      log.warn("Unable to determine the dominant color of the thumbnail. Skipping thumbnail.");
      return null;
    }

    String existingChecksumGitHub = imageDao.readChecksumGitHub(thumbnailImage.getChecksumMd5());
    if (StringUtils.isNotBlank(existingChecksumGitHub)) {
      // Re-use existing checksum previously returned from the GitHub API
      thumbnailImage.setChecksumGitHub(existingChecksumGitHub);
    } else {
      thumbnailImage.setChecksumGitHub(GitHubLfsHelper.uploadImageToLfs(thumbnailImage, thumbnailBytes));
    }
    imageDao.create(thumbnailImage);

    return thumbnailImage;
  }
}
