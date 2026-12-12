package ai.elimu.web.analytics.students;

import ai.elimu.dao.LetterSoundLearningEventDao;
import ai.elimu.dao.NumberLearningEventDao;
import ai.elimu.dao.StoryBookChapterDao;
import ai.elimu.dao.StoryBookDao;
import ai.elimu.dao.StoryBookLearningEventDao;
import ai.elimu.dao.StoryBookParagraphDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.dao.VideoLearningEventDao;
import ai.elimu.dao.WordLearningEventDao;
import ai.elimu.entity.analytics.LetterSoundLearningEvent;
import ai.elimu.entity.analytics.NumberLearningEvent;
import ai.elimu.entity.analytics.StoryBookLearningEvent;
import ai.elimu.entity.analytics.VideoLearningEvent;
import ai.elimu.entity.analytics.WordLearningEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.model.v2.enums.content.NumeracySkill;
import ai.elimu.util.AnalyticsHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/students/{studentId}")
@RequiredArgsConstructor
@Slf4j
public class StudentController {

  private final StudentDao studentDao;

  private final LetterSoundLearningEventDao letterSoundLearningEventDao;

  private final WordLearningEventDao wordLearningEventDao;

  private final NumberLearningEventDao numberLearningEventDao;

  private final StoryBookLearningEventDao storyBookLearningEventDao;
  private final StoryBookDao storyBookDao;
  private final StoryBookChapterDao storyBookChapterDao;
  private final StoryBookParagraphDao storyBookParagraphDao;

  private final VideoLearningEventDao videoLearningEventDao;

