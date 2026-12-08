package ai.elimu.web.content.multimedia.video;

import ai.elimu.entity.content.multimedia.Video;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.support.ByteArrayMultipartFileEditor;

/**
 * Lets content creators add a video by dragging-and-drop it from their file system. Validation and storage are the
 * same as in {@link VideoCreateController}.
 */
@Controller
@RequestMapping("/content/multimedia/video/upload")
@RequiredArgsConstructor
@Slf4j
public class VideoUploadController {

  private final VideoCreateController videoCreateController;

  @GetMapping
  public String handleRequest(Model model) {
    log.info("handleRequest");

    model.addAttribute("dragAndDrop", true);
    return videoCreateController.handleRequest(model);
  }

  @PostMapping
  public String handleSubmit(
      HttpSession session,
      Video video,
      BindingResult result,
      @RequestParam("bytes") MultipartFile multipartFile,
      @RequestParam("thumbnail") MultipartFile multipartFileThumbnail,
      Model model) {
    log.info("handleSubmit");

    model.addAttribute("dragAndDrop", true);
    return videoCreateController.handleSubmit(session, video, multipartFile, multipartFileThumbnail, result, model);
  }

  /**
   * See {@link VideoCreateController#initBinder}
   */
  @InitBinder
  protected void initBinder(ServletRequestDataBinder binder) {
    binder.registerCustomEditor(byte[].class, new ByteArrayMultipartFileEditor());
  }
}
