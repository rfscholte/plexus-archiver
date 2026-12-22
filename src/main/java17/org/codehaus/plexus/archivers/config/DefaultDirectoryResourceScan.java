package org.codehaus.plexus.archivers.config;

import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Objects;

final class DefaultDirectoryResourceScan implements ResourceScan.DirectoryScan {

    private final Path directory;
    private final PathMatcher matcher;
    ;

    DefaultDirectoryResourceScan(Path directory) {
        this(directory, path -> true);
    }

    private DefaultDirectoryResourceScan(Path directory, PathMatcher matcher) {
        this.directory = Objects.requireNonNull(directory, "directory");
        this.matcher = Objects.requireNonNull(matcher, "matcher");
    }

    @Override
    public DefaultDirectoryResourceScan matching(PathMatcher matcher) {
        return new DefaultDirectoryResourceScan(directory, matcher);
    }

    @Override
    public Path directory() {
        return directory;
    }

    @Override
    public PathMatcher matcher() {
        return matcher;
    }
}