  @GetMapping
  public String handleRequest(@PathVariable Long studentId, Model model) {
    log.info("handleRequest");

    Student student = studentDao.read(studentId);
    log.info("student.getAndroidId(): " + student.getAndroidId());


    model.addAttribute("literacySkills", LiteracySkill.values());
    model.addAttribute("numeracySkills", NumeracySkill.values());


    // Generate a list of weeks from 6 months ago until now
    List<String> weekList = new ArrayList<>();
    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-ww");
    Calendar calendar6MonthsAgo = Calendar.getInstance();
    calendar6MonthsAgo.add(Calendar.MONTH, -6);
    Calendar calendarNow = Calendar.getInstance();
    Calendar week = (Calendar) calendar6MonthsAgo.clone();
    while (!week.after(calendarNow)) {
      String weekAsString = simpleDateFormat.format(week.getTime());
      weekList.add(weekAsString);
      week.add(Calendar.WEEK_OF_YEAR, 1);
    }
    log.info("weekList: " + weekList);
    model.addAttribute("weekList", weekList);

    // Prepare chart data - LetterSoundLearningEvents
    List<LetterSoundLearningEvent> letterSoundLearningEvents = letterSoundLearningEventDao.readAll(student.getAndroidId());
    model.addAttribute("letterSoundLearningEvents", letterSoundLearningEvents);
    List<Integer> letterSoundLearningEventCountList = new ArrayList<>();
    if (!letterSoundLearningEvents.isEmpty()) {
      Map<String, Integer> eventCountByWeekMap = new HashMap<>();
      for (LetterSoundLearningEvent event : letterSoundLearningEvents) {
        String eventWeek = simpleDateFormat.format(event.getTimestamp().getTime());
        eventCountByWeekMap.put(eventWeek, eventCountByWeekMap.getOrDefault(eventWeek, 0) + 1);
      }
      week = (Calendar) calendar6MonthsAgo.clone();
      while (!week.after(calendarNow)) {
        String weekAsString = simpleDateFormat.format(week.getTime());
        letterSoundLearningEventCountList.add(eventCountByWeekMap.getOrDefault(weekAsString, 0));
        week.add(Calendar.WEEK_OF_YEAR, 1);
      }
    }
    model.addAttribute("letterSoundLearningEventCountList", letterSoundLearningEventCountList);

    
    // Prepare chart data - WordLearningEvents
    List<WordLearningEvent> wordLearningEvents = wordLearningEventDao.readAll(student.getAndroidId());
    model.addAttribute("wordLearningEvents", wordLearningEvents);
    List<Integer> wordEventCountList = new ArrayList<>();
    if (!wordLearningEvents.isEmpty()) {
      Map<String, Integer> eventCountByWeekMap = new HashMap<>();
      for (WordLearningEvent event : wordLearningEvents) {
        String eventWeek = simpleDateFormat.format(event.getTimestamp().getTime());
        eventCountByWeekMap.put(eventWeek, eventCountByWeekMap.getOrDefault(eventWeek, 0) + 1);
      }
      week = (Calendar) calendar6MonthsAgo.clone();
      while (!week.after(calendarNow)) {
        String weekAsString = simpleDateFormat.format(week.getTime());
        wordEventCountList.add(eventCountByWeekMap.getOrDefault(weekAsString, 0));
        week.add(Calendar.WEEK_OF_YEAR, 1);
      }
    }
    model.addAttribute("wordEventCountList", wordEventCountList);


    // Prepare chart data - NumberLearningEvents
    List<NumberLearningEvent> numberLearningEvents = numberLearningEventDao.readAll(student.getAndroidId());
    model.addAttribute("numberLearningEvents", numberLearningEvents);
    List<Integer> numberEventCountList = new ArrayList<>();
    if (!numberLearningEvents.isEmpty()) {
      Map<String, Integer> eventCountByWeekMap = new HashMap<>();
      for (NumberLearningEvent event : numberLearningEvents) {
        String eventWeek = simpleDateFormat.format(event.getTimestamp().getTime());
        eventCountByWeekMap.put(eventWeek, eventCountByWeekMap.getOrDefault(eventWeek, 0) + 1);
      }
      week = (Calendar) calendar6MonthsAgo.clone();
      while (!week.after(calendarNow)) {
        String weekAsString = simpleDateFormat.format(week.getTime());
        numberEventCountList.add(eventCountByWeekMap.getOrDefault(weekAsString, 0));
        week.add(Calendar.WEEK_OF_YEAR, 1);
      }
    }
    model.addAttribute("numberEventCountList", numberEventCountList);


    // Prepare chart data - StoryBookLearningEvents
    List<StoryBookLearningEvent> storyBookLearningEvents = storyBookLearningEventDao.readAll(student.getAndroidId());
    model.addAttribute("storyBookLearningEvents", storyBookLearningEvents);
    List<Integer> storyBookEventCountList = new ArrayList<>();
    if (!storyBookLearningEvents.isEmpty()) {
      Map<String, Integer> eventCountByWeekMap = new HashMap<>();
      for (StoryBookLearningEvent event : storyBookLearningEvents) {
        String eventWeek = simpleDateFormat.format(event.getTimestamp().getTime());
        eventCountByWeekMap.put(eventWeek, eventCountByWeekMap.getOrDefault(eventWeek, 0) + 1);
      }
      week = (Calendar) calendar6MonthsAgo.clone();
      while (!week.after(calendarNow)) {
        String weekAsString = simpleDateFormat.format(week.getTime());
        storyBookEventCountList.add(eventCountByWeekMap.getOrDefault(weekAsString, 0));
        week.add(Calendar.WEEK_OF_YEAR, 1);
      }
    }
    model.addAttribute("storyBookEventCountList", storyBookEventCountList);

    // Prepare chart data - Reading speed (correct words per minute)
    List<Double> readingSpeedAvgList_vitabu = new ArrayList<>();
    // if (!storyBookLearningEvents.isEmpty()) {
    //   Map<String, Integer> correctCountByWeekMap = new HashMap<>();
    //   Map<String, Long> timeSpentMsSumByWeekMap = new HashMap<>();
    //   for (StoryBookLearningEvent event : storyBookLearningEvents) {
    //     String eventWeek = simpleDateFormat.format(event.getTimestamp().getTime());
    //     log.info("eventWeek: " + eventWeek);

    //     // Extract total number of words from storybook
    //     int storyBookWordCount = 0;
    //     StoryBook storyBook = event.getStoryBook();
    //     if ((storyBook == null) && (event.getStoryBookId() != null)) {
    //       storyBook = storyBookDao.read(event.getStoryBookId());
    //     }
    //     if (storyBook != null) {
    //       List<StoryBookChapter> chapters = storyBookChapterDao.readAll(storyBook);
    //       for (StoryBookChapter chapter : chapters) {
    //         List<StoryBookParagraph> paragraphs = storyBookParagraphDao.readAll(chapter);
    //         for (StoryBookParagraph paragraph : paragraphs) {
    //           storyBookWordCount += paragraph.getOriginalText().split(" ").length;
    //         }
    //       }
    //     }
    //     log.info("storyBookWordCount: " + storyBookWordCount);

    //     // Extract total time spent in storybook
    //     int storyBookSecondsSpent = 0;
    //     JSONObject additionalData = new JSONObject(event.getAdditionalData());
    //     log.info("additionalData: " + additionalData);
    //     if (additionalData.has("seconds_spent_per_chapter")) {
    //       String secondsSpentPerChapterAsString = additionalData.getString("seconds_spent_per_chapter");
    //       log.info("secondsSpentPerChapterAsString: " + secondsSpentPerChapterAsString);
    //       JSONArray secondsSpentPerChapter = new JSONArray(secondsSpentPerChapterAsString);
    //       log.info("secondsSpentPerChapter: " + secondsSpentPerChapter);
    //       for (int i = 0; i < secondsSpentPerChapter.length(); i++) {
    //         int secondsSpentInChapter = secondsSpentPerChapter.getInt(i);
    //         log.info("secondsSpentInChapter: " + secondsSpentInChapter);
    //         storyBookSecondsSpent += secondsSpentInChapter;
    //       }
    //     }
    //     log.info("storyBookSecondsSpent: " + storyBookSecondsSpent);

    //     correctCountByWeekMap.put(eventWeek, correctCountByWeekMap.getOrDefault(eventWeek, 0) + storyBookWordCount);
    //     timeSpentMsSumByWeekMap.put(eventWeek, timeSpentMsSumByWeekMap.getOrDefault(eventWeek, 0L) + storyBookSecondsSpent * 1_000);
    //   }
    //   week = (Calendar) calendar6MonthsAgo.clone();
    //   while (!week.after(calendarNow)) {
    //     String weekAsString = simpleDateFormat.format(week.getTime());
    //     log.info("weekAsString: " + weekAsString);
    //     Integer correctCount = correctCountByWeekMap.getOrDefault(weekAsString, 0);
    //     log.info("correctCount: " + correctCount);
    //     Long timeSpentMsSum = timeSpentMsSumByWeekMap.getOrDefault(weekAsString, 0L);
    //     log.info("timeSpentMsSum: " + timeSpentMsSum);
    //     Double correctPerMinute = (double) 60 * 1_000 * correctCount / timeSpentMsSum;
    //     log.info("correctPerMinute: " + correctPerMinute);
    //     readingSpeedAvgList_vitabu.add(correctPerMinute);
    //     week.add(Calendar.WEEK_OF_YEAR, 1);
    //   }
    // }
    model.addAttribute("readingSpeedAvgList_vitabu", readingSpeedAvgList_vitabu);


    // Prepare chart data - VideoLearningEvents
    List<VideoLearningEvent> videoLearningEvents = videoLearningEventDao.readAll(student.getAndroidId());
    model.addAttribute("videoLearningEvents", videoLearningEvents);
    List<Integer> videoEventCountList = new ArrayList<>();
    if (!videoLearningEvents.isEmpty()) {
      Map<String, Integer> eventCountByWeekMap = new HashMap<>();
      for (VideoLearningEvent event : videoLearningEvents) {
        String eventWeek = simpleDateFormat.format(event.getTimestamp().getTime());
        eventCountByWeekMap.put(eventWeek, eventCountByWeekMap.getOrDefault(eventWeek, 0) + 1);
      }
      week = (Calendar) calendar6MonthsAgo.clone();
      while (!week.after(calendarNow)) {
        String weekAsString = simpleDateFormat.format(week.getTime());
        videoEventCountList.add(eventCountByWeekMap.getOrDefault(weekAsString, 0));
        week.add(Calendar.WEEK_OF_YEAR, 1);
      }
    }
    model.addAttribute("videoEventCountList", videoEventCountList);


    student.setAndroidId(AnalyticsHelper.redactAndroidId(student.getAndroidId()));
    model.addAttribute("student", student);

    return "analytics/students/id";
  }
}
