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

class ResourceScanIT {

    @Test
    void directoryScanAppliesMatcher(@TempDir Path tempDir) throws Exception {
        Path source = Files.createDirectories(tempDir.resolve("source"));
        Files.writeString(source.resolve("a.txt"), "a");
        Files.writeString(source.resolve("ignored.txt"), "x");
        Files.writeString(source.resolve("b.md"), "b");
        Path archive = tempDir.resolve("out.zip");

        Archivers.createArchiver(ArchiverConfigurer.config(settings -> settings.addResources(
                        ResourceScan.fromDirectory(source)
                                .matching(NamePatternBuilder.includes("**/*.txt")
                                        .excludes("**/ignored.txt")
                                        .toMatcher()),
                        ArchiveEntryTransformer.prefix("content/"))))
                .createArchive(archive);

        assertThat(fileNames(archive)).containsExactly("content/a.txt");
    }

    @Test
    void archiveScanAppliesMatcherAndPrefix(@TempDir Path tempDir) throws Exception {
        Path source = Files.createDirectories(tempDir.resolve("source"));
        Files.writeString(source.resolve("A.class"), "a");
        Files.writeString(source.resolve("module-info.class"), "m");
        Files.writeString(source.resolve("readme.txt"), "r");
        Path dependency = tempDir.resolve("dependency.jar");
        Archivers.createArchiver(ArchiverConfigurer.config(
                        settings -> settings.addResources(ResourceScan.fromDirectory(source))))
                .createArchive(dependency);

        Path archive = tempDir.resolve("out.zip");
        Archivers.createArchiver(ArchiverConfigurer.config(settings -> settings.addResources(
                        ResourceScan.fromArchive(dependency)
                                .matching(NamePatternBuilder.includes("**/*.class")
                                        .excludes("module-info.class")
                                        .toMatcher()),
                        ArchiveEntryTransformer.prefix("lib/"))))
                .createArchive(archive);

        assertThat(fileNames(archive)).containsExactly("lib/A.class");
    }

    @Test
    void perResourceEmptyDirectoryHandling(@TempDir Path tempDir) throws Exception {
        Path dir1 = tempDir.resolve("dir1");
        Path dir2 = tempDir.resolve("dir2");
        Files.createDirectories(dir1.resolve("empty"));
        Files.createDirectories(dir2.resolve("empty"));
        Files.writeString(dir1.resolve("file.txt"), "content");
        Files.writeString(dir2.resolve("file.txt"), "content");

        Path archivePath = tempDir.resolve("archive.zip");

        ArchiverConfigurer configuration = ArchiverConfigurer.config(settings -> {
            // First resource: include empty directories
            settings.addResources(
                    ResourceScan.fromDirectory(dir1, EmptyDirectoryHandling.INCLUDE),
                    ArchiveEntryTransformer.prefix("with-empty/"));

            // Second resource: exclude empty directories
            settings.addResources(
                    ResourceScan.fromDirectory(dir2, EmptyDirectoryHandling.EXCLUDE),
                    ArchiveEntryTransformer.prefix("no-empty/"));
        });

        Archivers.createArchiver(configuration).createArchive(archivePath);

        try (ZipFile zip = new ZipFile(archivePath.toFile())) {
            assertFileContents(
                    zip,
                    Map.of(
                            "with-empty/file.txt", "content",
                            "no-empty/file.txt", "content"));

            assertDirectory(zip, "with-empty/empty/");
            assertThat(zip.getEntry("no-empty/empty/")).isNull();
        }
    }

    private static java.util.List<String> fileNames(Path archive) throws Exception {
        try (ZipFile zip = new ZipFile(archive.toFile())) {
            return zip.stream()
                    .filter(entry -> !entry.isDirectory())
                    .map(ZipEntry::getName)
                    .filter(name -> !name.startsWith("META-INF/"))
                    .toList();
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

    private static void assertDirectory(ZipFile zip, String name) {
        ZipEntry entry = zip.getEntry(name);
        assertThat(entry).as("directory %s", name).isNotNull();
        assertThat(entry.isDirectory()).isTrue();
    }
}
