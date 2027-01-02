package org.codehaus.plexus.archivers.config;

import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Objects;
import java.util.Set;

final class DefaultDirectoryResourceScan implements ResourceScan.DirectoryScan {

    private final Path directory;
    private final PathMatcher matcher;
    private final Set<DirectoryScanOption> options;

    DefaultDirectoryResourceScan(Path directory, DirectoryScanOption... options) {
        this(directory, path -> true, Set.of(Objects.requireNonNull(options, "options")));
    }

    private DefaultDirectoryResourceScan(Path directory, PathMatcher matcher, Set<DirectoryScanOption> options) {
        this.directory = Objects.requireNonNull(directory, "directory");
        this.matcher = Objects.requireNonNull(matcher, "matcher");
        this.options = options;
    }

    @Override
    public DefaultDirectoryResourceScan matching(PathMatcher matcher) {
        return new DefaultDirectoryResourceScan(directory, matcher, options);
    }

    @Override
    public Path directory() {
        return directory;
    }

    @Override
    public PathMatcher matcher() {
        return matcher;
    }

    @Override
    public Set<DirectoryScanOption> options() {
        return options;
    }
}
