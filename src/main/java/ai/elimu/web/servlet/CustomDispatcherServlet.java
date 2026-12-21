package ai.elimu.web.servlet;

import ai.elimu.dao.ApplicationDao;
import ai.elimu.dao.ContributorDao;
import ai.elimu.dao.EmojiDao;
import ai.elimu.dao.ImageDao;
import ai.elimu.dao.LetterDao;
import ai.elimu.dao.LetterSoundDao;
import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.NumberDao;
import ai.elimu.dao.SoundDao;
import ai.elimu.dao.StoryBookChapterDao;
import ai.elimu.dao.StoryBookDao;
import ai.elimu.dao.StoryBookParagraphDao;
import ai.elimu.dao.StudentDao;
import ai.elimu.dao.VideoDao;
import ai.elimu.dao.WordDao;
import ai.elimu.entity.analytics.LiteracyAssessmentEvent;
import ai.elimu.entity.analytics.students.Student;
import ai.elimu.entity.application.Application;
import ai.elimu.entity.content.Emoji;
import ai.elimu.entity.content.Letter;
import ai.elimu.entity.content.LetterSound;
import ai.elimu.entity.content.Number;
import ai.elimu.entity.content.Sound;
import ai.elimu.entity.content.StoryBook;
import ai.elimu.entity.content.StoryBookChapter;
import ai.elimu.entity.content.StoryBookParagraph;
import ai.elimu.entity.content.Word;
import ai.elimu.entity.content.multimedia.Image;
import ai.elimu.entity.content.multimedia.Video;
import ai.elimu.entity.contributor.Contributor;
import ai.elimu.entity.enums.Role;
import ai.elimu.model.v2.enums.Environment;
import ai.elimu.model.v2.enums.Language;
import ai.elimu.model.v2.enums.admin.ApplicationStatus;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.model.v2.enums.content.ImageFormat;
import ai.elimu.model.v2.enums.content.LiteracySkill;
import ai.elimu.model.v2.enums.content.VideoFormat;
import ai.elimu.util.ChecksumHelper;
import ai.elimu.util.ConfigHelper;
import ai.elimu.util.ImageColorHelper;
import ai.elimu.web.ConnectionProviderWeb;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import ai.elimu.util.db.DbMigrationHelper;
import ai.elimu.web.context.EnvironmentContextLoaderListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Calendar;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import ai.elimu.web.servlet.LetterSoundLearningSimulator.LearnerType;

import jakarta.persistence.Entity;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;
import org.json.JSONObject;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.io.ClassRelativeResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.type.filter.AnnotationTypeFilter;

@Slf4j
public class CustomDispatcherServlet extends DispatcherServlet {
    
    @Override
    protected WebApplicationContext initWebApplicationContext() {
        log.info("initWebApplicationContext");
        
        WebApplicationContext webApplicationContext = super.initWebApplicationContext();

        // Database migration
        log.info("Performing database migration...");
        new DbMigrationHelper().performDatabaseMigration(webApplicationContext);
        
        if (EnvironmentContextLoaderListener.env == Environment.DEV) {
            createJpaSchemaExport();
            if (Language.HIN.name().equals(ConfigHelper.getProperty("content.language"))) {
                populateHindiDatabase(webApplicationContext);
            } else {
                populateDatabase(webApplicationContext);
            }
        }

        return webApplicationContext;
    }
    
