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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archivers.config.ArchiveCreation;
import org.codehaus.plexus.archivers.config.DuplicateHandling;
import org.codehaus.plexus.archivers.config.EmptyDirectoryHandling;
import org.codehaus.plexus.archivers.config.PermissionPolicy;
import org.codehaus.plexus.archivers.config.ResourceScan;
import org.codehaus.plexus.archivers.settings.ArchiverSettings;
import org.codehaus.plexus.archivers.settings.ResourceEmitSettings;

final class DefaultArchiverSettings implements ArchiverSettings {

    private final List<Resource> resources = new ArrayList<>();
    private EmptyDirectoryHandling emptyDirectoryHandling;
    private ArchiveCreation archiveCreation;
    private DuplicateHandling duplicateHandling;
    private PermissionPolicy permissionPolicy;

    @Override
    public void addResource(ResourceScan scan, Consumer<ResourceEmitSettings> emit) {
        Objects.requireNonNull(scan, "scan");
        Objects.requireNonNull(emit, "emit");
        DefaultResourceEmitSettings emitSettings = new DefaultResourceEmitSettings();
        emit.accept(emitSettings);
        resources.add(new Resource(scan, emitSettings));
    }

    @Override
    public void setEmptyDirectoryHandling(EmptyDirectoryHandling handling) {
        this.emptyDirectoryHandling = handling;
    }

    @Override
    public void setArchiveCreation(ArchiveCreation archiveCreation) {
        this.archiveCreation = archiveCreation;
    }

    @Override
    public void setDuplicateHandling(DuplicateHandling duplicateHandling) {
        this.duplicateHandling = duplicateHandling;
    }

    @Override
    public void setPermissionPolicy(PermissionPolicy policy) {
        this.permissionPolicy = policy;
    }

    List<Resource> resources() {
        return List.copyOf(resources);
    }

    EmptyDirectoryHandling emptyDirectoryHandling() {
        return emptyDirectoryHandling;
    }

    ArchiveCreation archiveCreation() {
        return archiveCreation;
    }

    DuplicateHandling duplicateHandling() {
        return duplicateHandling;
    }

    PermissionPolicy permissionPolicy() {
        return permissionPolicy;
    }

    record Resource(ResourceScan scan, DefaultResourceEmitSettings emit) {}
}
