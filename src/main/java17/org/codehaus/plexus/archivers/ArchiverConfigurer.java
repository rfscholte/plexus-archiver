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
 * Configuration for creating an archive.
 *
 * <pre>{@code
 * ArchiverConfiguration config = ArchiverConfiguration.reproducible(rb -> rb.setOverrideLastModifiedTime(time))
 *         .config(s -> s.setDuplicateHandling(DuplicateHandling.SKIP))
 *         .withFinalizer(ArchiverFinalizationPolicy.dotFileDirectory(dir));
 * }</pre>
 *
 * @since 5.0.0
 */
public sealed interface ArchiverConfigurer permits ArchiverConfigurer.ConfiguredConfiguration {

    static ConfiguredConfiguration config(Consumer<ArchiverSettings> configurer) {
        return new DefaultArchiverConfigurer(Objects.requireNonNull(configurer, "configurer"));
    }

    static ReproducibleBuildConfiguration reproducible(Consumer<ReproducibleBuildSettings> configurer) {
        return new ReproducibleBuildConfiguration(Objects.requireNonNull(configurer, "configurer"));
    }

    final class ReproducibleBuildConfiguration {

        private final Consumer<ReproducibleBuildSettings> reproducibleConfigurer;

        private ReproducibleBuildConfiguration(Consumer<ReproducibleBuildSettings> reproducibleConfigurer) {
            this.reproducibleConfigurer = reproducibleConfigurer;
        }

        public ConfiguredConfiguration config(Consumer<ArchiverSettings> configurer) {
            return new DefaultArchiverConfigurer(Objects.requireNonNull(configurer, "configurer"))
                    .withReproducible(reproducibleConfigurer);
        }
    }

    sealed interface ConfiguredConfiguration extends ArchiverConfigurer permits DefaultArchiverConfigurer {

        ArchiverConfigurer withFinalizer(ArchiverFinalizationPolicy... finalizationPolicy);
    }
}
