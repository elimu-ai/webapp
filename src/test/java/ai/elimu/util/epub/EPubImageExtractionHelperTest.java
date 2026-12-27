package ai.elimu.util.epub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.core.io.ClassRelativeResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import lombok.extern.slf4j.Slf4j;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
public class EPubImageExtractionHelperTest {

    @ParameterizedTest
    @MethodSource("wrappedImageCases")
    void extractsWrappedChapterImages(String body, String expected, String storedImage, @TempDir Path dir) throws IOException {
        Path content = Files.createDirectory(dir.resolve("content"));
        Path chapter = content.resolve("chapter.xhtml");
        Files.writeString(chapter, "<html xmlns=\"http://www.w3.org/1999/xhtml\"><body>" + body + "</body></html>");
        Files.writeString(dir.resolve("outside.png"), "outside image");
        Files.writeString(content.resolve("outside.png"), "different local image");
        Files.createDirectory(content.resolve("folder.png"));
        if (storedImage != null) {
            Files.writeString(content.resolve(storedImage), "test illustration");
        }

        assertEquals(expected, EPubImageExtractionHelper.extractImageReferenceFromChapterFile(chapter.toFile()));
    }

    static Stream<Arguments> wrappedImageCases() {
        String wrapped = wrappedImage("illustration.jpeg");
        return Stream.of(
                Arguments.of(wrapped + "<p>A hill.</p>", "illustration.jpeg", "illustration.jpeg"),
                Arguments.of(wrapped, "illustration.jpeg", "illustration.jpeg"),
                Arguments.of(wrapped + "<img src='direct.png'/>", "direct.png", "illustration.jpeg"),
                Arguments.of(wrapped + "<div class='container'><img src='direct.png'/></div>", "direct.png", "illustration.jpeg"),
                Arguments.of("<p>No picture.</p>", null, null),
                Arguments.of("<div><a><img src='icon.png'/></a></div>", null, "icon.png"),
                Arguments.of("<div><img alt='No source'/></div>", null, null),
                Arguments.of(wrappedImage("https://example.org/picture.png"), null, "picture.png"),
                Arguments.of(wrappedImage("%69tem_image_1.png"), "item_image_1.png", "item_image_1.png"),
                Arguments.of(wrappedImage("%E6%8F%92%E5%9C%96.png"), "插圖.png", "插圖.png"),
                Arguments.of(wrappedImage("插圖.png"), "插圖.png", "插圖.png"),
                Arguments.of(wrappedImage("picture%20one%2Epn%67"), "picture one.png", "picture one.png"),
                Arguments.of(wrappedImage("x+y.png"), "x+y.png", "x+y.png"),
                Arguments.of(wrappedImage("photo%231.png"), "photo#1.png", "photo#1.png"),
                Arguments.of(wrappedImage("missing.png") + wrapped, "illustration.jpeg", "illustration.jpeg"),
                Arguments.of(wrapped + wrappedImage("outside.png"), "illustration.jpeg", "illustration.jpeg"),
                Arguments.of(wrappedImage("%2569tem_image_1.png"), "%69tem_image_1.png", "%69tem_image_1.png"),
                Arguments.of(wrappedImage("%252f.png"), "%2f.png", "%2f.png"),
                Arguments.of(wrappedImage("broken%.png"), null, "broken%.png"),
                Arguments.of(wrappedImage("missing.png"), null, null),
                Arguments.of(wrappedImage("folder.png"), null, null),
                Arguments.of(wrappedImage("../outside.png"), null, null),
                Arguments.of(wrappedImage("%2e%2e%2foutside.png"), null, null),
                Arguments.of(wrappedImage("..%5coutside.png"), null, null),
                Arguments.of(wrappedImage("%2foutside.png"), null, null),
                Arguments.of(wrappedImage("outside.png?x=1"), null, null),
                Arguments.of(wrappedImage("outside.png#part"), null, null),
                Arguments.of(wrappedImage("//host/outside.png"), null, null),
                Arguments.of(wrappedImage("file%3Aoutside.png"), null, null),
                Arguments.of(wrappedImage("nul%00.png"), null, null));
    }

    private static String wrappedImage(String src) {
        return "<div><img src='" + src + "' alt='A hill'/></div>";
    }

    @Test	
    public void testExtractImageReferenceFromChapterFile_GLOBAL_DIGITAL_LIBRARY_eng() throws IOException {	
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);	
        Resource resource = resourceLoader.getResource("eng-gdl-1349.epub_chapter-3.xhtml");	
        File xhtmlFile = resource.getFile();	
        log.debug("xhtmlFile: " + xhtmlFile);	

        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);	
        assertEquals("21f0ca572d1f21c4813bfb910ccb935d.jpg", imageReference);	
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_STORYWEAVER_hin() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("hin-sw-10145-ek-sau-saintisvan-paer.epub_4.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);

        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("image_4.jpg", imageReference);
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_STORYWEAVER_tgl() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("tgl-sw-105391-tayo-ay-magbilang.epub_8.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);

        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("image_8.jpg", imageReference);
    }
    
    @Test
    public void testExtractImageReferenceFromChapterFile_LETS_READ_ASIA_eng() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("eng-lra-377b7e63-6126-4cfe-bcee-1538d75c1b2f_Page_1.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("p-1.jpg", imageReference);
    }
    
    @Test
    public void testExtractImageReferenceFromChapterFile_LETS_READ_ASIA_tgl() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("tgl-lra-faa0d66e-564f-4d72-a1d3-ec46fb754205.epub_Page_3.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("image_3.jpg", imageReference);
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_LETS_READ_ASIA_vie() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("vie-lra-4a049c77-4861-4513-8bf4-6d17c0199ae1.epub_Page_1.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("p-1.jpg", imageReference);
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_LETS_READ_ASIA_tha() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("tha-lra-376896c7-b7de-40ee-83c3-d11e5bf68e19.epub_Page_9.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("p-9.jpg", imageReference);
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_STORYWEAVER_tha() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("tha-sw-587076-phb-kan-pen-khrang-raek.epub_2.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("image_2.jpg", imageReference);
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_STORYWEAVER_tha_page9() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("tha-sw-446843-kon-kong-joa-jing-jog.epub_9.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("image_9.jpg", imageReference);
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_THA_LRA_c2d75faf_ch8() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("tha-lra-c2d75faf-4145-424f-9f58-21182945d986.epub_Page_8.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("p-9.jpg", imageReference);
    }

    @Test
    public void testExtractImageReferenceFromChapterFile_VIE_LRA_b46cf9ee_ch2() throws IOException {
        ResourceLoader resourceLoader = new ClassRelativeResourceLoader(EPubImageExtractionHelper.class);
        Resource resource = resourceLoader.getResource("vie-lra-b46cf9ee-1298-4b81-a285-ecd5c2021af6.epub_Page_2.xhtml");
        File xhtmlFile = resource.getFile();
        log.debug("xhtmlFile: " + xhtmlFile);
        
        String imageReference = EPubImageExtractionHelper.extractImageReferenceFromChapterFile(xhtmlFile);
        assertEquals("p-2.jpg", imageReference);
    }
}
