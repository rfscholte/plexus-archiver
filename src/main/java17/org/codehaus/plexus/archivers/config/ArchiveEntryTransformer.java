package org.codehaus.plexus.archivers.config;

import java.util.Objects;
import java.util.function.BiFunction;

@FunctionalInterface
public interface ArchiveEntryTransformer
        extends BiFunction<ArchiveEntryInfo, TransformableArchiveEntry, TransformableArchiveEntry> {

    static ArchiveEntryTransformer prefix(String prefix) {
        Objects.requireNonNull(prefix, "prefix");
        return (original, current) -> current.withName(prefix + current.name());
    }
}
