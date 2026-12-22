package org.codehaus.plexus.archivers.config;

import java.util.Objects;

public sealed interface PermissionPolicy
        permits IgnorePermissionPolicy, PermissionPolicy.Umask, PermissionPolicy.EntryModes {

    PermissionPolicy IGNORE = new IgnorePermissionPolicy();

    static PermissionPolicy umask(FilePermissions mask) {
        return new UmaskPermissionPolicy(mask);
    }

    static PermissionPolicy modes(FileMode files, DirectoryMode directories) {
        return new EntryModesPermissionPolicy(files, directories);
    }

    sealed interface Umask extends PermissionPolicy permits UmaskPermissionPolicy {
        FilePermissions mask();
    }

    sealed interface EntryModes extends PermissionPolicy permits EntryModesPermissionPolicy {
        FileMode files();

        DirectoryMode directories();
    }
}

final class IgnorePermissionPolicy implements PermissionPolicy {}

final class UmaskPermissionPolicy implements PermissionPolicy.Umask {
    private final FilePermissions mask;

    UmaskPermissionPolicy(FilePermissions mask) {
        this.mask = Objects.requireNonNull(mask, "mask");
    }

    @Override
    public FilePermissions mask() {
        return mask;
    }
}

final class EntryModesPermissionPolicy implements PermissionPolicy.EntryModes {
    private final FileMode files;
    private final DirectoryMode directories;

    EntryModesPermissionPolicy(FileMode files, DirectoryMode directories) {
        this.files = Objects.requireNonNull(files, "files");
        this.directories = Objects.requireNonNull(directories, "directories");
    }

    @Override
    public FileMode files() {
        return files;
    }

    @Override
    public DirectoryMode directories() {
        return directories;
    }
}
