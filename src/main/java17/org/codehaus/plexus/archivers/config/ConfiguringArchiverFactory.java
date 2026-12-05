package org.codehaus.plexus.archivers.config;

import java.nio.file.attribute.PosixFilePermission;
import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archiver.AbstractArchiver;
import org.codehaus.plexus.archiver.ArchivedFileSet;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.BaseFileSet;
import org.codehaus.plexus.archiver.FileSet;
import org.codehaus.plexus.archiver.manager.ResourceCollectionRegistry;
import org.codehaus.plexus.archivers.provider.ArchiverProvider;

public final class ConfiguringArchiverFactory {

    private final ArchiverProvider provider;
    private final ResourceCollectionRegistry registry;

    public ConfiguringArchiverFactory(ArchiverProvider provider, ResourceCollectionRegistry registry) {
        this.provider = Objects.requireNonNull(provider, "provider");
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    public Archiver newArchiver(ArchiverConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration");
        if (!(configuration instanceof DefaultArchiverConfiguration config)) {
            throw new IncompatibleClassChangeError("Unsupported ArchiverConfiguration implementation: "
                    + configuration.getClass().getName());
        }
        Archiver archiver = provider.newArchiver();
        if (archiver instanceof AbstractArchiver abstractArchiver) {
            abstractArchiver.setResourceCollectionRegistry(registry);
        }

        if (config.reproducibleBuildSettings() != null) {
            reproducible(archiver).accept(config.reproducibleBuildSettings());
        }

        DefaultArchiverSettings settings = config.archiverSettings();
        if (settings.emptyDirectoryHandling() != null) {
            archiver.setIncludeEmptyDirs(settings.emptyDirectoryHandling() == EmptyDirectoryHandling.INCLUDE);
        }
        if (settings.archiveCreation() != null) {
            archiver.setForced(settings.archiveCreation() == ArchiveCreation.ALWAYS);
        }
        if (settings.duplicateHandling() != null) {
            archiver.setDuplicateBehavior(toDuplicateBehavior(settings.duplicateHandling()));
        }
        if (settings.permissionPolicy() != null) {
            permissions(archiver).accept(settings.permissionPolicy());
        }
        settings.fileSets().forEach(fileSets(archiver));

        config.finalizationPolicies().forEach(finalizer(archiver));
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
            if (policy instanceof IgnorePermissionPolicy) {
                archiver.setIgnorePermissions(true);
                archiver.setUmask(-1);
            } else if (policy instanceof UmaskPermissionPolicy umask) {
                archiver.setUmask(toMode(umask.mask()));
            } else if (policy instanceof EntryModesPermissionPolicy entryModes) {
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
            if (mode instanceof OverrideFileMode m) {
                archiver.setFileMode(toMode(m.permissions()));
            } else if (mode instanceof FallbackFileMode m) {
                archiver.setDefaultFileMode(toMode(m.permissions()));
            } else if (!(mode instanceof InheritedFileMode)) {
                throw new IncompatibleClassChangeError("Unsupported FileMode implementation: "
                        + mode.getClass().getName());
            }
        };
    }

    private static Consumer<DirectoryMode> directoryMode(Archiver archiver) {
        return mode -> {
            if (mode instanceof OverrideDirectoryMode m) {
                archiver.setDirectoryMode(toMode(m.permissions()));
            } else if (mode instanceof FallbackDirectoryMode m) {
                archiver.setDefaultDirectoryMode(toMode(m.permissions()));
            } else if (!(mode instanceof InheritedDirectoryMode)) {
                throw new IncompatibleClassChangeError("Unsupported DirectoryMode implementation: "
                        + mode.getClass().getName());
            }
        };
    }

    private static Consumer<BaseFileSet> fileSets(Archiver archiver) {
        return fileSet -> {
            if (fileSet instanceof FileSet s) {
                archiver.addFileSet(s);
            } else if (fileSet instanceof ArchivedFileSet s) {
                archiver.addArchivedFileSet(s);
            } else {
                throw new IncompatibleClassChangeError("Unsupported BaseFileSet implementation: "
                        + fileSet.getClass().getName());
            }
        };
    }

    private static Consumer<ArchiverFinalizationPolicy> finalizer(Archiver archiver) {
        return policy -> {
            if (policy instanceof DotFileDirectoryFinalizationPolicy dot) {
                archiver.setDotFileDirectory(dot.directory().toFile());
            } else {
                throw new IncompatibleClassChangeError("Unsupported ArchiverFinalizationPolicy implementation: "
                        + policy.getClass().getName());
            }
        };
    }

    private static int toMode(FilePermissions filePermissions) {
        if (filePermissions instanceof PosixPermissions permissions) {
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
        if (filePermissions instanceof ModePermissions permissions) {
            return permissions.mode();
        }
        throw new IncompatibleClassChangeError("Unsupported FilePermissions implementation: "
                + filePermissions.getClass().getName());
    }
}
