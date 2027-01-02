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

import java.io.IOException;
import java.nio.file.Path;

import org.codehaus.plexus.archiver.manager.NoSuchArchiverException;
import org.codehaus.plexus.archivers.config.CreateOption;

public interface ArchiveCreator {

    /**
     * Creates the archive.
     *
     * @param destinationFile the archive to create; its extension selects the format
     * @param options options for this creation; if several options of the same kind are passed, the last one wins
     */
    void createArchive(Path destinationFile, CreateOption... options) throws NoSuchArchiverException, IOException;
}
