package org.codehaus.plexus.archivers.config;

import java.util.Objects;

/**
 * Specifies how permissions are selected for emitted archive entries.
 *
 * @since 5.0.0
 */
public sealed interface FileMode permits InheritedFileMode, FileMode.OverrideMode, FileMode.FallbackMode {

    static FileMode INHERIT = new InheritedFileMode();

    static FileMode override(FilePermissions permissions) {
        return new OverrideFileMode(permissions);
    }

    static FileMode fallback(FilePermissions permissions) {
        return new FallbackFileMode(permissions);
    }

    sealed interface OverrideMode extends FileMode permits OverrideFileMode {
        FilePermissions permissions();
    }

    sealed interface FallbackMode extends FileMode permits FallbackFileMode {
        FilePermissions permissions();
    }
}

record InheritedFileMode() implements FileMode {}

record OverrideFileMode(FilePermissions permissions) implements FileMode.OverrideMode {
    OverrideFileMode {
        Objects.requireNonNull(permissions, "permissions");
    }
}

record FallbackFileMode(FilePermissions permissions) implements FileMode.FallbackMode {
    FallbackFileMode {
        Objects.requireNonNull(permissions, "permissions");
    }
}
