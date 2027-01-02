package ai.elimu.web.servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.elimu.entity.contributor.Contributor;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

public class SignOnInterceptorTest {

  private final SignOnInterceptor signOnInterceptor = new SignOnInterceptor();

  private final MockHttpServletResponse response = new MockHttpServletResponse();

  @Test
  public void testAnonymousMoveRequestWithSessionIdInUrl() throws IOException {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/content/storybook/edit/135/chapter/move/1812/down;jsessionid=node0abc");

    assertFalse(signOnInterceptor.preHandle(request, response, null));
    assertEquals("/sign-on", response.getRedirectedUrl());
  }

  @Test
  public void testAnonymousDeleteRequest() throws IOException {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/content/storybook/delete/135");

    assertFalse(signOnInterceptor.preHandle(request, response, null));
  }

  @Test
  public void testAnonymousPostRequest() throws IOException {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/content/word/create");

    assertFalse(signOnInterceptor.preHandle(request, response, null));
  }

  @Test
  public void testAnonymousViewRequest() throws IOException {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/content/storybook/edit/135");

    assertTrue(signOnInterceptor.preHandle(request, response, null));
  }

  @Test
  public void testSignedOnMoveRequest() throws IOException {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/content/storybook/edit/135/chapter/move/1812/down");
    request.getSession().setAttribute("contributor", new Contributor());

    assertTrue(signOnInterceptor.preHandle(request, response, null));
  }
}
