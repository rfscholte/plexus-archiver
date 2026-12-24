package org.codehaus.plexus.archivers.config;

import java.nio.file.Path;
import java.util.Objects;

final class DefaultArchiveResourceScan implements ResourceScan.ArchiveScan {

    private final Path archive;
    private final ArchiveEntryMatcher matcher;

    DefaultArchiveResourceScan(Path archive) {
        this(archive, entry -> true);
    }

    private DefaultArchiveResourceScan(Path archive, ArchiveEntryMatcher matcher) {
        this.archive = Objects.requireNonNull(archive, "archive");
        this.matcher = Objects.requireNonNull(matcher, "matcher");
    }

    @Override
    public DefaultArchiveResourceScan matching(ArchiveEntryMatcher matcher) {
        return new DefaultArchiveResourceScan(archive, matcher);
    }

    @Override
    public Path archive() {
        return archive;
    }

    @Override
    public ArchiveEntryMatcher matcher() {
        return matcher;
    }
}
