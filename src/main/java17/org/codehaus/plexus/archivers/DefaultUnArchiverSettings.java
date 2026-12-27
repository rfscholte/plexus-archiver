/*
 * Copyright MojoHaus and Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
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
