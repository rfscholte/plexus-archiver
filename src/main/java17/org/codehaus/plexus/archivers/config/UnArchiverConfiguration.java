package org.codehaus.plexus.archivers.config;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration.ArchiverApplier;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration.ConfiguredConfiguration;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration.FinalizedConfigurationImpl;
import org.codehaus.plexus.archivers.provider.UnArchiverProviderDescriptor;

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
        
        DefaultUnArchiverSettings settings = new DefaultUnArchiverSettings();
        configurer.configure(settings);
        
        return new ConfiguredConfigurationImpl(settings);
    }

    /**
     * Package-private: only execution wiring in this package should call this.
     */
    UnArchiverApplier applier(UnArchiverProviderDescriptor descriptor);
    
    interface ConfiguredConfiguration extends UnArchiverConfiguration {
    	
    }
    
    final class ConfiguredConfigurationImpl implements ConfiguredConfiguration {
        private final DefaultUnArchiverSettings settings;

        private ConfiguredConfigurationImpl(DefaultUnArchiverSettings settings) {
            this.settings = Objects.requireNonNull(settings, "settings");
        }

        @Override
        public UnArchiverApplier applier(UnArchiverProviderDescriptor descriptor) {
        	return settings.apply(descriptor);
        }
    }
}
