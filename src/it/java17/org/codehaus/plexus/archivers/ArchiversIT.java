package org.codehaus.plexus.archivers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

import org.codehaus.plexus.archivers.config.ArchiveEntryTransformer;
import org.codehaus.plexus.archivers.config.ResourceScan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class ArchiversIT {

    @Test
    void configuredLookupsCreateAndExtractArchive(@TempDir Path tempDirectory) throws Exception {
        Path source = Files.createDirectory(tempDirectory.resolve("source"));
        Files.writeString(source.resolve("message.txt"), "hello");

        Path archive = tempDirectory.resolve("archive.zip");
        Path destination = Files.createDirectory(tempDirectory.resolve("extracted"));

        ArchiveCreator creator = Archivers.createArchiver(ArchiverConfigurer.config(settings -> {
            settings.addResources(ResourceScan.fromDirectory(source), ArchiveEntryTransformer.prefix("content/"));
        }));

        creator.createArchive(archive);

        try (ZipFile zip = new ZipFile(archive.toFile())) {
            assertThat(zip.getEntry("content/message.txt")).isNotNull();
        }

        ArchiveExtractor extractor = Archivers.createUnArchiver(UnArchiverConfigurer.config(settings -> {
            settings.setDestination(destination);
        }));

        extractor.extractArchive(archive);

        assertThat(Files.readString(destination.resolve("content/message.txt"))).isEqualTo("hello");
    }
}
