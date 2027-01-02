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

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy;
import org.codehaus.plexus.archivers.settings.ArchiverSettings;
import org.codehaus.plexus.archivers.settings.ReproducibleBuildSettings;

final class DefaultArchiverConfigurer implements ArchiverConfigurer.Configured {

    private final Consumer<ReproducibleBuildSettings> reproducibleConfigurer;
    private final Consumer<ArchiverSettings> configurer;
    private final List<ArchiverFinalizationPolicy> finalizationPolicies;

    DefaultArchiverConfigurer(Consumer<ArchiverSettings> configurer) {
        this(null, configurer, List.of());
    }

    private DefaultArchiverConfigurer(
            Consumer<ReproducibleBuildSettings> reproducibleConfigurer,
            Consumer<ArchiverSettings> configurer,
            List<ArchiverFinalizationPolicy> finalizationPolicies) {
        this.reproducibleConfigurer = reproducibleConfigurer;
        this.configurer = configurer;
        this.finalizationPolicies = finalizationPolicies;
    }

    DefaultArchiverConfigurer withReproducible(Consumer<ReproducibleBuildSettings> reproducibleConfigurer) {
        return new DefaultArchiverConfigurer(reproducibleConfigurer, configurer, finalizationPolicies);
    }

    @Override
    public ArchiverConfigurer withFinalizer(ArchiverFinalizationPolicy... finalizationPolicy) {
        Objects.requireNonNull(finalizationPolicy, "finalizationPolicy");
        return new DefaultArchiverConfigurer(reproducibleConfigurer, configurer, List.of(finalizationPolicy));
    }

    /** Returns {@code null} if no reproducible build was configured. */
    DefaultReproducibleBuildSettings reproducibleBuildSettings() {
        if (reproducibleConfigurer == null) {
            return null;
        }
        DefaultReproducibleBuildSettings settings = new DefaultReproducibleBuildSettings();
        reproducibleConfigurer.accept(settings);
        return settings;
    }

    DefaultArchiverSettings archiverSettings() {
        DefaultArchiverSettings settings = new DefaultArchiverSettings();
        configurer.accept(settings);
        return settings;
    }

    List<ArchiverFinalizationPolicy> finalizationPolicies() {
        return finalizationPolicies;
    }
}
