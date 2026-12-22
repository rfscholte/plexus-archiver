/*
 * Copyright MojoHaus and Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package org.codehaus.plexus.archivers.provider;

import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Comparator;

import org.codehaus.plexus.archiver.ArchivedFileSet;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.FileSet;
import org.codehaus.plexus.archiver.diags.NoOpArchiver;
import org.codehaus.plexus.archivers.config.ArchiveCreation;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration;
import org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy;
import org.codehaus.plexus.archivers.config.CaseSensitivity;
import org.codehaus.plexus.archivers.config.ConfiguringArchiverFactory;
import org.codehaus.plexus.archivers.config.DuplicateHandling;
import org.codehaus.plexus.archivers.config.EmptyDirectoryHandling;
import org.codehaus.plexus.archivers.config.FilePermissions;
import org.codehaus.plexus.archivers.config.NamePatternBuilder;
import org.codehaus.plexus.archivers.config.PermissionPolicy;
import org.codehaus.plexus.archivers.config.ResourceScan;
import org.codehaus.plexus.archivers.config.StandardExcludes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class ArchiverProviderIT {

    @Test
    void configuresNewArchiverWithoutExposingFileSetImplementations(@TempDir Path directory) {
        CapturingArchiver expected = new CapturingArchiver();

        ArchiverConfiguration config = ArchiverConfiguration.config(configurer -> configurer.addResource(
                ResourceScan.fromDirectory(directory)
                        .matching(NamePatternBuilder.includes("**/*.txt")
                                .excludes("**/ignored.txt")
                                .caseSensitive(CaseSensitivity.INSENSITIVE)
                                .standardExcludes(StandardExcludes.NONE)
                                .toMatcher()),
                emit -> {
                    emit.setPrefix("content/");
                    emit.setEmptyDirectoryHandling(EmptyDirectoryHandling.EXCLUDE);
                }));

        Archiver actual = new ConfiguringArchiverFactory(providerFor(expected), () -> null).newArchiver(config);

        assertThat(actual).isSameAs(expected);

        assertThat(expected.fileSet.getDirectory()).as("getDirectory").isEqualTo(directory.toFile());
        // scan
        //		assertThat(expected.fileSet.getIncludes()).as("getIncludes").containsExactly("**/*.txt");
        //		assertThat(expected.fileSet.getExcludes()).as("getExcludes").containsExactly("**/ignored.txt");
        //		assertThat(expected.fileSet.isCaseSensitive()).as("isCaseSensitive").isFalse();
        //		assertThat(expected.fileSet.isUsingDefaultExcludes()).as("isUsingDefaultExcludes").isFalse();
        // emit
        assertThat(expected.fileSet.getPrefix()).as("getPrefix").isEqualTo("content/");
        assertThat(expected.fileSet.isIncludingEmptyDirectories())
                .as("isIncludingEmptyDirectories")
                .isFalse();
    }

    @Test
    void configuresArchivedFileSet(@TempDir Path directory) {
        Path archive = directory.resolve("dependency.jar");
        CapturingArchiver expected = new CapturingArchiver();

        ArchiverConfiguration config = ArchiverConfiguration.config(configurer -> configurer.addResource(
                ResourceScan.fromArchive(archive)
                        .matching(NamePatternBuilder.includes("**/*.class")
                                .excludes("module-info.class")
                                .caseSensitive(CaseSensitivity.PLATFORM_DEFAULT)
                                .standardExcludes(StandardExcludes.NONE)
                                .toMatcher()),
                emit -> {
                    emit.setPrefix("lib/");
                    emit.setEmptyDirectoryHandling(EmptyDirectoryHandling.EXCLUDE);
                }));

        Archiver actual = new ConfiguringArchiverFactory(providerFor(expected), () -> null).newArchiver(config);

        assertThat(expected.archivedFileSet.getArchive()).as("getArchive").isEqualTo(archive.toFile());
        // scan
        //		assertThat(expected.archivedFileSet.getIncludes()).as("getIncludes").containsExactly("**/*.class");
        //		assertThat(expected.archivedFileSet.getExcludes()).as("getExcludes").containsExactly("module-info.class");
        //		assertThat(expected.archivedFileSet.isCaseSensitive()).as("isCaseSensitive")
        //				.isEqualTo(CaseSensitivities.resolve(CaseSensitivity.PLATFORM_DEFAULT));
        //		assertThat(expected.archivedFileSet.isUsingDefaultExcludes()).as("isUsingDefaultExcludes").isFalse();
        // emit
        assertThat(expected.archivedFileSet.getPrefix()).as("getPrefix").isEqualTo("lib/");
        assertThat(expected.archivedFileSet.isIncludingEmptyDirectories())
                .as("isIncludingEmptyDirectories")
                .isFalse();
    }

    @Test
    void exposesEveryArchiverSetterWithOneArgument(@TempDir Path directory) {
        CapturingArchiver expected = new CapturingArchiver();
        FileTime timestamp = FileTime.fromMillis(1);

        ArchiverConfiguration config = ArchiverConfiguration.reproducible(c -> {
                    c.setOverrideLastModifiedTime(timestamp);
                    c.setOverrideUid(1000);
                    c.setOverrideUserName("user");
                    c.setOverrideGid(1000);
                    c.setOverrideGroupName("group");
                    c.setFilenameComparator(Comparator.naturalOrder());
                })
                .config(settings -> {
                    settings.setEmptyDirectoryHandling(EmptyDirectoryHandling.EXCLUDE);
                    settings.setArchiveCreation(ArchiveCreation.WHEN_NEEDED);
                    settings.setDuplicateHandling(DuplicateHandling.FAIL);
                    settings.setPermissionPolicy(PermissionPolicy.umask(FilePermissions.parse("----w--w-")));
                })
                .withFinalizer(ArchiverFinalizationPolicy.dotFileDirectory(directory));

        Archiver actual = new ConfiguringArchiverFactory(providerFor(expected), () -> null).newArchiver(config);

        assertThat(actual).isSameAs(expected);
        assertThat(expected.includeEmptyDirectories).isFalse();
        assertThat(expected.forced).isFalse();
        assertThat(expected.duplicateBehavior).isEqualTo(Archiver.DUPLICATES_FAIL);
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
        private FileSet fileSet;
        private ArchivedFileSet archivedFileSet;
        private boolean includeEmptyDirectories;
        private boolean forced;
        private String duplicateBehavior;

        @Override
        public void addFileSet(FileSet fileSet) {
            this.fileSet = fileSet;
        }

        @Override
        public void addArchivedFileSet(ArchivedFileSet archivedFileSet) {
            this.archivedFileSet = archivedFileSet;
        }

        @Override
        public void setIncludeEmptyDirs(boolean includeEmptyDirectories) {
            this.includeEmptyDirectories = includeEmptyDirectories;
        }

        @Override
        public void setForced(boolean forced) {
            this.forced = forced;
        }

        @Override
        public void setDuplicateBehavior(String duplicateBehavior) {
            this.duplicateBehavior = duplicateBehavior;
        }
    }
}
