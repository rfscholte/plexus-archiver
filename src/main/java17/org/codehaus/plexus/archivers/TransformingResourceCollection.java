package org.codehaus.plexus.archivers;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import org.codehaus.plexus.archivers.config.ArchiveEntryInfo;
import org.codehaus.plexus.archivers.config.ArchiveEntryTransformer;
import org.codehaus.plexus.archivers.config.ContentSupplier;
import org.codehaus.plexus.archivers.config.TransformableArchiveEntry;
import org.codehaus.plexus.components.io.resources.AbstractPlexusIoResourceCollection;
import org.codehaus.plexus.components.io.resources.PlexusIoResource;
import org.codehaus.plexus.components.io.resources.PlexusIoResourceCollection;
import org.codehaus.plexus.components.io.resources.Stream;

/**
 * Applies an {@link ArchiveEntryTransformer} chain to the resources of another collection.
 *
 * <p>The chain is evaluated more than once per resource (for the name and for the content),
 * so transformers must be free of side effects.</p>
 */
final class TransformingResourceCollection extends AbstractPlexusIoResourceCollection {

    private final PlexusIoResourceCollection source;
    private final List<ArchiveEntryTransformer> transformers;

    TransformingResourceCollection(PlexusIoResourceCollection source, List<ArchiveEntryTransformer> transformers) {
        this.source = Objects.requireNonNull(source, "source");
        this.transformers = List.copyOf(transformers);
        // A non-identity transformer makes resolve() buffer the content, so the archiver gets the transformed size.
        // The actual transformation happens in getInputStream().
        setStreamTransformer((resource, contents) -> contents);
    }

    @Override
    public Iterator<PlexusIoResource> getResources() throws IOException {
        return source.getResources();
    }

    @Override
    public Stream stream() {
        return source.stream();
    }

    @Override
    public String getName(PlexusIoResource resource) {
        return transform(resource, resource::getContents).name();
    }

    @Override
    public InputStream getInputStream(PlexusIoResource resource) throws IOException {
        PlexusIoResource resolved = source.resolve(resource);
        return transform(resource, resolved::getContents).content().open();
    }

    @Override
    public PlexusIoResource resolve(PlexusIoResource resource) throws IOException {
        ContentSupplier unchanged = resource::getContents;
        if (transform(resource, unchanged).content() == unchanged) {
            return source.resolve(resource);
        }
        return super.resolve(resource);
    }

    @Override
    public long getLastModified() throws IOException {
        return source.getLastModified();
    }

    @Override
    public boolean isConcurrentAccessSupported() {
        return source.isConcurrentAccessSupported();
    }

    private TransformableArchiveEntry transform(PlexusIoResource resource, ContentSupplier content) {
        ArchiveEntryInfo original = new FileInfoArchiveEntry(resource);
        TransformableArchiveEntry current = TransformableArchiveEntry.of(original, content);
        for (ArchiveEntryTransformer transformer : transformers) {
            current = Objects.requireNonNull(transformer.apply(original, current), "transformed entry");
        }
        return current;
    }
}
