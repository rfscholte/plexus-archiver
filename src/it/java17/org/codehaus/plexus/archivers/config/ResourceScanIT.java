package org.codehaus.plexus.archivers.config;

import java.nio.file.Files;
import java.nio.file.Path;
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

        Archivers.createArchiver(ArchiverConfigurer.config(settings -> settings.addResource(
                        ResourceScan.fromDirectory(source)
                                .matching(NamePatternBuilder.includes("**/*.txt")
                                        .excludes("**/ignored.txt")
                                        .toMatcher()),
                        emit -> emit.setPrefix("content/"))))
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
                        settings -> settings.addResource(ResourceScan.fromDirectory(source), emit -> {})))
                .createArchive(dependency);

        Path archive = tempDir.resolve("out.zip");
        Archivers.createArchiver(ArchiverConfigurer.config(settings -> settings.addResource(
                        ResourceScan.fromArchive(dependency)
                                .matching(NamePatternBuilder.includes("**/*.class")
                                        .excludes("module-info.class")
                                        .toMatcher()),
                        emit -> emit.setPrefix("lib/"))))
                .createArchive(archive);

        assertThat(fileNames(archive)).containsExactly("lib/A.class");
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
}
