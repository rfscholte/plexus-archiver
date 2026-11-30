package org.codehaus.plexus.archivers;

import java.util.Map;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import javax.annotation.Nonnull;

import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archiver.manager.FileNames;
import org.codehaus.plexus.archiver.manager.NoSuchArchiverException;
import org.codehaus.plexus.archiver.manager.ServiceLoaderArchiverManager;
import org.codehaus.plexus.archivers.config.ArchiverConfiguration;
import org.codehaus.plexus.archivers.config.UnArchiverConfiguration;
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
		Objects.requireNonNull(configuration, "configuration");
		ServiceLoaderArchiverManager manager = new ServiceLoaderArchiverManager();
		
		return destFile ->  {
			Objects.requireNonNull(destFile, "destFile");
			String format = FileNames.getFileExtension(destFile);

			Archiver archiver = manager.getArchiver(format);
			configuration.applyOn(archiver);
			archiver.setDestFile(destFile.toFile());
			archiver.createArchive();
		};
	}

	/**
	 * Returns an unarchiver factory selected from the file extension.
	 *
	 * @since 5.0.0
	 */
	@Nonnull
	public static ArchiveExtractor createUnArchiver(UnArchiverConfiguration configuration) {
		Objects.requireNonNull(configuration, "configuration");
		Map<String, UnArchiverProvider> providers = StreamSupport
	            .stream(ServiceLoader.load(UnArchiverProvider.class).spliterator(), false)
	            .collect(Collectors.toMap(UnArchiverProvider::getName, p -> p));
		
		return srcFile -> {
			Objects.requireNonNull(srcFile, "srcFile");
			String format = FileNames.getFileExtension(srcFile);
			UnArchiverProvider provider = providers.get(format);
	        if (provider == null) {
	            throw new NoSuchArchiverException(format); // check ctor; it's checked, so wrap as needed
	        }
	        UnArchiver unArchiver = provider.newUnArchiver();
	        configuration.applier(provider.descriptor()).apply(unArchiver);
            unArchiver.setSourceFile(srcFile.toFile());
            unArchiver.extract();
		};
	}
}
