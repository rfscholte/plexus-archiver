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

import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archivers.settings.UnArchiverSettings;

/**
 * Describes how an archive is extracted.
 * <p>
 * A configurer is an immutable recipe: the {@code Consumer} passed to {@link #config(Consumer)} is invoked
 * each time an archive is extracted, to fill in a fresh {@link UnArchiverSettings} instance. The same
 * configurer can therefore be reused to extract multiple archives.
 *
 * <pre>{@code
 * UnArchiverConfigurer configurer = UnArchiverConfigurer.config(settings -> {
 *     settings.setDestination(outputDir);
 *     settings.setExistingFileHandling(ExistingFileHandling.OVERWRITE);
 * });
 *
 * Archivers.createUnArchiver(configurer).extractArchive(Path.of("app.zip"));
 * }</pre>
 *
 * @see Archivers#createUnArchiver(UnArchiverConfigurer)
 * @since 5.0.0
 */
public sealed interface UnArchiverConfigurer permits UnArchiverConfigurer.Configured {

    static Configured config(Consumer<UnArchiverSettings> configurer) {
        return new DefaultUnArchiverConfigurer(Objects.requireNonNull(configurer, "configurer"));
    }

    sealed interface Configured extends UnArchiverConfigurer permits DefaultUnArchiverConfigurer {}
}