    /**
     * Export the JPA database schema to a file.
     */
    private void createJpaSchemaExport() {
        log.info("createJpaSchemaExport");

        ConnectionProviderWeb connectionProviderWeb = new ConnectionProviderWeb(
                ConfigHelper.getProperty("jdbc.url"),
                ConfigHelper.getProperty("jdbc.username"),
                ConfigHelper.getProperty("jdbc.password")
        );

        ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
//                .configure("META-INF/jpa-persistence.xml")
                .applySetting("hibernate.dialect", org.hibernate.dialect.MariaDBDialect.class.getName())
                .applySetting("hibernate.hbm2ddl.auto", "update")
                .applySetting(AvailableSettings.CONNECTION_PROVIDER, connectionProviderWeb)
                .build();

        MetadataSources metadataSources = (MetadataSources) new MetadataSources(serviceRegistry);

        // Scan for classes annotated as JPA @Entity
        ClassPathScanningCandidateComponentProvider entityScanner = new ClassPathScanningCandidateComponentProvider(true);
        entityScanner.addIncludeFilter(new AnnotationTypeFilter(Entity.class));
        for (BeanDefinition beanDefinition : entityScanner.findCandidateComponents(ai.elimu.entity.BaseEntity.class.getPackageName())) {
            log.debug("beanDefinition.getBeanClassName(): " + beanDefinition.getBeanClassName());
            try {
                Class<?> annotatedClass = Class.forName(beanDefinition.getBeanClassName());
                log.debug("annotatedClass.getName(): " + annotatedClass.getName());
                metadataSources.addAnnotatedClass(annotatedClass);
            } catch (ClassNotFoundException ex) {
                log.error(ex.getMessage());
            }
        }

        Metadata metadata = metadataSources.buildMetadata();
        
        File outputFile = new File("src/main/resources/META-INF/jpa-schema-export.sql");
        if (outputFile.exists()) {
            // Delete existing file content since the SchemaExport appends to existing content.
            log.info("Deleting " + outputFile.getPath());
            outputFile.delete();
        }

        SchemaExport schemaExport = new SchemaExport();
        schemaExport.setOutputFile(outputFile.getPath());
        schemaExport.setDelimiter(";");
        schemaExport.setFormat(true);
        schemaExport.create(EnumSet.of(TargetType.SCRIPT), metadata);
    }

    /**
     * Populate the database with Hindi content, for running the webapp on localhost with
     * {@code content.language=HIN}.
     */
    private void populateHindiDatabase(WebApplicationContext webApplicationContext) {
        log.info("populateHindiDatabase");

        Contributor contributor = new Contributor();
        contributor.setEmail("dev@elimu.ai");
        contributor.setRoles(new HashSet<>(Arrays.asList(Role.CONTRIBUTOR)));
        webApplicationContext.getBean(ContributorDao.class).create(contributor);

        HindiContentPopulator hindiContentPopulator = new HindiContentPopulator();
        List<LetterSound> letterSounds = hindiContentPopulator.populate(webApplicationContext);

        List<LetterSoundLearningSimulator.Candidate> candidates = letterSounds.stream()
                .map(letterSound -> new LetterSoundLearningSimulator.Candidate(
                        letterSound.getId(),
                        letterSound.getLetters().stream().map(Letter::getText).collect(Collectors.joining()),
                        letterSound.getSounds().stream().map(Sound::getValueIpa).collect(Collectors.joining()),
                        letterSound.getUsageCount()
                ))
                .toList();

        List<Word> words = hindiContentPopulator.populateWords(webApplicationContext);
        List<FamiliarWordReadingSimulator.Candidate> wordCandidates = words.stream()
                .map(word -> new FamiliarWordReadingSimulator.Candidate(
                        word.getId(),
                        word.getText(),
                        word.getLetterSounds().stream().map(LetterSound::getId).toList(),
                        word.getUsageCount()
                ))
                .toList();

        List<SyllableNamingSimulator.Candidate> syllableCandidates = SyllableExtractor.extract(words);

        StudentDao studentDao = webApplicationContext.getBean(StudentDao.class);
        LiteracyAssessmentEventDao literacyAssessmentEventDao = webApplicationContext.getBean(LiteracyAssessmentEventDao.class);
        Calendar now = Calendar.getInstance();
        for (LearnerType learnerType : LearnerType.values()) {
            int studentNumber = learnerType.ordinal() + 1;
            Student student = new Student();
            student.setAndroidId("e387e3870000000" + studentNumber);
            studentDao.create(student);

            List<LetterSoundLearningSimulator.Answer> answers =
                    new LetterSoundLearningSimulator(candidates, learnerType, studentNumber).simulate(now);
            log.info("Student #" + student.getId() + " (" + learnerType + "): storing " + answers.size() + " assessment events");
            for (LetterSoundLearningSimulator.Answer answer : answers) {
                LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
                event.setTimestamp(answer.timestamp());
                event.setAndroidId(student.getAndroidId());
                event.setPackageName("ai.elimu.herufi");
                event.setPackageVersion(1_002_003);
                event.setMasteryScore(answer.masteryScore());
                event.setTimeSpentMs(answer.timeSpentMs());
                event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
                event.setExperimentGroup(ExperimentGroup.values()[learnerType.ordinal() % 2]);
                event.setLiteracySkill(LiteracySkill.LETTER_IDENTIFICATION);
                JSONObject additionalData = new JSONObject();
                additionalData.put("letter_sound_id", String.valueOf(answer.correct().id()));
                additionalData.put("selected_letters", answer.selected().letters());
                additionalData.put("offered_letters", answer.offered().stream()
                        .map(LetterSoundLearningSimulator.Candidate::letters)
                        .toList());
                event.setAdditionalData(additionalData.toString());
                literacyAssessmentEventDao.create(event);
            }

            populatePhonemicAwarenessEvents(webApplicationContext, student, learnerType, now);

            populateFamiliarWordReadingEvents(webApplicationContext, student, learnerType, answers, wordCandidates, now);

            populateSyllableNamingEvents(webApplicationContext, student, learnerType, answers, syllableCandidates, now);
        }
    }

