package org.codehaus.plexus.archivers.config;

import java.util.Objects;
import java.util.function.Consumer;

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
public sealed interface UnArchiverConfiguration permits UnArchiverConfiguration.ConfiguredConfiguration {

    static ConfiguredConfiguration config(Consumer<UnArchiverSettings> configurer) {
        return new DefaultUnArchiverConfiguration(Objects.requireNonNull(configurer, "configurer"));
    }

    sealed interface ConfiguredConfiguration extends UnArchiverConfiguration permits DefaultUnArchiverConfiguration {}
}
