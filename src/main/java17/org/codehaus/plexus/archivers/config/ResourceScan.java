package org.codehaus.plexus.archivers.config;

import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Set;

public sealed interface ResourceScan {

    static DirectoryScan fromDirectory(Path directory, DirectoryScanOption... options) {
        return new DefaultDirectoryResourceScan(directory, options);
    }

    static ArchiveScan fromArchive(Path archive, ArchiveScanOption... options) {
        return new DefaultArchiveResourceScan(archive, options);
    }

    sealed interface DirectoryScan extends ResourceScan permits DefaultDirectoryResourceScan {
        Path directory();

        PathMatcher matcher();

        Set<DirectoryScanOption> options();

        DirectoryScan matching(PathMatcher matcher);
    }

    sealed interface ArchiveScan extends ResourceScan permits DefaultArchiveResourceScan {
        Path archive();

        ArchiveEntryMatcher matcher();

        Set<ArchiveScanOption> options();

        ArchiveScan matching(ArchiveEntryMatcher matcher);
    }
}
