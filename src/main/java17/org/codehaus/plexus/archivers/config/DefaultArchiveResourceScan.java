package org.codehaus.plexus.archivers.config;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Set;

final class DefaultArchiveResourceScan implements ResourceScan.ArchiveScan {

    private final Path archive;
    private final ArchiveEntryMatcher matcher;
    private final Set<ArchiveScanOption> options;

    DefaultArchiveResourceScan(Path archive, ArchiveScanOption... options) {
        this(archive, entry -> true, Set.of(Objects.requireNonNull(options, "options")));
    }

    private DefaultArchiveResourceScan(Path archive, ArchiveEntryMatcher matcher, Set<ArchiveScanOption> options) {
        this.archive = Objects.requireNonNull(archive, "archive");
        this.matcher = Objects.requireNonNull(matcher, "matcher");
        this.options = options;
    }

    @Override
    public DefaultArchiveResourceScan matching(ArchiveEntryMatcher matcher) {
        return new DefaultArchiveResourceScan(archive, matcher, options);
    }

    @Override
    public Path archive() {
        return archive;
    }

    @Override
    public ArchiveEntryMatcher matcher() {
        return matcher;
    }

    @Override
    public Set<ArchiveScanOption> options() {
        return options;
    }
}
