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

import java.io.File;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Objects;
import java.util.TimeZone;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.codehaus.plexus.archiver.AbstractArchiver;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.ArchiverException;
import org.codehaus.plexus.archiver.manager.NoSuchArchiverException;
import org.codehaus.plexus.archiver.manager.ResourceCollectionRegistry;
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
import org.codehaus.plexus.archivers.provider.ArchiverProviderDescriptor.TimestampStorage;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;
import org.codehaus.plexus.components.io.resources.AbstractPlexusIoResourceCollection;
import org.codehaus.plexus.components.io.resources.PlexusIoArchivedResourceCollection;
import org.codehaus.plexus.components.io.resources.PlexusIoFileResourceCollection;
import org.codehaus.plexus.components.io.resources.PlexusIoResourceCollection;
import org.codehaus.plexus.components.io.resources.proxy.PlexusIoProxyResourceCollection;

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

        DefaultReproducibleBuildSettings reproducibleSettings = config.reproducibleBuildSettings();
        if (reproducibleSettings != null) {
            reproducible(archiver, provider.descriptor().timestampStorage()).accept(reproducibleSettings);
        }

        DefaultArchiverSettings settings = config.archiverSettings();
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

    /**
     * Applies the reproducible build settings to the archiver. Each adjusted setting is used as-is; every other
     * setting gets its value from {@link ReproducibleBuildDefaults}.
     * The last-modified time is the exception: it has no default and is only applied when set, normalized according
     * to the provider's {@link TimestampStorage}.
     */
    private static Consumer<DefaultReproducibleBuildSettings> reproducible(
            Archiver archiver, TimestampStorage timestampStorage) {
        return settings -> {
            if (settings.overrideLastModifiedTime() != null) {
                archiver.setLastModifiedTime(normalize(timestampStorage, settings.overrideLastModifiedTime()));
            }
            archiver.setFilenameComparator(Objects.requireNonNullElse(
                    settings.filenameComparator(), ReproducibleBuildDefaults.FILENAME_COMPARATOR));
            archiver.setOverrideUid(Objects.requireNonNullElse(settings.overrideUid(), ReproducibleBuildDefaults.UID));
            archiver.setOverrideUserName(
                    Objects.requireNonNullElse(settings.overrideUserName(), ReproducibleBuildDefaults.USER_NAME));
            archiver.setOverrideGid(Objects.requireNonNullElse(settings.overrideGid(), ReproducibleBuildDefaults.GID));
            archiver.setOverrideGroupName(
                    Objects.requireNonNullElse(settings.overrideGroupName(), ReproducibleBuildDefaults.GROUP_NAME));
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

    private void addResource(Archiver archiver, Resource resource) {
        PlexusIoResourceCollection collection;
        if (resource.scan() instanceof ResourceScan.DirectoryScan scan) {
            collection = directoryCollection(archiver, scan);
        } else if (resource.scan() instanceof ResourceScan.ArchiveScan scan) {
            collection = archiveCollection(archiver, scan);
        } else {
            throw new IncompatibleClassChangeError("Unsupported ResourceScan implementation: "
                    + resource.scan().getClass().getName());
        }
        archiver.addResources(
                resource.transformers().isEmpty()
                        ? collection
                        : new TransformingResourceCollection(collection, resource.transformers()));
    }

    // Mirrors AbstractArchiver.addFileSet(FileSet)
    private static PlexusIoResourceCollection directoryCollection(Archiver archiver, ResourceScan.DirectoryScan scan) {
        File directory = scan.directory().toFile();
        if (!directory.isDirectory()) {
            throw new ArchiverException(directory.getAbsolutePath() + " isn't a directory.");
        }
        PlexusIoFileResourceCollection collection = new PlexusIoFileResourceCollection();
        collection.setBaseDir(directory);
        // DefaultFileSet does not follow symbolic links by default, the collection does
        collection.setFollowingSymLinks(false);
        collection.setFileSelectors(new FileSelector[] {FileSelectors.from(scan.directory(), scan.matcher())});
        if (archiver instanceof AbstractArchiver abstractArchiver) {
            collection.setFilenameComparator(abstractArchiver.getFilenameComparator());
        }
        if (archiver.getOverrideDirectoryMode() > -1
                || archiver.getOverrideFileMode() > -1
                || archiver.getOverrideUid() > -1
                || archiver.getOverrideGid() > -1
                || archiver.getOverrideUserName() != null
                || archiver.getOverrideGroupName() != null) {
            collection.setOverrideAttributes(
                    archiver.getOverrideUid(),
                    archiver.getOverrideUserName(),
                    archiver.getOverrideGid(),
                    archiver.getOverrideGroupName(),
                    archiver.getOverrideFileMode(),
                    archiver.getOverrideDirectoryMode());
        }
        if (archiver.getDefaultDirectoryMode() > -1 || archiver.getDefaultFileMode() > -1) {
            collection.setDefaultAttributes(
                    -1, null, -1, null, archiver.getDefaultFileMode(), archiver.getDefaultDirectoryMode());
        }
        scan.options().forEach(directoryScanOption(collection));
        return collection;
    }

    // Mirrors AbstractArchiver.asResourceCollection(ArchivedFileSet, Charset)
    private PlexusIoResourceCollection archiveCollection(Archiver archiver, ResourceScan.ArchiveScan scan) {
        File archive = scan.archive().toFile();
        PlexusIoResourceCollection resources;
        try {
            resources = registry.get().getResourceCollection(archive);
        } catch (NoSuchArchiverException e) {
            throw new ArchiverException(
                    "Error adding archived file-set. PlexusIoResourceCollection not found for: " + archive, e);
        }
        if (!(resources instanceof PlexusIoArchivedResourceCollection archived)) {
            throw new ArchiverException("Expected " + PlexusIoArchivedResourceCollection.class.getName() + ", got "
                    + resources.getClass().getName());
        }
        archived.setFile(archive);

        PlexusIoProxyResourceCollection proxy = new PlexusIoProxyResourceCollection(resources);
        // Exclusions are evaluated by the matcher, including any standard exclusions.
        // Disable legacy exclusions so they cannot override the matcher's result.
        proxy.setUsingDefaultExcludes(false);
        ArchiveEntryMatcher matcher = scan.matcher();
        proxy.setFileSelectors(new FileSelector[] {fileInfo -> matcher.matches(new FileInfoArchiveEntry(fileInfo))});
        if (archiver.getOverrideDirectoryMode() > -1 || archiver.getOverrideFileMode() > -1) {
            proxy.setOverrideAttributes(
                    -1, null, -1, null, archiver.getOverrideFileMode(), archiver.getOverrideDirectoryMode());
        }
        if (archiver.getDefaultDirectoryMode() > -1 || archiver.getDefaultFileMode() > -1) {
            proxy.setDefaultAttributes(
                    -1, null, -1, null, archiver.getDefaultFileMode(), archiver.getDefaultDirectoryMode());
        }
        scan.options().forEach(archiveScanOption(proxy));
        return proxy;
    }

    private static Consumer<DirectoryScanOption> directoryScanOption(PlexusIoFileResourceCollection collection) {
        return option -> {
            if (option instanceof EmptyDirectoryHandling handling) {
                collection.setIncludingEmptyDirectories(handling == EmptyDirectoryHandling.INCLUDE);
            } else if (option instanceof SymbolicLinkHandling handling) {
                collection.setFollowingSymLinks(handling == SymbolicLinkHandling.FOLLOW);
            } else {
                throw new IncompatibleClassChangeError("Unsupported DirectoryScanOption implementation: "
                        + option.getClass().getName());
            }
        };
    }

    private static Consumer<ArchiveScanOption> archiveScanOption(AbstractPlexusIoResourceCollection collection) {
        return option -> {
            if (option instanceof EmptyDirectoryHandling handling) {
                collection.setIncludingEmptyDirectories(handling == EmptyDirectoryHandling.INCLUDE);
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

    private static FileTime normalize(TimestampStorage storage, FileTime time) {
        if (storage == TimestampStorage.LOCAL_TIME) {
            return FileTime.fromMillis(dosToJavaTime(time.toMillis()));
        }
        if (storage == TimestampStorage.UTC
                || storage == TimestampStorage.FILE_SYSTEM
                || storage == TimestampStorage.NONE) {
            return time;
        }
        throw new IncompatibleClassChangeError("Unsupported TimestampStorage implementation: "
                + storage.getClass().getName());
    }

    // Mirrors AbstractZipArchiver.normalizeLastModifiedTime: zip stores local wall-clock time,
    // so the default time zone offset is reverted to make entry times reproducible.
    private static long dosToJavaTime(long dosTime) {
        long time = Math.max(dosTime, MIN_DOS_JAVA_TIME);
        return time - TimeZone.getDefault().getOffset(time);
    }

    // minimum DOS time that gives a positive Java time in every time zone (largest offset is UTC+14)
    private static final long MIN_DOS_JAVA_TIME = 1000L * 14 * 3600;
}
