package org.codehaus.plexus.archivers;

import javax.annotation.Nonnull;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.codehaus.plexus.archiver.AbstractArchiver;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.ArchiverException;
import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archiver.manager.DefaultResourceCollectionRegistry;
import org.codehaus.plexus.archiver.manager.FileNames;
import org.codehaus.plexus.archiver.manager.NoSuchArchiverException;
import org.codehaus.plexus.archiver.manager.PlexusIoResourceCollectionFactory;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration;
import org.codehaus.plexus.archivers.config.ConfiguringArchiverFactory;
import org.codehaus.plexus.archivers.config.ConfiguringUnArchiverFactory;
import org.codehaus.plexus.archivers.config.UnArchiverConfiguration;
import org.codehaus.plexus.archivers.provider.ArchiverProvider;
import org.codehaus.plexus.archivers.provider.PlexusIoResourceCollectionProvider;
import org.codehaus.plexus.archivers.provider.UnArchiverProvider;

public final class Archivers {

    private Archivers() {}

    /**
     * Returns an archiver factory selected from the file extension.
     *
     * @since 5.0.0
     */
    @Nonnull
    public static ArchiveCreator createArchiver(ArchiverConfiguration configuration) {
        return createArchiver(
                configuration, ServiceLookup.of(Thread.currentThread().getContextClassLoader()));
    }

    public static ArchiveCreator createArchiver(ArchiverConfiguration configuration, ClassLoader classLoader) {
        return createArchiver(configuration, ServiceLookup.of(classLoader));
    }

    public static ArchiveCreator createArchiver(ArchiverConfiguration configuration, ModuleLayer moduleLayer) {
        return createArchiver(configuration, ServiceLookup.of(moduleLayer));
    }

    private static ArchiveCreator createArchiver(ArchiverConfiguration configuration, ServiceLookup lookup) {
        Objects.requireNonNull(configuration, "configuration");
        Objects.requireNonNull(lookup, "lookup");

        ServiceLoader<ArchiverProvider> providers = lookup.load(ArchiverProvider.class);
        return destFile -> {
            Objects.requireNonNull(destFile, "destFile");
            String format = FileNames.getFileExtension(destFile);

            ArchiverProvider provider = providers.stream()
                    .map(ServiceLoader.Provider::get)
                    .filter(p -> p.getName().equals(format))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchArchiverException(format));

            DefaultResourceCollectionRegistry registry =
                    new DefaultResourceCollectionRegistry(plexusIoResourceCollections(lookup));

            Archiver archiver = new ConfiguringArchiverFactory(provider, registry).newArchiver(configuration);
            if (archiver instanceof AbstractArchiver aa) {
                Map<String, PlexusIoResourceCollectionFactory> resourceCollectionFactories =
                        plexusIoResourceCollections(lookup);
                aa.setResourceCollectionRegistry(new DefaultResourceCollectionRegistry(resourceCollectionFactories));
            }
            archiver.setDestFile(destFile.toFile());
            archiver.createArchive();
        };
    }

    private static Map<String, PlexusIoResourceCollectionFactory> plexusIoResourceCollections(ServiceLookup lookup) {
        ServiceLoader<PlexusIoResourceCollectionProvider> serviceLoader =
                lookup.load(PlexusIoResourceCollectionProvider.class);

        return StreamSupport.stream(serviceLoader.spliterator(), false)
                .collect(Collectors.toMap(PlexusIoResourceCollectionProvider::getName, provider -> provider));
    }

    /**
     * Returns an unarchiver factory selected from the file extension.
     *
     * @since 5.0.0
     */
    public static ArchiveExtractor createUnArchiver(UnArchiverConfiguration configuration) {
        return createUnArchiver(
                configuration, ServiceLookup.of(Thread.currentThread().getContextClassLoader()));
    }

    public static ArchiveExtractor createUnArchiver(UnArchiverConfiguration configuration, ClassLoader classLoader) {
        return createUnArchiver(configuration, ServiceLookup.of(classLoader));
    }

    public static ArchiveExtractor createUnArchiver(UnArchiverConfiguration configuration, ModuleLayer moduleLayer) {
        return createUnArchiver(configuration, ServiceLookup.of(moduleLayer));
    }

    private static ArchiveExtractor createUnArchiver(UnArchiverConfiguration configuration, ServiceLookup lookup) {
        Objects.requireNonNull(configuration, "configuration");
        Objects.requireNonNull(lookup, "lookup");

        ServiceLoader<UnArchiverProvider> providers = lookup.load(UnArchiverProvider.class);
        return srcFile -> {
            Objects.requireNonNull(srcFile, "srcFile");
            String format = FileNames.getFileExtension(srcFile);

            UnArchiverProvider provider = providers.stream()
                    .map(ServiceLoader.Provider::get)
                    .filter(p -> p.getName().equals(format))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchArchiverException(format));

            UnArchiver unArchiver = new ConfiguringUnArchiverFactory(provider).newUnArchiver(configuration);
            unArchiver.setSourceFile(srcFile.toFile());
            try {
                unArchiver.extract();
            } catch (ArchiverException e) {
                // restore from inconsistent behavior between archiver and unarchiver
                if (e.getCause() instanceof IOException ioe) {
                    throw ioe;
                }
                throw e;
            }
        };
    }
}
