package org.codehaus.plexus.archivers;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archivers.config.ExistingFileHandling;
import org.codehaus.plexus.archivers.config.PermissionHandling;
import org.codehaus.plexus.archivers.provider.UnArchiverProvider;
import org.codehaus.plexus.archivers.provider.UnArchiverProviderDescriptor.Destination;
import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

public final class ConfiguringUnArchiverFactory {

    private final UnArchiverProvider provider;

    public ConfiguringUnArchiverFactory(UnArchiverProvider provider) {
        this.provider = Objects.requireNonNull(provider, "provider");
    }

    public UnArchiver newUnArchiver(UnArchiverConfigurer configuration) {
        Objects.requireNonNull(configuration, "configuration");
        if (!(configuration instanceof DefaultUnArchiverConfigurer config)) {
            throw new IncompatibleClassChangeError("Unsupported UnArchiverConfiguration implementation: "
                    + configuration.getClass().getName());
        }
        DefaultUnArchiverSettings settings = config.settings();
        UnArchiver unArchiver = provider.newUnArchiver();
        Optional.ofNullable(settings.destination()).ifPresent(destinationSetter(unArchiver));
        Optional.ofNullable(settings.existingFileHandling())
                .map(h -> h == ExistingFileHandling.OVERWRITE)
                .ifPresent(unArchiver::setOverwrite);
        Optional.ofNullable(settings.fileMappers())
                .ifPresent(l -> unArchiver.setFileMappers(l.toArray(FileMapper[]::new)));
        Optional.ofNullable(settings.fileSelectors())
                .ifPresent(l -> unArchiver.setFileSelectors(l.toArray(FileSelector[]::new)));
        Optional.ofNullable(settings.permissionHandling())
                .map(h -> h == PermissionHandling.IGNORE)
                .ifPresent(unArchiver::setIgnorePermissions);
        return unArchiver;
    }

    private Consumer<Path> destinationSetter(UnArchiver unArchiver) {
        Destination destination = provider.descriptor().destination();
        if (destination instanceof Destination.File) {
            return path -> unArchiver.setDestFile(path.toFile());
        }
        if (destination instanceof Destination.Directory) {
            return path -> unArchiver.setDestDirectory(path.toFile());
        }
        throw new IncompatibleClassChangeError("Unsupported Destination implementation: "
                + destination.getClass().getName());
    }
}
