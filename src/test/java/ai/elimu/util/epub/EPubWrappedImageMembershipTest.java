package ai.elimu.util.epub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EPubWrappedImageMembershipTest {

    @Test
    public void wrappedImageMustBelongToTheCurrentUpload(@TempDir Path dir) throws IOException {
        File staleImage = Files.writeString(dir.resolve("stale.png"), "previous upload").toFile();
        File currentImage = Files.writeString(dir.resolve("current.png"), "current upload").toFile();
        Path chapter = dir.resolve("chapter.xhtml");
        List<File> filesInEPub = List.of(chapter.toFile(), currentImage);

        Files.writeString(chapter, "<html><body><div><img src='stale.png'/></div></body></html>");
        assertNull(EPubImageExtractionHelper.extractImageReferenceFromChapterFile(chapter.toFile(), filesInEPub));
        assertEquals("stale.png", EPubImageExtractionHelper.extractImageReferenceFromChapterFile(
                chapter.toFile(), List.of(chapter.toFile(), staleImage)));

        Files.writeString(chapter, "<html><body><div><img src='stale.png'/></div><div><img src='current.png'/></div></body></html>");
        assertEquals("current.png", EPubImageExtractionHelper.extractImageReferenceFromChapterFile(chapter.toFile(), filesInEPub));
    }

    @Test
    public void equivalentChapterAndArchivePathsMatch(@TempDir Path dir) throws IOException {
        Path pages = Files.createDirectory(dir.resolve("Pages"));
        Files.createDirectory(pages.resolve("unused"));
        Path currentImage = Files.writeString(pages.resolve("photo.png"), "current illustration");
        Path chapter = pages.resolve("chapter.xhtml");
        Files.writeString(chapter, "<html><body><div><img src='%70hoto.png'/></div></body></html>");
        List<File> filesInEPub = List.of(chapter.toFile(), currentImage.toFile());

        assertEquals("photo.png", EPubImageExtractionHelper.extractImageReferenceFromChapterFile(
                pages.resolve("./chapter.xhtml").toFile(), filesInEPub));
        assertEquals("photo.png", EPubImageExtractionHelper.extractImageReferenceFromChapterFile(
                pages.resolve("unused/../chapter.xhtml").toFile(), filesInEPub));
        assertEquals("photo.png", EPubImageExtractionHelper.extractImageReferenceFromChapterFile(
                chapter.toFile(), List.of(chapter.toFile(), pages.resolve("./photo.png").toFile())));
    }

    @Test
    public void equivalentPathsDoNotIncludeUnlistedFiles(@TempDir Path dir) throws IOException {
        Path pages = Files.createDirectory(dir.resolve("Pages"));
        Path staleImage = Files.writeString(pages.resolve("stale.png"), "previous upload");
        Path currentImage = Files.writeString(pages.resolve("current.png"), "current upload");
        Path chapter = pages.resolve("chapter.xhtml");
        Files.writeString(chapter, "<html><body><div><img src='stale.png'/></div><div><img src='current.png'/></div></body></html>");

        assertEquals("current.png", EPubImageExtractionHelper.extractImageReferenceFromChapterFile(
                pages.resolve("./chapter.xhtml").toFile(), List.of(chapter.toFile(), currentImage.toFile())));
        assertNull(EPubImageExtractionHelper.extractImageReferenceFromChapterFile(
                pages.resolve("./chapter.xhtml").toFile(), List.of(chapter.toFile())));
    }

    @Test
    public void knownLayoutsStillTakePriority(@TempDir Path dir) throws IOException {
        File image = Files.writeString(dir.resolve("wrapped.png"), "wrapped illustration").toFile();
        Path chapter = dir.resolve("chapter.xhtml");
        Files.writeString(chapter, "<html><body><div><img src='wrapped.png'/></div><img src='direct.png'/></body></html>");
        assertEquals("direct.png", EPubImageExtractionHelper.extractImageReferenceFromChapterFile(
                chapter.toFile(), List.of(chapter.toFile(), image)));
    }
}
