package org.codehaus.plexus.archivers;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy;
import org.codehaus.plexus.archivers.settings.ArchiverSettings;
import org.codehaus.plexus.archivers.settings.ReproducibleBuildSettings;

final class DefaultArchiverConfigurer implements ArchiverConfigurer.ConfiguredConfiguration {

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
