package org.codehaus.plexus.archivers;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.function.Consumer;

import org.codehaus.plexus.archiver.ArchiverException;
import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archiver.manager.FileNames;
import org.codehaus.plexus.archiver.manager.NoSuchArchiverException;
import org.codehaus.plexus.archivers.config.ExistingFileHandling;
import org.codehaus.plexus.archivers.config.ExtractOption;
import org.codehaus.plexus.archivers.config.PermissionHandling;
import org.codehaus.plexus.archivers.provider.UnArchiverProvider;
import org.codehaus.plexus.archivers.provider.UnArchiverProviderDescriptor.Destination;
import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

/**
 * {@link ArchiveExtractor} backed by the {@link UnArchiver} of an {@link UnArchiverProvider}.
 *
 * <p>The provider is selected by the extension of the source file.
 * Every {@code emitEntries} call results in a separate {@link UnArchiver} run.
 * Without any call all entries are extracted in a single run.</p>
 */
final class UnArchiverExtractor implements ArchiveExtractor {

    private final ServiceLoader<UnArchiverProvider> providers;
    private final DefaultUnArchiverConfigurer configuration;

    UnArchiverExtractor(ServiceLoader<UnArchiverProvider> providers, UnArchiverConfigurer configuration) {
        this.providers = Objects.requireNonNull(providers, "providers");
        Objects.requireNonNull(configuration, "configuration");
        if (!(configuration instanceof DefaultUnArchiverConfigurer config)) {
            throw new IncompatibleClassChangeError("Unsupported UnArchiverConfiguration implementation: "
                    + configuration.getClass().getName());
        }
        this.configuration = config;
    }

    @Override
    public void extractArchive(Path sourceFile, ExtractOption... options) throws NoSuchArchiverException, IOException {
        Objects.requireNonNull(sourceFile, "sourceFile");
        Objects.requireNonNull(options, "options");

        UnArchiverProvider provider = provider(FileNames.getFileExtension(sourceFile));
        DefaultUnArchiverSettings settings = configuration.settings();
        List<DefaultUnArchiverSettings.Emission> emissions = settings.emissions();
        if (emissions.isEmpty()) {
            extract(newUnArchiver(provider, settings, null, options), sourceFile);
            return;
        }
        if (provider.descriptor().destination() instanceof Destination.File) {
            throw new UnsupportedOperationException(
                    "emitEntries is not supported for single-file format " + provider.getName());
        }
        for (DefaultUnArchiverSettings.Emission emission : emissions) {
            EmittedEntries entries = new EmittedEntries(emission.matcher(), emission.transformers());
            extract(newUnArchiver(provider, settings, entries, options), sourceFile);
        }
    }

    private UnArchiverProvider provider(String format) throws NoSuchArchiverException {
        return providers.stream()
                .map(ServiceLoader.Provider::get)
                .filter(p -> p.getName().equals(format))
                .findFirst()
                .orElseThrow(() -> new NoSuchArchiverException(format));
    }

    private static UnArchiver newUnArchiver(
            UnArchiverProvider provider,
            DefaultUnArchiverSettings settings,
            EmittedEntries entries,
            ExtractOption... options) {
        UnArchiver unArchiver = provider.newUnArchiver();
        Optional.ofNullable(settings.destination()).ifPresent(destinationSetter(provider, unArchiver));
        if (entries != null) {
            unArchiver.setFileSelectors(new FileSelector[] {entries});
            unArchiver.setFileMappers(new FileMapper[] {entries});
        }
        for (ExtractOption option : options) {
            extractOption(unArchiver).accept(Objects.requireNonNull(option, "option"));
        }
        return unArchiver;
    }

    private static void extract(UnArchiver unArchiver, Path sourceFile) throws IOException {
        unArchiver.setSourceFile(sourceFile.toFile());
        try {
            unArchiver.extract();
        } catch (ArchiverException e) {
            // restore from inconsistent behavior between archiver and unarchiver
            if (e.getCause() instanceof IOException ioe) {
                throw ioe;
            }
            throw e;
        }
    }

    private static Consumer<Path> destinationSetter(UnArchiverProvider provider, UnArchiver unArchiver) {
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

    private static Consumer<ExtractOption> extractOption(UnArchiver unArchiver) {
        return option -> {
            if (option instanceof ExistingFileHandling handling) {
                unArchiver.setOverwrite(handling == ExistingFileHandling.OVERWRITE);
            } else if (option instanceof PermissionHandling handling) {
                unArchiver.setIgnorePermissions(handling == PermissionHandling.IGNORE);
            } else {
                throw new IncompatibleClassChangeError("Unsupported ExtractOption implementation: "
                        + option.getClass().getName());
            }
        };
    }
}