    /**
     * Generate PHONEMIC_AWARENESS assessment events for a student, as if reported by the sound-cards app
     * (https://github.com/elimu-ai/sound-cards).
     * <p>
     * The events are simulated in the same way as the letter-sound events: Each round assesses the most
     * frequent sounds that are not yet memorized, with two options per question.
     */
    private void populatePhonemicAwarenessEvents(WebApplicationContext webApplicationContext, Student student, LearnerType learnerType, Calendar now) {
        // The sounds are identified by their IPA value (instead of the letters used for letter-sounds)
        List<LetterSoundLearningSimulator.Candidate> candidates = webApplicationContext.getBean(SoundDao.class).readAll().stream()
                .map(sound -> new LetterSoundLearningSimulator.Candidate(
                        sound.getId(),
                        sound.getValueIpa(),
                        sound.getValueIpa(),
                        sound.getUsageCount()
                ))
                .toList();

        int studentNumber = learnerType.ordinal() + 1;
        List<LetterSoundLearningSimulator.Answer> answers =
                new LetterSoundLearningSimulator(candidates, learnerType, 100 + studentNumber).simulate(now);
        log.info("Student #" + student.getId() + " (" + learnerType + "): storing " + answers.size() + " PHONEMIC_AWARENESS assessment events");

        LiteracyAssessmentEventDao literacyAssessmentEventDao = webApplicationContext.getBean(LiteracyAssessmentEventDao.class);
        for (LetterSoundLearningSimulator.Answer answer : answers) {
            LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
            event.setTimestamp(answer.timestamp());
            event.setAndroidId(student.getAndroidId());
            event.setPackageName("ai.elimu.soundcards");
            event.setPackageVersion(1_002_003);
            event.setMasteryScore(answer.masteryScore());
            event.setTimeSpentMs(answer.timeSpentMs());
            event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
            event.setExperimentGroup(ExperimentGroup.values()[learnerType.ordinal() % 2]);
            event.setLiteracySkill(LiteracySkill.PHONEMIC_AWARENESS);
            JSONObject additionalData = new JSONObject();
            additionalData.put("sound_id", answer.correct().id());
            event.setAdditionalData(additionalData.toString());
            literacyAssessmentEventDao.create(event);
        }
    }

