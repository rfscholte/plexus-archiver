package org.codehaus.plexus.archivers;

import java.io.File;
import java.nio.file.Path;

import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.diags.NoOpArchiver;
import org.codehaus.plexus.archivers.config.ArchiveCreation;
import org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy;
import org.codehaus.plexus.archivers.config.DuplicateHandling;
import org.codehaus.plexus.archivers.config.EmptyDirectoryHandling;
import org.codehaus.plexus.archivers.config.FilePermissions;
import org.codehaus.plexus.archivers.config.PermissionPolicy;
import org.codehaus.plexus.archivers.provider.AbstractArchiverProvider;
import org.codehaus.plexus.archivers.provider.ArchiverProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class ConfiguringArchiverFactoryIT {

    @Test
    void mapsArchiverSettings(@TempDir Path directory) {
        CapturingArchiver archiver = new CapturingArchiver();
        ArchiverConfigurer configurer = ArchiverConfigurer.config(settings -> {
                    settings.setEmptyDirectoryHandling(EmptyDirectoryHandling.EXCLUDE);
                    settings.setArchiveCreation(ArchiveCreation.ALWAYS);
                    settings.setDuplicateHandling(DuplicateHandling.SKIP);
                    settings.setPermissionPolicy(PermissionPolicy.umask(FilePermissions.ofMode(022)));
                })
                .withFinalizer(ArchiverFinalizationPolicy.dotFileDirectory(directory));

        Archiver actual = new ConfiguringArchiverFactory(providerFor(archiver), () -> null).newArchiver(configurer);

        assertThat(actual).isSameAs(archiver);
        assertThat(archiver.includeEmptyDirs).isFalse();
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
        };
    }

    private static final class CapturingArchiver extends NoOpArchiver {
        private boolean includeEmptyDirs = true;
        private boolean forced;
        private String duplicateBehavior;
        private Integer umask;
        private File dotFileDirectory;

        @Override
        public void setIncludeEmptyDirs(boolean includeEmptyDirs) {
            this.includeEmptyDirs = includeEmptyDirs;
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
