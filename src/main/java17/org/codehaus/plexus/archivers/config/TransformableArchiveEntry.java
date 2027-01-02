package org.codehaus.plexus.archivers.config;

public sealed interface TransformableArchiveEntry extends ArchiveEntryInfo permits DefaultTransformableArchiveEntry {

    static TransformableArchiveEntry of(ArchiveEntryInfo info, ContentSupplier content) {
        return new DefaultTransformableArchiveEntry(info, content);
    }

    /** The current content; opening it is up to the caller. */
    ContentSupplier content();

    TransformableArchiveEntry withName(String name);

    TransformableArchiveEntry withContent(ContentSupplier content);
}
