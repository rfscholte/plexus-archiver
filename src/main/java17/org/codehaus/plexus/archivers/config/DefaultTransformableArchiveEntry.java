package org.codehaus.plexus.archivers.config;

import java.util.Objects;

final class DefaultTransformableArchiveEntry implements TransformableArchiveEntry {
    private final ArchiveEntryInfo info;
    private final String name;
    private final ContentSupplier content;

    DefaultTransformableArchiveEntry(ArchiveEntryInfo info, ContentSupplier content) {
        this(info, info.name(), content);
    }

    private DefaultTransformableArchiveEntry(ArchiveEntryInfo info, String name, ContentSupplier content) {
        this.info = Objects.requireNonNull(info, "info");
        this.name = Objects.requireNonNull(name, "name");
        this.content = Objects.requireNonNull(content, "content");
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public boolean isFile() {
        return info.isFile();
    }

    @Override
    public boolean isDirectory() {
        return info.isDirectory();
    }

    @Override
    public boolean isSymbolicLink() {
        return info.isSymbolicLink();
    }

    @Override
    public ContentSupplier content() {
        return content;
    }

    @Override
    public TransformableArchiveEntry withName(String name) {
        return new DefaultTransformableArchiveEntry(info, name, content);
    }

    @Override
    public TransformableArchiveEntry withContent(ContentSupplier content) {
        return new DefaultTransformableArchiveEntry(info, name, content);
    }
}
