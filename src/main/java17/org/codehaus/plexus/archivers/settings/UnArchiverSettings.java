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
package org.codehaus.plexus.archivers.settings;

import java.nio.file.Path;

import org.codehaus.plexus.archivers.config.ArchiveEntryMatcher;
import org.codehaus.plexus.archivers.config.ArchiveEntryTransformer;

public interface UnArchiverSettings {

    void setDestination(Path destinationDirectory);

    /**
     * Emits all entries matching the matcher, transformed by the given transformers in order.
     *
     * <p>Repeatable. Without any call all entries are emitted unchanged.
     * An entry matching several calls is emitted once per call.</p>
     *
     * <p>Only the entry name can be transformed during extraction;
     * transforming content results in an {@link UnsupportedOperationException}.</p>
     */
    void emitEntries(ArchiveEntryMatcher matcher, ArchiveEntryTransformer... transformers);
}
