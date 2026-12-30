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
package org.codehaus.plexus.archivers;

import java.nio.file.attribute.PosixFilePermission;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.codehaus.plexus.archiver.AbstractArchiver;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.manager.ResourceCollectionRegistry;
import org.codehaus.plexus.archiver.util.AbstractFileSet;
import org.codehaus.plexus.archiver.util.DefaultArchivedFileSet;
import org.codehaus.plexus.archiver.util.DefaultFileSet;
import org.codehaus.plexus.archivers.DefaultArchiverSettings.Resource;
import org.codehaus.plexus.archivers.config.ArchiveCreation;
import org.codehaus.plexus.archivers.config.ArchiveEntryMatcher;
import org.codehaus.plexus.archivers.config.ArchiveScanOption;
import org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy;
import org.codehaus.plexus.archivers.config.CreateOption;
import org.codehaus.plexus.archivers.config.DirectoryMode;
import org.codehaus.plexus.archivers.config.DirectoryScanOption;
import org.codehaus.plexus.archivers.config.DuplicateHandling;
import org.codehaus.plexus.archivers.config.EmptyDirectoryHandling;
import org.codehaus.plexus.archivers.config.FileMode;
import org.codehaus.plexus.archivers.config.FilePermissions;
import org.codehaus.plexus.archivers.config.PermissionPolicy;
import org.codehaus.plexus.archivers.config.ResourceScan;
import org.codehaus.plexus.archivers.config.SymbolicLinkHandling;
import org.codehaus.plexus.archivers.provider.ArchiverProvider;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

final class ConfiguringArchiverFactory {

    private final ArchiverProvider provider;
    private final Supplier<ResourceCollectionRegistry> registry;

