package org.codehaus.plexus.archivers.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;

import org.codehaus.plexus.archivers.ArchiverConfigurer;
import org.codehaus.plexus.archivers.Archivers;
import org.codehaus.plexus.archivers.UnArchiverConfigurer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class ExistingFileHandlingIT {

    @Test
    void keepNewerPreservesNewerDestinationFile(@TempDir Path tempDir) throws Exception {
        Path target = extractOverExistingFile(tempDir, ExistingFileHandling.KEEP_NEWER);
        assertThat(target).hasContent("local");
    }

    @Test
    void overwriteReplacesDestinationFile(@TempDir Path tempDir) throws Exception {
        Path target = extractOverExistingFile(tempDir, ExistingFileHandling.OVERWRITE);
        assertThat(target).hasContent("archived");
    }

    private static Path extractOverExistingFile(Path tempDir, ExistingFileHandling handling) throws Exception {
        Path source = Files.createDirectories(tempDir.resolve("source"));
        Files.writeString(source.resolve("file.txt"), "archived");
        Path archive = tempDir.resolve("archive.zip");
        // entries get an old timestamp, so the existing destination file is newer
        Archivers.createArchiver(ArchiverConfigurer.reproducible(rb ->
                                rb.setOverrideLastModifiedTime(FileTime.from(Instant.parse("2020-01-01T00:00:00Z"))))
                        .config(settings -> settings.addResource(ResourceScan.fromDirectory(source), emit -> {})))
                .createArchive(archive);

        Path destination = Files.createDirectories(tempDir.resolve("destination"));
        Path target = Files.writeString(destination.resolve("file.txt"), "local");

        Archivers.createUnArchiver(UnArchiverConfigurer.config(settings -> {
                    settings.setDestination(destination);
                    settings.setExistingFileHandling(handling);
                }))
                .extractArchive(archive);
        return target;
    }
}
