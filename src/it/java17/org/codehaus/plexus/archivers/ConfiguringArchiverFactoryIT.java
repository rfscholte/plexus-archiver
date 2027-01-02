package org.codehaus.plexus.archivers;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.Comparator;
import java.util.ServiceLoader;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.diags.NoOpArchiver;
import org.codehaus.plexus.archivers.config.ArchiveCreation;
import org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy;
import org.codehaus.plexus.archivers.config.DuplicateHandling;
import org.codehaus.plexus.archivers.config.FilePermissions;
import org.codehaus.plexus.archivers.config.PermissionPolicy;
import org.codehaus.plexus.archivers.config.ResourceScan;
import org.codehaus.plexus.archivers.provider.AbstractArchiverProvider;
import org.codehaus.plexus.archivers.provider.ArchiverProvider;
import org.codehaus.plexus.archivers.provider.ArchiverProviderDescriptor;
import org.codehaus.plexus.archivers.provider.ArchiverProviderDescriptor.TimestampStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@Isolated("changes the default TimeZone")
class ConfiguringArchiverFactoryIT {

    private static final Path MODULE_SOURCE = Path.of("src/test/resources/java-module-descriptor");

    @Test
    void mapsArchiverSettings(@TempDir Path directory) {
        CapturingArchiver archiver = new CapturingArchiver();
        ArchiverConfigurer configurer = ArchiverConfigurer.config(settings -> {
                    settings.setDuplicateHandling(DuplicateHandling.SKIP);
                    settings.setPermissionPolicy(PermissionPolicy.umask(FilePermissions.ofMode(022)));
                })
                .withFinalizer(ArchiverFinalizationPolicy.dotFileDirectory(directory));

        Archiver actual = new ConfiguringArchiverFactory(providerFor(archiver), () -> null)
                .newArchiver(configurer, ArchiveCreation.ALWAYS);

        assertThat(actual).isSameAs(archiver);
        assertThat(archiver.forced).isTrue();
        assertThat(archiver.duplicateBehavior).isEqualTo(Archiver.DUPLICATES_SKIP);
        assertThat(archiver.umask).isEqualTo(022);
        assertThat(archiver.dotFileDirectory).isEqualTo(directory.toFile());
    }

    @Test
    void leavesArchiverDefaultsWhenNothingIsSet() {
        CapturingArchiver archiver = new CapturingArchiver();

        new ConfiguringArchiverFactory(providerFor(archiver), () -> null)
                .newArchiver(ArchiverConfigurer.config(settings -> {}));

        assertThat(archiver.duplicateBehavior).isNull();
        assertThat(archiver.umask).isNull();
        assertThat(archiver.dotFileDirectory).isNull();
    }

    @Test
    void appliesReproducibleDefaultsWhenNotSet() {
        CapturingArchiver archiver = new CapturingArchiver();

        new ConfiguringArchiverFactory(providerFor(archiver), () -> null)
                .newArchiver(ArchiverConfigurer.reproducible(rb -> {}).config(settings -> {}));

        assertThat(Stream.of("b", "a", "B").sorted(archiver.filenameComparator)).containsExactly("B", "a", "b");
        assertThat(archiver.overrideUid).isZero();
        assertThat(archiver.overrideUserName).isEqualTo("root");
        assertThat(archiver.overrideGid).isZero();
        assertThat(archiver.overrideGroupName).isEqualTo("root");
        assertThat(archiver.lastModifiedTime).isNull();
    }

    @Test
    void mapsUmask022PermissionPolicy() {
        CapturingArchiver archiver = new CapturingArchiver();

        new ConfiguringArchiverFactory(providerFor(archiver), () -> null)
                .newArchiver(ArchiverConfigurer.config(
                        settings -> settings.setPermissionPolicy(PermissionPolicy.OWNER_WRITABLE)));

        assertThat(archiver.umask).isEqualTo(0022);
    }

    @ParameterizedTest
    @ValueSource(strings = {"zip", "mjar"})
    void normalizesTimestampIndependentOfTimeZone(String format, @TempDir Path tempDir) throws Exception {
        FileTime timestamp = FileTime.from(Instant.parse("2020-01-01T00:00:00Z"));
        ArchiverConfigurer configurer = ArchiverConfigurer.reproducible(rb -> rb.setOverrideLastModifiedTime(timestamp))
                .config(settings -> settings.addResources(ResourceScan.fromDirectory(MODULE_SOURCE)));

        Path tokyo = createInTimeZone(format, configurer, tempDir.resolve("tokyo." + format), "Asia/Tokyo");
        Path honolulu = createInTimeZone(format, configurer, tempDir.resolve("honolulu." + format), "Pacific/Honolulu");

        assertThat(Files.readAllBytes(tokyo)).isEqualTo(Files.readAllBytes(honolulu));
    }

    private static Path createInTimeZone(String format, ArchiverConfigurer configurer, Path archive, String zoneId)
            throws Exception {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone(zoneId));
            Archiver archiver = new ConfiguringArchiverFactory(provider(format), () -> null).newArchiver(configurer);
            archiver.setDestFile(archive.toFile());
            archiver.createArchive();
            return archive;
        } finally {
            TimeZone.setDefault(original);
        }
    }

    private static ArchiverProvider provider(String name) {
        return ServiceLoader.load(ArchiverProvider.class).stream()
                .map(ServiceLoader.Provider::get)
                .filter(p -> p.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private static ArchiverProvider providerFor(Archiver archiver) {
        return new AbstractArchiverProvider() {
            @Override
            public String getName() {
                return "test";
            }

            @Override
            protected Archiver createArchiver() {
                return archiver;
            }

            @Override
            protected ArchiverProviderDescriptor createDescriptor() {
                return ArchiverProviderDescriptor.builder()
                        .timestampStorage(TimestampStorage.NONE)
                        .build();
            }
        };
    }

    private static final class CapturingArchiver extends NoOpArchiver {

        private Comparator<String> filenameComparator;
        private Integer overrideUid;
        private String overrideUserName;
        private Integer overrideGid;
        private String overrideGroupName;
        private FileTime lastModifiedTime;

        private boolean forced;
        private String duplicateBehavior;
        private Integer umask;
        private File dotFileDirectory;

        @Override
        public void setFilenameComparator(Comparator<String> c) {
            filenameComparator = c;
        }

        @Override
        public void setOverrideUid(int uid) {
            overrideUid = uid;
        }

        @Override
        public void setOverrideUserName(String name) {
            overrideUserName = name;
        }

        @Override
        public void setOverrideGid(int gid) {
            overrideGid = gid;
        }

        @Override
        public void setOverrideGroupName(String name) {
            overrideGroupName = name;
        }

        @Override
        public void setLastModifiedTime(FileTime time) {
            lastModifiedTime = time;
        }

        @Override
        public void configureReproducibleBuild(FileTime time) {
            throw new AssertionError("configureReproducibleBuild must not be used");
        }

        @Override
        public void setForced(boolean forced) {
            this.forced = forced;
        }

        @Override
        public void setDuplicateBehavior(String duplicateBehavior) {
            this.duplicateBehavior = duplicateBehavior;
        }

        @Override
        public void setUmask(int umask) {
            this.umask = umask;
        }

        @Override
        public void setDotFileDirectory(File dotFileDirectory) {
            this.dotFileDirectory = dotFileDirectory;
        }
    }
}
