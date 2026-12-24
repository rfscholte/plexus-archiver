package org.codehaus.plexus.archivers.settings;

import java.nio.file.Path;
import java.util.List;

import org.codehaus.plexus.archivers.config.ExistingFileHandling;
import org.codehaus.plexus.archivers.config.PermissionHandling;
import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

public interface UnArchiverSettings {

    void setDestination(Path destinationDirectory);

    void setExistingFileHandling(ExistingFileHandling existingFileHandling);

    void setFileMappers(List<FileMapper> fileMappers);

    void setFileSelectors(List<FileSelector> fileSelectors);

    void setPermissionHandling(PermissionHandling permissionHandling);
}
