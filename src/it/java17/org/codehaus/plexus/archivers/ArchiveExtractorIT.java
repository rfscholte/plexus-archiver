package org.codehaus.plexus.archivers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.codehaus.plexus.archivers.config.ResourceScan;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;
import org.codehaus.plexus.components.io.fileselectors.IncludeExcludeFileSelector;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class ArchiveExtractorIT {

    @Test
    void extractsOnlyEntriesMatchingNamePatterns(@TempDir Path tempDir) throws Exception {
        Path archive = createArchive(tempDir);
        Path destination = Files.createDirectories(tempDir.resolve("destination"));

        Archivers.createUnArchiver(UnArchiverConfigurer.config(settings -> {
                    settings.setDestination(destination);
                    settings.setFileSelectors(List.of(includes("**/*.txt")));
                }))
                .extractArchive(archive);

        assertThat(destination.resolve("readme.txt")).hasContent("readme");
        assertThat(destination.resolve("docs/guide.txt")).hasContent("guide");
        assertThat(destination.resolve("config.xml")).doesNotExist();
    }

    @Test
    void selectorReceivesArchiveRelativeEntryInfo(@TempDir Path tempDir) throws Exception {
        Path archive = createArchive(tempDir);
        Path destination = Files.createDirectories(tempDir.resolve("destination"));

        Archivers.createUnArchiver(UnArchiverConfigurer.config(settings -> {
                    settings.setDestination(destination);
                    settings.setFileSelectors(
                            List.of(entry -> entry.isFile() && entry.getName().startsWith("docs/")));
                }))
                .extractArchive(archive);

        assertThat(destination.resolve("docs/guide.txt")).hasContent("guide");
        assertThat(destination.resolve("readme.txt")).doesNotExist();
        assertThat(destination.resolve("config.xml")).doesNotExist();
    }

    @Test
    void allSelectorsMustMatch(@TempDir Path tempDir) throws Exception {
        Path archive = createArchive(tempDir);
        Path destination = Files.createDirectories(tempDir.resolve("destination"));

        Archivers.createUnArchiver(UnArchiverConfigurer.config(settings -> {
                    settings.setDestination(destination);
                    settings.setFileSelectors(List.of(includes("**/*.txt"), includes("docs/**")));
                }))
                .extractArchive(archive);

        assertThat(destination.resolve("docs/guide.txt")).hasContent("guide");
        assertThat(destination.resolve("readme.txt")).doesNotExist();
        assertThat(destination.resolve("config.xml")).doesNotExist();
    }

    @Test
    void lastSelectionWins(@TempDir Path tempDir) throws Exception {
        Path archive = createArchive(tempDir);
        Path destination = Files.createDirectories(tempDir.resolve("destination"));

        Archivers.createUnArchiver(UnArchiverConfigurer.config(settings -> {
                    settings.setDestination(destination);
                    settings.setFileSelectors(List.of(entry -> false));
                    settings.setFileSelectors(List.of(includes("*.xml")));
                }))
                .extractArchive(archive);

        assertThat(destination.resolve("config.xml")).hasContent("<config/>");
        assertThat(destination.resolve("readme.txt")).doesNotExist();
    }

    private static FileSelector includes(String... patterns) {
        IncludeExcludeFileSelector selector = new IncludeExcludeFileSelector();
        selector.setIncludes(patterns);
        return selector;
    }

    private static Path createArchive(Path tempDir) throws Exception {
        Path source = Files.createDirectories(tempDir.resolve("source"));
        Files.writeString(source.resolve("readme.txt"), "readme");
        Files.writeString(source.resolve("config.xml"), "<config/>");
        Files.createDirectories(source.resolve("docs"));
        Files.writeString(source.resolve("docs/guide.txt"), "guide");

        Path archive = tempDir.resolve("archive.zip");
        Archivers.createArchiver(ArchiverConfigurer.config(
                        settings -> settings.addResource(ResourceScan.fromDirectory(source), emit -> {})))
                .createArchive(archive);
        return archive;
    }
}