    ConfiguringArchiverFactory(ArchiverProvider provider, Supplier<ResourceCollectionRegistry> registry) {
        this.provider = Objects.requireNonNull(provider, "provider");
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    Archiver newArchiver(ArchiverConfigurer configurer, CreateOption... options) {
        Objects.requireNonNull(configurer, "configurer");
        Objects.requireNonNull(options, "options");

        if (!(configurer instanceof DefaultArchiverConfigurer config)) {
            throw new IncompatibleClassChangeError("Unsupported ArchiverConfiguration implementation: "
                    + configurer.getClass().getName());
        }
        Archiver archiver = provider.newArchiver();
        if (config.reproducibleBuildSettings() != null) {
            reproducible(archiver).accept(config.reproducibleBuildSettings());
        }

        DefaultArchiverSettings settings = config.archiverSettings();
        if (settings.emptyDirectoryHandling() != null) {
            archiver.setIncludeEmptyDirs(settings.emptyDirectoryHandling() == EmptyDirectoryHandling.INCLUDE);
        }
        if (settings.duplicateHandling() != null) {
            archiver.setDuplicateBehavior(toDuplicateBehavior(settings.duplicateHandling()));
        }
        if (settings.permissionPolicy() != null) {
            permissions(archiver).accept(settings.permissionPolicy());
        }
        for (Resource resource : settings.resources()) {
            addResource(archiver, resource);
        }

        config.finalizationPolicies().forEach(finalizer(archiver));

        for (CreateOption option : options) {
            createOption(archiver).accept(Objects.requireNonNull(option, "option"));
        }
        return archiver;
    }

    private static Consumer<DefaultReproducibleBuildSettings> reproducible(Archiver archiver) {
        return settings -> {
            if (settings.filenameComparator() != null) {
                archiver.setFilenameComparator(settings.filenameComparator());
            }
            if (settings.overrideGid() != null) {
                archiver.setOverrideGid(settings.overrideGid());
            }
            if (settings.overrideGroupName() != null) {
                archiver.setOverrideGroupName(settings.overrideGroupName());
            }
            if (settings.overrideLastModifiedTime() != null) {
                archiver.configureReproducibleBuild(settings.overrideLastModifiedTime());
            }
            if (settings.overrideUid() != null) {
                archiver.setOverrideUid(settings.overrideUid());
            }
            if (settings.overrideUserName() != null) {
                archiver.setOverrideUserName(settings.overrideUserName());
            }
        };
    }

    private static String toDuplicateBehavior(DuplicateHandling handling) {
        if (handling == DuplicateHandling.ADD) {
            return Archiver.DUPLICATES_ADD;
        }
        if (handling == DuplicateHandling.PRESERVE) {
            return Archiver.DUPLICATES_PRESERVE;
        }
        if (handling == DuplicateHandling.SKIP) {
            return Archiver.DUPLICATES_SKIP;
        }
        return Archiver.DUPLICATES_FAIL;
    }

    private static Consumer<PermissionPolicy> permissions(Archiver archiver) {
        return policy -> {
            if (policy == PermissionPolicy.IGNORE) {
                archiver.setIgnorePermissions(true);
                archiver.setUmask(-1);
            } else if (policy instanceof PermissionPolicy.Umask umask) {
                archiver.setUmask(toMode(umask.mask()));
            } else if (policy instanceof PermissionPolicy.EntryModes entryModes) {
                archiver.setUmask(-1);
                fileMode(archiver).accept(entryModes.files());
                directoryMode(archiver).accept(entryModes.directories());
            } else {
                throw new IncompatibleClassChangeError("Unsupported PermissionPolicy implementation: "
                        + policy.getClass().getName());
            }
        };
    }

    private static Consumer<FileMode> fileMode(Archiver archiver) {
        return mode -> {
            if (mode instanceof FileMode.OverrideMode m) {
                archiver.setFileMode(toMode(m.permissions()));
            } else if (mode instanceof FileMode.FallbackMode m) {
                archiver.setDefaultFileMode(toMode(m.permissions()));
            } else if (mode != FileMode.INHERIT) {
                throw new IncompatibleClassChangeError("Unsupported FileMode implementation: "
                        + mode.getClass().getName());
            }
        };
    }

    private static Consumer<DirectoryMode> directoryMode(Archiver archiver) {
        return mode -> {
            if (mode instanceof DirectoryMode.OverrideMode m) {
                archiver.setDirectoryMode(toMode(m.permissions()));
            } else if (mode instanceof DirectoryMode.FallbackMode m) {
                archiver.setDefaultDirectoryMode(toMode(m.permissions()));
            } else if (mode != DirectoryMode.INHERIT) {
                throw new IncompatibleClassChangeError("Unsupported DirectoryMode implementation: "
                        + mode.getClass().getName());
            }
        };
    }

    private void addResource(Archiver archiver, DefaultArchiverSettings.Resource resource) {
        if (resource.scan() instanceof ResourceScan.DirectoryScan scan) {
            DefaultFileSet fileSet = new DefaultFileSet(scan.directory().toFile());
            fileSet.setFileSelectors(new FileSelector[] {FileSelectors.from(scan.directory(), scan.matcher())});
            emit(fileSet, resource.emit());
            scan.options().forEach(directoryScanOption(fileSet));
            archiver.addFileSet(fileSet);
        } else if (resource.scan() instanceof ResourceScan.ArchiveScan scan) {
            DefaultArchivedFileSet fileSet =
                    new DefaultArchivedFileSet(scan.archive().toFile());
            // Exclusions are evaluated by the matcher, including any standard exclusions.
            // Disable legacy exclusions so they cannot override the matcher's result.
            fileSet.usingDefaultExcludes(false);
            ArchiveEntryMatcher matcher = scan.matcher();
            fileSet.setFileSelectors(
                    new FileSelector[] {fileInfo -> matcher.matches(new FileInfoArchiveEntry(fileInfo))});
            emit(fileSet, resource.emit());
            scan.options().forEach(archiveScanOption(fileSet));
            if (archiver instanceof AbstractArchiver abstractArchiver) {
                abstractArchiver.setResourceCollectionRegistry(registry.get());
            }
            archiver.addArchivedFileSet(fileSet);
        } else {
            throw new IncompatibleClassChangeError("Unsupported ResourceScan implementation: "
                    + resource.scan().getClass().getName());
        }
    }

    private static void emit(AbstractFileSet<?> fileSet, DefaultResourceEmitSettings emit) {
        if (emit.prefix() != null) {
            fileSet.setPrefix(emit.prefix());
        }
        if (emit.fileMappers() != null) {
            fileSet.setFileMappers(emit.fileMappers());
        }
        if (emit.streamTransformer() != null) {
            fileSet.setStreamTransformer(emit.streamTransformer());
        }
    }

    private static Consumer<DirectoryScanOption> directoryScanOption(DefaultFileSet fileSet) {
        return option -> {
            if (option instanceof EmptyDirectoryHandling handling) {
                fileSet.setIncludingEmptyDirectories(handling == EmptyDirectoryHandling.INCLUDE);
            } else if (option instanceof SymbolicLinkHandling handling) {
                fileSet.setFollowingSymLinks(handling == SymbolicLinkHandling.FOLLOW);
            } else {
                throw new IncompatibleClassChangeError("Unsupported DirectoryScanOption implementation: "
                        + option.getClass().getName());
            }
        };
    }

    private static Consumer<ArchiveScanOption> archiveScanOption(DefaultArchivedFileSet fileSet) {
        return option -> {
            if (option instanceof EmptyDirectoryHandling handling) {
                fileSet.setIncludingEmptyDirectories(handling == EmptyDirectoryHandling.INCLUDE);
            } else {
                throw new IncompatibleClassChangeError("Unsupported ArchiveScanOption implementation: "
                        + option.getClass().getName());
            }
        };
    }

    private static Consumer<ArchiverFinalizationPolicy> finalizer(Archiver archiver) {
        return policy -> {
            if (policy instanceof ArchiverFinalizationPolicy.DotFileDirectory dot) {
                archiver.setDotFileDirectory(dot.directory().toFile());
            } else {
                throw new IncompatibleClassChangeError("Unsupported ArchiverFinalizationPolicy implementation: "
                        + policy.getClass().getName());
            }
        };
    }

    private static int toMode(FilePermissions filePermissions) {
        if (filePermissions instanceof FilePermissions.Posix permissions) {
            int mode = 0;
            for (PosixFilePermission permission : permissions.permissions()) {
                mode |= switch (permission) {
                    case OWNER_READ -> 0400;
                    case OWNER_WRITE -> 0200;
                    case OWNER_EXECUTE -> 0100;
                    case GROUP_READ -> 0040;
                    case GROUP_WRITE -> 0020;
                    case GROUP_EXECUTE -> 0010;
                    case OTHERS_READ -> 0004;
                    case OTHERS_WRITE -> 0002;
                    case OTHERS_EXECUTE -> 0001;
                };
            }
            return mode;
        }
        if (filePermissions instanceof FilePermissions.Mode permissions) {
            return permissions.mode();
        }
        throw new IncompatibleClassChangeError("Unsupported FilePermissions implementation: "
                + filePermissions.getClass().getName());
    }

    private static Consumer<CreateOption> createOption(Archiver archiver) {
        return option -> {
            if (option instanceof ArchiveCreation creation) {
                archiver.setForced(creation == ArchiveCreation.ALWAYS);
            } else {
                throw new IncompatibleClassChangeError("Unsupported CreateOption implementation: "
                        + option.getClass().getName());
            }
        };
    }
}
