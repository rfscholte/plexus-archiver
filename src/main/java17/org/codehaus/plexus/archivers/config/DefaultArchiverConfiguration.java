package org.codehaus.plexus.archivers.config;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

final class DefaultArchiverConfiguration implements ArchiverConfiguration.ConfiguredConfiguration {

    private final Consumer<ReproducibleBuildSettings> reproducibleConfigurer;
    private final Consumer<ArchiverSettings> configurer;
    private final List<ArchiverFinalizationPolicy> finalizationPolicies;

    DefaultArchiverConfiguration(Consumer<ArchiverSettings> configurer) {
        this(null, configurer, List.of());
    }

    private DefaultArchiverConfiguration(
            Consumer<ReproducibleBuildSettings> reproducibleConfigurer,
            Consumer<ArchiverSettings> configurer,
            List<ArchiverFinalizationPolicy> finalizationPolicies) {
        this.reproducibleConfigurer = reproducibleConfigurer;
        this.configurer = configurer;
        this.finalizationPolicies = finalizationPolicies;
    }

    DefaultArchiverConfiguration withReproducible(Consumer<ReproducibleBuildSettings> reproducibleConfigurer) {
        return new DefaultArchiverConfiguration(reproducibleConfigurer, configurer, finalizationPolicies);
    }

    @Override
    public ArchiverConfiguration withFinalizer(ArchiverFinalizationPolicy... finalizationPolicy) {
        Objects.requireNonNull(finalizationPolicy, "finalizationPolicy");
        return new DefaultArchiverConfiguration(reproducibleConfigurer, configurer, List.of(finalizationPolicy));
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