    /**
     * Generate FAMILIAR_WORD_READING assessment events for a student.
     * <p>
     * Words are introduced systematically: A word is only assessed once the student has memorized all
     * of its letter-sounds (recall probability of at least 80%), based on the student's
     * LETTER_IDENTIFICATION events.
     */
    private void populateFamiliarWordReadingEvents(WebApplicationContext webApplicationContext, Student student, LearnerType learnerType,
            List<LetterSoundLearningSimulator.Answer> letterSoundAnswers, List<FamiliarWordReadingSimulator.Candidate> wordCandidates, Calendar now) {
        int studentNumber = learnerType.ordinal() + 1;
        List<FamiliarWordReadingSimulator.Answer> answers =
                new FamiliarWordReadingSimulator(wordCandidates, learnerType, 200 + studentNumber, letterSoundAnswers).simulate(now);
        log.info("Student #" + student.getId() + " (" + learnerType + "): storing " + answers.size() + " FAMILIAR_WORD_READING assessment events");

        LiteracyAssessmentEventDao literacyAssessmentEventDao = webApplicationContext.getBean(LiteracyAssessmentEventDao.class);
        for (FamiliarWordReadingSimulator.Answer answer : answers) {
            LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
            event.setTimestamp(answer.timestamp());
            event.setAndroidId(student.getAndroidId());
            event.setPackageName("ai.elimu.maneno");
            event.setPackageVersion(1_002_003);
            event.setMasteryScore(answer.masteryScore());
            event.setTimeSpentMs(answer.timeSpentMs());
            event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
            event.setExperimentGroup(ExperimentGroup.values()[learnerType.ordinal() % 2]);
            event.setLiteracySkill(LiteracySkill.FAMILIAR_WORD_READING);
            JSONObject additionalData = new JSONObject();
            additionalData.put("word_id", answer.word().id());
            event.setAdditionalData(additionalData.toString());
            literacyAssessmentEventDao.create(event);
        }
    }

    /**
     * Generate SYLLABLE_NAMING assessment events for a student.
     * <p>
     * Syllables are introduced systematically (same concept as with words): A syllable is only assessed once
     * the student has memorized all of its letter-sounds (recall probability of at least 80%), based on the
     * student's LETTER_IDENTIFICATION events.
     */
    private void populateSyllableNamingEvents(WebApplicationContext webApplicationContext, Student student, LearnerType learnerType,
            List<LetterSoundLearningSimulator.Answer> letterSoundAnswers, List<SyllableNamingSimulator.Candidate> syllableCandidates, Calendar now) {
        int studentNumber = learnerType.ordinal() + 1;
        List<SyllableNamingSimulator.Answer> answers =
                new SyllableNamingSimulator(syllableCandidates, learnerType, 300 + studentNumber, letterSoundAnswers).simulate(now);
        log.info("Student #" + student.getId() + " (" + learnerType + "): storing " + answers.size() + " SYLLABLE_NAMING assessment events");

        LiteracyAssessmentEventDao literacyAssessmentEventDao = webApplicationContext.getBean(LiteracyAssessmentEventDao.class);
        for (SyllableNamingSimulator.Answer answer : answers) {
            LiteracyAssessmentEvent event = new LiteracyAssessmentEvent();
            event.setTimestamp(answer.timestamp());
            event.setAndroidId(student.getAndroidId());
            event.setPackageName("ai.elimu.silabi");
            event.setPackageVersion(1_002_003);
            event.setMasteryScore(answer.masteryScore());
            event.setTimeSpentMs(answer.timeSpentMs());
            event.setResearchExperiment(ResearchExperiment.EXP_0_WORD_EMOJIS);
            event.setExperimentGroup(ExperimentGroup.values()[learnerType.ordinal() % 2]);
            event.setLiteracySkill(LiteracySkill.SYLLABLE_NAMING);
            JSONObject additionalData = new JSONObject();
            additionalData.put("syllable_text", answer.syllable().text());
            additionalData.put("letter_sound_ids", answer.syllable().letterSoundIds());
            event.setAdditionalData(additionalData.toString());
            literacyAssessmentEventDao.create(event);
        }
    }

