package org.codehaus.plexus.archivers;

import org.codehaus.plexus.archivers.config.EmptyDirectoryHandling;
import org.codehaus.plexus.archivers.settings.ResourceEmitSettings;
import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.functions.InputStreamTransformer;

final class DefaultResourceEmitSettings implements ResourceEmitSettings {

    private String prefix;
    private EmptyDirectoryHandling emptyDirectoryHandling;
    private FileMapper[] fileMappers;
    private InputStreamTransformer streamTransformer;

    @Override
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public void setEmptyDirectoryHandling(EmptyDirectoryHandling handling) {
        this.emptyDirectoryHandling = handling;
    }

    @Override
    public void setFileMappers(FileMapper... fileMappers) {
        this.fileMappers = fileMappers == null ? null : fileMappers.clone();
    }

    @Override
    public void setStreamTransformer(InputStreamTransformer transformer) {
        this.streamTransformer = transformer;
    }

    String prefix() {
        return prefix;
    }

    EmptyDirectoryHandling emptyDirectoryHandling() {
        return emptyDirectoryHandling;
    }

    FileMapper[] fileMappers() {
        return fileMappers == null ? null : fileMappers.clone();
    }

    InputStreamTransformer streamTransformer() {
        return streamTransformer;
    }
}
