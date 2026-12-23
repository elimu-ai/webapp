package ai.elimu.web.analytics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import ai.elimu.dao.StoryBookChapterDao;
import ai.elimu.dao.StoryBookDao;
import ai.elimu.dao.StoryBookParagraphDao;
import ai.elimu.entity.content.StoryBook;
import ai.elimu.entity.content.StoryBookChapter;
import ai.elimu.entity.content.StoryBookParagraph;
import ai.elimu.util.ConfigHelper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

public class StoryBookWordCountServiceTest {

  @Test
  public void testBlankParagraphsAreIgnored() {
    StoryBookDao storyBookDao = mock(StoryBookDao.class);
    StoryBookChapterDao storyBookChapterDao = mock(StoryBookChapterDao.class);
    StoryBookParagraphDao storyBookParagraphDao = mock(StoryBookParagraphDao.class);
    StoryBook storyBook = new StoryBook();
    StoryBookChapter storyBookChapter = new StoryBookChapter();
    when(storyBookDao.read(1L)).thenReturn(storyBook);
    when(storyBookChapterDao.readAll(storyBook)).thenReturn(List.of(storyBookChapter));
    List<StoryBookParagraph> storyBookParagraphs =
        List.of(createParagraph("एक दो"), createParagraph(""), createParagraph("  "), createParagraph("तीन।"));
    when(storyBookParagraphDao.readAll(storyBookChapter)).thenReturn(storyBookParagraphs);

    try (MockedStatic<ConfigHelper> configHelper = mockStatic(ConfigHelper.class)) {
      configHelper.when(() -> ConfigHelper.getProperty("content.language")).thenReturn("HIN");
      StoryBookWordCountService storyBookWordCountService =
          new StoryBookWordCountService(storyBookDao, storyBookChapterDao, storyBookParagraphDao);

      List<Integer> wordsPerChapter = storyBookWordCountService.createWordsPerChapterLookup().apply(1L);

      assertEquals(List.of(3), wordsPerChapter);
    }
  }

  private StoryBookParagraph createParagraph(String originalText) {
    StoryBookParagraph storyBookParagraph = new StoryBookParagraph();
    storyBookParagraph.setOriginalText(originalText);
    return storyBookParagraph;
  }
}
