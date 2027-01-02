package org.codehaus.plexus.archivers;

import java.nio.file.Files;
import java.nio.file.Path;

import org.codehaus.plexus.archivers.config.NameMatcher;
import org.codehaus.plexus.archivers.config.ResourceScan;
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
                    settings.emitEntries(NameMatcher.includes("**/*.txt"));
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
                    settings.emitEntries(entry -> entry.isFile() && entry.name().startsWith("docs/"));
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
                    settings.emitEntries(e -> NameMatcher.includes("**/*.txt").matches(e)
                            && NameMatcher.includes("docs/**").matches(e));
                }))
                .extractArchive(archive);

        assertThat(destination.resolve("docs/guide.txt")).hasContent("guide");
        assertThat(destination.resolve("readme.txt")).doesNotExist();
        assertThat(destination.resolve("config.xml")).doesNotExist();
    }

    private static Path createArchive(Path tempDir) throws Exception {
        Path source = Files.createDirectories(tempDir.resolve("source"));
        Files.writeString(source.resolve("readme.txt"), "readme");
        Files.writeString(source.resolve("config.xml"), "<config/>");
        Files.createDirectories(source.resolve("docs"));
        Files.writeString(source.resolve("docs/guide.txt"), "guide");

        Path archive = tempDir.resolve("archive.zip");
        Archivers.createArchiver(ArchiverConfigurer.config(
                        settings -> settings.addResources(ResourceScan.fromDirectory(source))))
                .createArchive(archive);
        return archive;
    }
}
