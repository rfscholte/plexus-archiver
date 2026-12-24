package org.codehaus.plexus.archivers;

import java.nio.file.Path;
import java.util.List;

import org.codehaus.plexus.archivers.config.ExistingFileHandling;
import org.codehaus.plexus.archivers.config.PermissionHandling;
import org.codehaus.plexus.archivers.settings.UnArchiverSettings;
import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

final class DefaultUnArchiverSettings implements UnArchiverSettings {

    private Path destination;
    private ExistingFileHandling existingFileHandling;
    private List<FileMapper> fileMappers;
    private List<FileSelector> fileSelectors;
    private PermissionHandling permissionHandling;

    @Override
    public void setDestination(Path destination) {
        this.destination = destination;
    }

    @Override
    public void setExistingFileHandling(ExistingFileHandling existingFileHandling) {
        this.existingFileHandling = existingFileHandling;
    }

    @Override
    public void setFileMappers(List<FileMapper> fileMappers) {
        this.fileMappers = fileMappers == null ? null : List.copyOf(fileMappers);
    }

    @Override
    public void setFileSelectors(List<FileSelector> fileSelectors) {
        this.fileSelectors = fileSelectors == null ? null : List.copyOf(fileSelectors);
    }

    @Override
    public void setPermissionHandling(PermissionHandling permissionHandling) {
        this.permissionHandling = permissionHandling;
    }

    Path destination() {
        return destination;
    }

    ExistingFileHandling existingFileHandling() {
        return existingFileHandling;
    }

    List<FileMapper> fileMappers() {
        return fileMappers;
    }

    List<FileSelector> fileSelectors() {
        return fileSelectors;
    }

    PermissionHandling permissionHandling() {
        return permissionHandling;
    }
}
