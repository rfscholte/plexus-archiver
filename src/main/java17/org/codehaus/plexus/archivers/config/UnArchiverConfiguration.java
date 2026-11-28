package org.codehaus.plexus.archivers.config;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration.ArchiverApplier;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration.ConfiguredConfiguration;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration.FinalizedConfigurationImpl;

/**
 * Public configuration object for creating/configuring an {@link UnArchiver}.
 *
 * Usage:
 * <pre>{@code
 * UnArchiverConfiguration config = UnArchiverConfiguration.config(c -> {
 *     c.setDestinationDirectory(outputDir);
 *     c.setExistingFileHandling(ExistingFileHandling.OVERWRITE);
 *     c.setPermissionHandling(PermissionHandling.IGNORE);
 * });
 * }</pre>
 *
 * Internal execution remains package-private through applyOn(UnArchiver).
 *
 * @since 5.0.0
 */
public interface UnArchiverConfiguration {

    /**
     * Standard unarchiver configuration path.
     *
     * @param configurer user configuration callback
     * @return immutable configuration object
     */
    public static ConfiguredConfiguration config(UnArchiverConfigurer configurer) {
        Objects.requireNonNull(configurer, "configurer");
        return new ConfiguredConfigurationImpl(unarchiver -> {
        	DefaultUnArchiverSettings settings = new DefaultUnArchiverSettings();
            configurer.configure(settings);
            settings.apply(unarchiver);
        });
    }

    /**
     * Package-private: only execution wiring in this package should call this.
     */
    void applyOn(UnArchiver unarchiver);
    
    interface ConfiguredConfiguration extends UnArchiverConfiguration {
    	
    }
    
    final class ConfiguredConfigurationImpl implements ConfiguredConfiguration {
        private final UnArchiverApplier applier;

        private ConfiguredConfigurationImpl(UnArchiverApplier applier) {
            this.applier = Objects.requireNonNull(applier, "applier");
        }

        @Override
        public void applyOn(UnArchiver unarchiver) {
            applier.apply(Objects.requireNonNull(unarchiver, "unarchiver"));
        }
    }
    
    @FunctionalInterface
    interface UnArchiverApplier {
        void apply(UnArchiver archiver);
    }
}
