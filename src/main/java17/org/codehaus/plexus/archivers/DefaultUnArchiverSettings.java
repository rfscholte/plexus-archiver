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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.codehaus.plexus.archivers.config.ArchiveEntryMatcher;
import org.codehaus.plexus.archivers.config.ArchiveEntryTransformer;
import org.codehaus.plexus.archivers.settings.UnArchiverSettings;

final class DefaultUnArchiverSettings implements UnArchiverSettings {

    private final List<Emission> emissions = new ArrayList<>();
    private Path destination;

    @Override
    public void setDestination(Path destination) {
        this.destination = destination;
    }

    @Override
    public void emitEntries(ArchiveEntryMatcher matcher, ArchiveEntryTransformer... transformers) {
        Objects.requireNonNull(matcher, "matcher");
        emissions.add(new Emission(matcher, List.of(transformers)));
    }

    Path destination() {
        return destination;
    }

    List<Emission> emissions() {
        return List.copyOf(emissions);
    }

    record Emission(ArchiveEntryMatcher matcher, List<ArchiveEntryTransformer> transformers) {}
}
