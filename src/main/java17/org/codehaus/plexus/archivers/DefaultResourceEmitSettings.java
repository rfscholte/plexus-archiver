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
