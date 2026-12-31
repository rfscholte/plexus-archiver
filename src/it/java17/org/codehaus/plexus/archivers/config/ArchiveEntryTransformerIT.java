package org.codehaus.plexus.archivers.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.codehaus.plexus.archivers.ArchiverConfigurer;
import org.codehaus.plexus.archivers.Archivers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class ArchiveEntryTransformerIT {

    @Test
    void transformersApplyPerResource(@TempDir Path tempDir) throws Exception {
        Path dir1 = tempDir.resolve("dir1");
        Path dir2 = tempDir.resolve("dir2");
        Files.createDirectories(dir1);
        Files.createDirectories(dir2);
        Files.writeString(dir1.resolve("file.txt"), "content1");
        Files.writeString(dir2.resolve("file.txt"), "content2");

        Path archivePath = tempDir.resolve("archive.zip");

        ArchiverConfigurer configuration = ArchiverConfigurer.config(settings -> {
            settings.addResources(ResourceScan.fromDirectory(dir1), ArchiveEntryTransformer.prefix("first/"));

            settings.addResources(ResourceScan.fromDirectory(dir2), ArchiveEntryTransformer.prefix("second/"));
        });

        Archivers.createArchiver(configuration).createArchive(archivePath);

        try (ZipFile zip = new ZipFile(archivePath.toFile())) {
            assertFileContents(
                    zip,
                    Map.of(
                            "first/file.txt", "content1",
                            "second/file.txt", "content2"));
        }
    }

    private static void assertFileContents(ZipFile zip, Map<String, String> expected) throws IOException {
        assertThat(zip.stream()
                        .filter(entry -> !entry.isDirectory())
                        .map(ZipEntry::getName)
                        .toList())
                .containsExactlyInAnyOrderElementsOf(expected.keySet());

        for (Map.Entry<String, String> file : expected.entrySet()) {
            ZipEntry entry = zip.getEntry(file.getKey());
            assertThat(entry).as("entry %s", file.getKey()).isNotNull();
            assertThat(entry.isDirectory()).isFalse();

            try (InputStream input = zip.getInputStream(entry)) {
                assertThat(input.readAllBytes())
                        .as("contents of %s", file.getKey())
                        .isEqualTo(file.getValue().getBytes(StandardCharsets.UTF_8));
            }
        }
    }
}
