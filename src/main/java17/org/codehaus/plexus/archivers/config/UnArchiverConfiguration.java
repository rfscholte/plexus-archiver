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
    	DefaultUnArchiverSettings settings = new DefaultUnArchiverSettings();
        configurer.configure(settings);
        
    	return descriptor -> settings.apply(descriptor);
    }

    /**
     * Package-private: only execution wiring in this package should call this.
     */
    UnArchiverApplier applier(UnArchiverProviderDescriptor descriptor);
    
    interface ConfiguredConfiguration extends UnArchiverConfiguration {    	
    }
}
