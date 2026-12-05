package org.codehaus.plexus.archivers.config;

import java.util.function.Consumer;

final class DefaultUnArchiverConfiguration implements UnArchiverConfiguration.ConfiguredConfiguration {

    private final Consumer<UnArchiverSettings> configurer;

    DefaultUnArchiverConfiguration(Consumer<UnArchiverSettings> configurer) {
        this.configurer = configurer;
    }

    DefaultUnArchiverSettings settings() {
        DefaultUnArchiverSettings settings = new DefaultUnArchiverSettings();
        configurer.accept(settings);
        return settings;
    }
}
