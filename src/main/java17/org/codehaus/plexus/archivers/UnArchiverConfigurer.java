package org.codehaus.plexus.archivers;

import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archivers.settings.UnArchiverSettings;

/**
 * Configuration for extracting an archive.
 *
 * <pre>{@code
 * UnArchiverConfiguration config = UnArchiverConfiguration.config(s -> {
 *     s.setDestination(outputDir);
 *     s.setExistingFileHandling(ExistingFileHandling.OVERWRITE);
 * });
 * }</pre>
 *
 * @since 5.0.0
 */
public sealed interface UnArchiverConfigurer permits UnArchiverConfigurer.ConfiguredConfiguration {

    static ConfiguredConfiguration config(Consumer<UnArchiverSettings> configurer) {
        return new DefaultUnArchiverConfigurer(Objects.requireNonNull(configurer, "configurer"));
    }

    sealed interface ConfiguredConfiguration extends UnArchiverConfigurer permits DefaultUnArchiverConfigurer {}
}
