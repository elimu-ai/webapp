package ai.elimu.web.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.UrlPathHelper;

/**
 * Redirects anonymous visitors (e.g. bots) to the sign-on page when they attempt to change data, before the request
 * reaches a controller that expects a signed-on {@code Contributor}.
 */
@Slf4j
public class SignOnInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
    HttpSession session = request.getSession(false);
    if ((session != null) && (session.getAttribute("contributor") != null)) {
      return true;
    }

    if (!isChangeRequest(request)) {
      return true;
    }

    log.info("Anonymous change request. Redirecting to sign-on: " + request.getRequestURI());
    response.sendRedirect(request.getContextPath() + "/sign-on");
    return false;
  }

  private boolean isChangeRequest(HttpServletRequest request) {
    String method = request.getMethod();
    if (!"GET".equals(method) && !"HEAD".equals(method)) {
      return true;
    }

    // Some links change data via GET, e.g. "/content/storybook/delete/{id}"
    String path = UrlPathHelper.defaultInstance.getPathWithinApplication(request);
    return path.contains("/delete/") || path.contains("/move/");
  }
}
