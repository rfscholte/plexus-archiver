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

import org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy;
import org.codehaus.plexus.archivers.settings.ArchiverSettings;
import org.codehaus.plexus.archivers.settings.ReproducibleBuildSettings;

/**
 * Describes how an archive is created.
 * <p>
 * A configurer is an immutable recipe: the {@code Consumer} passed to {@link #config(Consumer)} the settings are captured once
 * an archive is created, to fill in a fresh {@link ArchiverSettings} instance. The same configurer
 * can therefore be reused to create multiple archives.
 * <p>
 * Optionally, reproducible build settings can be defined first with {@link #reproducible(Consumer)}, and
 * finalization policies can be added afterwards.
 *
 * <pre>{@code
 * ArchiverConfigurer configurer = ArchiverConfigurer.reproducible(rb -> rb.setOverrideLastModifiedTime(time))
 *         .config(settings -> {
 *             settings.addResource(ResourceScan.fromDirectory(classes), emit -> {});
 *             settings.setDuplicateHandling(DuplicateHandling.SKIP);
 *         })
 *         .withFinalizer(ArchiverFinalizationPolicy.dotFileDirectory(dir));
 *
 * Archivers.createArchiver(configurer).createArchive(Path.of("target/app.jar"));
 * }</pre>
 *
 * @see Archivers#createArchiver(ArchiverConfigurer)
 * @since 5.0.0
 */
public sealed interface ArchiverConfigurer permits ArchiverConfigurer.Configured {

    static Configured config(Consumer<ArchiverSettings> configurer) {
        return new DefaultArchiverConfigurer(Objects.requireNonNull(configurer, "configurer"));
    }

    static ReproducibleBuild reproducible(Consumer<ReproducibleBuildSettings> configurer) {
        return new ReproducibleBuild(Objects.requireNonNull(configurer, "configurer"));
    }

    final class ReproducibleBuild {

        private final Consumer<ReproducibleBuildSettings> reproducibleConfigurer;

        private ReproducibleBuild(Consumer<ReproducibleBuildSettings> reproducibleConfigurer) {
            this.reproducibleConfigurer = reproducibleConfigurer;
        }

        public Configured config(Consumer<ArchiverSettings> configurer) {
            return new DefaultArchiverConfigurer(Objects.requireNonNull(configurer, "configurer"))
                    .withReproducible(reproducibleConfigurer);
        }
    }

    sealed interface Configured extends ArchiverConfigurer permits DefaultArchiverConfigurer {

        ArchiverConfigurer withFinalizer(ArchiverFinalizationPolicy... finalizationPolicy);
    }
}
