package ai.elimu.web.analytics;

import ai.elimu.dao.StoryBookChapterDao;
import ai.elimu.dao.StoryBookDao;
import ai.elimu.dao.StoryBookParagraphDao;
import ai.elimu.entity.content.StoryBook;
import ai.elimu.entity.content.StoryBookChapter;
import ai.elimu.entity.content.StoryBookParagraph;
import ai.elimu.model.v2.enums.Language;
import ai.elimu.util.ConfigHelper;
import ai.elimu.util.WordExtractionHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Looks up the number of words in each chapter of a storybook. Used for calculating the reading speed
 * of students, based on the time they spent on each chapter.
 */
@Service
@RequiredArgsConstructor
public class StoryBookWordCountService {

  private final StoryBookDao storyBookDao;

  private final StoryBookChapterDao storyBookChapterDao;

  private final StoryBookParagraphDao storyBookParagraphDao;

  /**
   * Creates a lookup of the number of words in each chapter (ordered by chapter sort order) of a
   * storybook. The result for each storybook is remembered by the lookup, so that a storybook that is
   * read many times is only loaded from the database once. Create a new lookup for each request, so
   * that edits to the storybooks are picked up.
   */
  public Function<Long, List<Integer>> createWordsPerChapterLookup() {
    Language language = Language.valueOf(ConfigHelper.getProperty("content.language"));
    Map<Long, List<Integer>> wordsPerChapterByStoryBookId = new HashMap<>();
    return storyBookId -> wordsPerChapterByStoryBookId.computeIfAbsent(
        storyBookId, id -> readWordsPerChapter(id, language));
  }

  private List<Integer> readWordsPerChapter(Long storyBookId, Language language) {
    StoryBook storyBook = storyBookDao.read(storyBookId);
    if (storyBook == null) {
      return List.of();
    }

    List<Integer> wordsPerChapter = new ArrayList<>();
    for (StoryBookChapter storyBookChapter : storyBookChapterDao.readAll(storyBook)) {
      int wordCount = 0;
      for (StoryBookParagraph storyBookParagraph : storyBookParagraphDao.readAll(storyBookChapter)) {
        if (StringUtils.isBlank(storyBookParagraph.getOriginalText())) {
          continue;
        }
        wordCount += WordExtractionHelper.getWords(storyBookParagraph.getOriginalText(), language).size();
      }
      wordsPerChapter.add(wordCount);
    }
    return wordsPerChapter;
  }
}
