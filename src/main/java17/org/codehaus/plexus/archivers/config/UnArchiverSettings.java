package org.codehaus.plexus.archivers.config;

import java.nio.file.Path;
import java.util.List;

import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

public interface UnArchiverSettings {
	
    void setDestinationDirectory(Path destinationDirectory);

    void setExistingFileHandling(ExistingFileHandling existingFileHandling);

    void setFileMappers(List<FileMapper> fileMappers);

    void setFileSelectors(List<FileSelector> fileSelectors);

    void setPermissionHandling(PermissionHandling permissionHandling);
}
