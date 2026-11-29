package org.codehaus.plexus.archivers.config;

import org.codehaus.plexus.archiver.UnArchiver;

@FunctionalInterface
public interface UnArchiverApplier {
    void apply(UnArchiver archiver);
}

