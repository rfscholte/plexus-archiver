package org.codehaus.plexus.archivers;

import java.util.function.Consumer;

import org.codehaus.plexus.archivers.settings.UnArchiverSettings;

final class DefaultUnArchiverConfigurer implements UnArchiverConfigurer.ConfiguredConfiguration {

    private final Consumer<UnArchiverSettings> configurer;

    DefaultUnArchiverConfigurer(Consumer<UnArchiverSettings> configurer) {
        this.configurer = configurer;
    }

    DefaultUnArchiverSettings settings() {
        DefaultUnArchiverSettings settings = new DefaultUnArchiverSettings();
        configurer.accept(settings);
        return settings;
    }
}
