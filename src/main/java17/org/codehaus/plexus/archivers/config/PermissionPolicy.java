package org.codehaus.plexus.archivers.config;

import java.util.Objects;

public sealed interface PermissionPolicy
        permits IgnorePermissionPolicy, PermissionPolicy.Umask, PermissionPolicy.EntryModes {

    PermissionPolicy IGNORE = new IgnorePermissionPolicy();

    /**
     * Only the owner can write; group and others keep read and execute permissions.
     * Equivalent to umask {@code 022}: files become {@code rw-r--r--}, directories {@code rwxr-xr-x}.
     *
     * <p>Recommended for both reproducible and non-reproducible archives. The resulting permissions don't depend
     * on the umask of the build machine, and extracted files aren't writable by other users.</p>
     *
     * <p>Not applied automatically; set it with
     * {@link org.codehaus.plexus.archivers.settings.ArchiverSettings#setPermissionPolicy(PermissionPolicy)}.</p>
     */
    PermissionPolicy OWNER_WRITABLE = umask(FilePermissions.ofMode(0022));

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
