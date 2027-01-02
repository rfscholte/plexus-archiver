package org.codehaus.plexus.archivers;

import java.util.List;
import java.util.Objects;

import org.codehaus.plexus.archivers.config.ArchiveEntryInfo;
import org.codehaus.plexus.archivers.config.ArchiveEntryMatcher;
import org.codehaus.plexus.archivers.config.ArchiveEntryTransformer;
import org.codehaus.plexus.archivers.config.ContentSupplier;
import org.codehaus.plexus.archivers.config.TransformableArchiveEntry;
import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.fileselectors.FileInfo;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

/**
 * Adapts one {@code emitEntries} call to a single legacy unarchiver run.
 *
 * <p>The legacy unarchiver selects an entry and then maps its name, one entry at a time.
 * The selected entry is kept, so the mapper can pass the original entry to the transformers.
 * An instance is therefore bound to a single run.</p>
 */
final class EmittedEntries implements FileSelector, FileMapper {

    private final ArchiveEntryMatcher matcher;
    private final List<ArchiveEntryTransformer> transformers;
    private ArchiveEntryInfo selected;

    EmittedEntries(ArchiveEntryMatcher matcher, List<ArchiveEntryTransformer> transformers) {
        this.matcher = Objects.requireNonNull(matcher, "matcher");
        this.transformers = List.copyOf(transformers);
    }

    @Override
    public boolean isSelected(FileInfo fileInfo) {
        ArchiveEntryInfo entry = new FileInfoArchiveEntry(fileInfo);
        if (!matcher.matches(entry)) {
            return false;
        }
        selected = entry;
        return true;
    }

    @Override
    public String getMappedFileName(String name) {
        ArchiveEntryInfo original = selected;
        if (original == null || !original.name().equals(name)) {
            throw new IllegalStateException("Entry " + name + " was not selected before mapping");
        }
        selected = null;

        ContentSupplier unchanged = () -> {
            throw new UnsupportedOperationException("Content is not available during extraction");
        };
        TransformableArchiveEntry current = TransformableArchiveEntry.of(original, unchanged);
        for (ArchiveEntryTransformer transformer : transformers) {
            current = Objects.requireNonNull(transformer.apply(original, current), "transformed entry");
        }
        if (current.content() != unchanged) {
            throw new UnsupportedOperationException("Transforming content is not supported during extraction: " + name);
        }
        return current.name();
    }
}