    /**
     * Populate the database with dummy content so that the regression tests will pass.
     */
    private void populateDatabase(WebApplicationContext webApplicationContext) {
        log.info("populateDatabase");


        ContributorDao contributorDao = (ContributorDao) webApplicationContext.getBean("contributorDao");

        Contributor contributor = new Contributor();
        contributor.setEmail("dev@elimu.ai");
        contributor.setRoles(new HashSet<>(Arrays.asList(Role.CONTRIBUTOR)));
        contributorDao.create(contributor);

        
        LetterDao letterDao = (LetterDao) webApplicationContext.getBean("letterDao");
        
        Letter letterM = new Letter();
        letterM.setText("ม");
        letterDao.create(letterM);
        
        Letter letterAA = new Letter();
        letterAA.setText("◌า");
        letterDao.create(letterAA);

        Letter letterS = new Letter();
        letterS.setText("ส");
        letterDao.create(letterS);

        
        SoundDao soundDao = (SoundDao) webApplicationContext.getBean("soundDao");
        
        Sound soundM = new Sound();
        soundM.setValueIpa("m");
        soundM.setValueSampa("m");
        soundM.setUsageCount(9_962);
        soundDao.create(soundM);
        
        Sound soundAA = new Sound();
        soundAA.setValueIpa("aː");
        soundAA.setValueSampa("a:");
        soundAA.setUsageCount(30_315);
        soundDao.create(soundAA);

        Sound soundS = new Sound();
        soundS.setValueIpa("s");
        soundS.setValueSampa("s");
        soundS.setUsageCount(1_526);
        soundDao.create(soundS);

        
        LetterSoundDao letterSoundDao = (LetterSoundDao) webApplicationContext.getBean("letterSoundDao");
        
        LetterSound letterSoundM = new LetterSound();
        letterSoundM.setLetters(Arrays.asList(letterM));
        letterSoundM.setSounds(Arrays.asList(soundM));
        letterSoundDao.create(letterSoundM);

        LetterSound letterSoundAA = new LetterSound();
        letterSoundAA.setLetters(Arrays.asList(letterAA));
        letterSoundAA.setSounds(Arrays.asList(soundAA));
        letterSoundDao.create(letterSoundAA);

        LetterSound letterSoundS = new LetterSound();
        letterSoundS.setLetters(Arrays.asList(letterS));
        letterSoundS.setSounds(Arrays.asList(soundS));
        letterSoundDao.create(letterSoundS);

        
        WordDao wordDao = (WordDao) webApplicationContext.getBean("wordDao");

        Word wordMAA = new Word();
        wordMAA.setText("มา");
        wordMAA.setLetterSounds(Arrays.asList(letterSoundM, letterSoundAA));
        wordDao.create(wordMAA);

        Word wordSAAM = new Word();
        wordSAAM.setText("สาม");
        wordSAAM.setLetterSounds(Arrays.asList(letterSoundS, letterSoundAA, letterSoundM));
        wordDao.create(wordSAAM);


        NumberDao numberDao = (NumberDao) webApplicationContext.getBean("numberDao");
        
        Number number3 = new Number();
        number3.setValue(3);
        number3.setWords(Arrays.asList(wordSAAM));
        numberDao.create(number3);

        
        EmojiDao emojiDao = (EmojiDao) webApplicationContext.getBean("emojiDao");
        
        Emoji emoji = new Emoji();
        emoji.setGlyph("⌚");
        emoji.setUnicodeVersion(1.1);
        emoji.setUnicodeEmojiVersion(1.0);
        emojiDao.create(emoji);


        ImageDao imageDao = (ImageDao) webApplicationContext.getBean("imageDao");

        Image image = new Image();
        image.setTitle("placeholder");
        try {
            ResourceLoader resourceLoader = new ClassRelativeResourceLoader(this.getClass());
            Resource resource = resourceLoader.getResource("placeholder.png");
            byte[] bytes = Files.readAllBytes(resource.getFile().toPath());
            image.setFileSize(bytes.length);
            image.setChecksumMd5(ChecksumHelper.calculateMD5(bytes));
            int[] dominantColor = ImageColorHelper.getDominantColor(bytes);
            image.setDominantColor(dominantColor[0] + "," + dominantColor[1] + "," + dominantColor[2]);
        } catch (IOException e) {
            logger.error(null, e);
        }
        image.setImageFormat(ImageFormat.PNG);
        image.setContentType("image/png");
        imageDao.create(image);


        StoryBookDao storyBookDao = (StoryBookDao) webApplicationContext.getBean("storyBookDao");

        StoryBook storyBook = new StoryBook();
        storyBook.setTitle("ไปเที่ยวเสียมราฐกันเถอะ");
        storyBookDao.create(storyBook);


        StoryBookChapterDao storyBookChapterDao = (StoryBookChapterDao) webApplicationContext.getBean("storyBookChapterDao");

        StoryBookChapter storyBookChapter = new StoryBookChapter();
        storyBookChapter.setStoryBook(storyBook);
        storyBookChapter.setSortOrder(0);
        storyBookChapterDao.create(storyBookChapter);


        StoryBookParagraphDao storyBookParagraphDao = (StoryBookParagraphDao) webApplicationContext.getBean("storyBookParagraphDao");

        StoryBookParagraph storyBookParagraph1 = new StoryBookParagraph();
        storyBookParagraph1.setStoryBookChapter(storyBookChapter);
        storyBookParagraph1.setSortOrder(0);
        storyBookParagraph1.setOriginalText("ฉัน ชื่อ ซารูน");
        storyBookParagraphDao.create(storyBookParagraph1);

        StoryBookParagraph storyBookParagraph2 = new StoryBookParagraph();
        storyBookParagraph2.setStoryBookChapter(storyBookChapter);
        storyBookParagraph2.setSortOrder(1);
        storyBookParagraph2.setOriginalText("ฉัน มา จาก จังหวัด ตาแก้ว");
        storyBookParagraphDao.create(storyBookParagraph2);


        VideoDao videoDao = (VideoDao) webApplicationContext.getBean("videoDao");

        Video video = new Video();
        video.setTitle("placeholder");
        try {
            ResourceLoader resourceLoader = new ClassRelativeResourceLoader(this.getClass());
            Resource resource = resourceLoader.getResource("placeholder.mp4");
            byte[] bytes = Files.readAllBytes(resource.getFile().toPath());
            video.setFileSize(bytes.length);
            video.setChecksumMd5(ChecksumHelper.calculateMD5(bytes));
            video.setChecksumGitHub("1331d7c476649f4449ec7c6663fc107ce2b4d88b");
        } catch (IOException e) {
            logger.error(null, e);
        }
        video.setVideoFormat(VideoFormat.MP4);
        video.setContentType("video/mp4");
        videoDao.create(video);


        ApplicationDao applicationDao = (ApplicationDao) webApplicationContext.getBean("applicationDao");

        Application application = new Application();
        application.setPackageName("ai.elimu.soundcards");
        application.setRepoName("sound-cards");
        application.setApplicationStatus(ApplicationStatus.MISSING_APK);
        application.setContributor(contributor);
        applicationDao.create(application);


        StudentDao studentDao = (StudentDao) webApplicationContext.getBean("studentDao");

        Student student1 = new Student();
        student1.setAndroidId("e387e38700000001");
        studentDao.create(student1);

        Student student2 = new Student();
        student2.setAndroidId("e387e38700000002");
        studentDao.create(student2);

        Student student3 = new Student();
        student3.setAndroidId("e387e38700000003");
        studentDao.create(student3);


        // Generate daily literacy assessment events from 30 days ago until now
        Calendar calendar30DaysAgo = Calendar.getInstance();
        calendar30DaysAgo.add(Calendar.DAY_OF_YEAR, -30);
        Calendar day = (Calendar) calendar30DaysAgo.clone();
        LiteracyAssessmentEventDao literacyAssessmentEventDao = (LiteracyAssessmentEventDao) webApplicationContext.getBean("literacyAssessmentEventDao");
        int dayCount = 1;
        while (!day.after(Calendar.getInstance())) {
            List<Student> students = studentDao.readAll();
            for (Student student : students) {
                ResearchExperiment researchExperiment = ResearchExperiment.EXP_0_WORD_EMOJIS;
                ExperimentGroup experimentGroup = ExperimentGroup.values()[(int) (Math.random() * 2)];
                int randomNumberOfLiteracyAssessmentEvents = (int) (Math.random() * 10);
                for (int i = 0; i < randomNumberOfLiteracyAssessmentEvents; i++) {
                    LiteracyAssessmentEvent literacyAssessmentEvent = new LiteracyAssessmentEvent();
                    literacyAssessmentEvent.setTimestamp((Calendar) day.clone());
                    literacyAssessmentEvent.setAndroidId(student.getAndroidId());
                    literacyAssessmentEvent.setPackageName("ai.elimu.herufi");
                    literacyAssessmentEvent.setPackageVersion(1_002_003);
                    literacyAssessmentEvent.setMasteryScore((float) (int) (Math.random() * 2));
                    literacyAssessmentEvent.setTimeSpentMs((long) (Math.random() * 5_000));
                    literacyAssessmentEvent.setResearchExperiment(researchExperiment);
                    literacyAssessmentEvent.setExperimentGroup(experimentGroup);
                    literacyAssessmentEvent.setLiteracySkill(LiteracySkill.LETTER_IDENTIFICATION);
                    JSONObject additionalData = new JSONObject();
                    additionalData.put("letter_sound_id", letterSoundM.getId());
                    literacyAssessmentEvent.setAdditionalData(additionalData.toString());
                    literacyAssessmentEventDao.create(literacyAssessmentEvent);

                    literacyAssessmentEvent = new LiteracyAssessmentEvent();
                    literacyAssessmentEvent.setTimestamp((Calendar) day.clone());
                    literacyAssessmentEvent.setAndroidId(student.getAndroidId());
                    literacyAssessmentEvent.setPackageName("ai.elimu.herufi");
                    literacyAssessmentEvent.setPackageVersion(1_002_003);
                    literacyAssessmentEvent.setMasteryScore((float) (int) (Math.random() * 2));
                    literacyAssessmentEvent.setTimeSpentMs((long) (Math.random() * 5_000));
                    literacyAssessmentEvent.setResearchExperiment(researchExperiment);
                    literacyAssessmentEvent.setExperimentGroup(experimentGroup);
                    literacyAssessmentEvent.setLiteracySkill(LiteracySkill.LETTER_IDENTIFICATION);
                    additionalData = new JSONObject();
                    additionalData.put("letter_sound_id", letterSoundAA.getId());
                    literacyAssessmentEvent.setAdditionalData(additionalData.toString());
                    literacyAssessmentEventDao.create(literacyAssessmentEvent);

                    literacyAssessmentEvent = new LiteracyAssessmentEvent();
                    literacyAssessmentEvent.setTimestamp((Calendar) day.clone());
                    literacyAssessmentEvent.setAndroidId(student.getAndroidId());
                    literacyAssessmentEvent.setPackageName("ai.elimu.herufi");
                    literacyAssessmentEvent.setPackageVersion(1_002_003);
                    literacyAssessmentEvent.setMasteryScore((float) (int) (Math.random() * 2));
                    literacyAssessmentEvent.setTimeSpentMs((long) (Math.random() * 5_000));
                    literacyAssessmentEvent.setResearchExperiment(researchExperiment);
                    literacyAssessmentEvent.setExperimentGroup(experimentGroup);
                    literacyAssessmentEvent.setLiteracySkill(LiteracySkill.LETTER_IDENTIFICATION);
                    additionalData = new JSONObject();
                    additionalData.put("letter_sound_id", letterSoundS.getId());
                    literacyAssessmentEvent.setAdditionalData(additionalData.toString());
                    literacyAssessmentEventDao.create(literacyAssessmentEvent);
                }
            }
            day.add(Calendar.DAY_OF_YEAR, 1);
            dayCount++;
        }
    }
}
