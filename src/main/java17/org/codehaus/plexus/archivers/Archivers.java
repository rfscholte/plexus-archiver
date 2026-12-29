/*
 * Copyright MojoHaus and Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package org.codehaus.plexus.archivers;

import javax.annotation.Nonnull;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.ArchiverException;
import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archiver.manager.DefaultResourceCollectionRegistry;
import org.codehaus.plexus.archiver.manager.FileNames;
import org.codehaus.plexus.archiver.manager.NoSuchArchiverException;
import org.codehaus.plexus.archiver.manager.PlexusIoResourceCollectionFactory;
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
    public static ArchiveCreator createArchiver(ArchiverConfigurer configurer) {
        return createArchiver(
                configurer, ServiceLookup.of(Thread.currentThread().getContextClassLoader()));
    }

    public static ArchiveCreator createArchiver(ArchiverConfigurer configurer, ClassLoader classLoader) {
        return createArchiver(configurer, ServiceLookup.of(classLoader));
    }

    public static ArchiveCreator createArchiver(ArchiverConfigurer configurer, ModuleLayer moduleLayer) {
        return createArchiver(configurer, ServiceLookup.of(moduleLayer));
    }

    private static ArchiveCreator createArchiver(ArchiverConfigurer configurer, ServiceLookup lookup) {
        Objects.requireNonNull(configurer, "configuration");
        Objects.requireNonNull(lookup, "lookup");

        ServiceLoader<ArchiverProvider> providers = lookup.load(ArchiverProvider.class);
        return (destFile, options) -> {
            Objects.requireNonNull(destFile, "destFile");
            String format = FileNames.getFileExtension(destFile);

            ArchiverProvider provider = providers.stream()
                    .map(ServiceLoader.Provider::get)
                    .filter(p -> p.getName().equals(format))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchArchiverException(format));

            Archiver archiver = new ConfiguringArchiverFactory(
                            provider, () -> new DefaultResourceCollectionRegistry(plexusIoResourceCollections(lookup)))
                    .newArchiver(configurer, options);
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
    public static ArchiveExtractor createUnArchiver(UnArchiverConfigurer configuration) {
        return createUnArchiver(
                configuration, ServiceLookup.of(Thread.currentThread().getContextClassLoader()));
    }

    public static ArchiveExtractor createUnArchiver(UnArchiverConfigurer configuration, ClassLoader classLoader) {
        return createUnArchiver(configuration, ServiceLookup.of(classLoader));
    }

    public static ArchiveExtractor createUnArchiver(UnArchiverConfigurer configuration, ModuleLayer moduleLayer) {
        return createUnArchiver(configuration, ServiceLookup.of(moduleLayer));
    }

    private static ArchiveExtractor createUnArchiver(UnArchiverConfigurer configuration, ServiceLookup lookup) {
        Objects.requireNonNull(configuration, "configuration");
        Objects.requireNonNull(lookup, "lookup");

        ServiceLoader<UnArchiverProvider> providers = lookup.load(UnArchiverProvider.class);
        return (srcFile, options) -> {
            Objects.requireNonNull(srcFile, "srcFile");
            String format = FileNames.getFileExtension(srcFile);

            UnArchiverProvider provider = providers.stream()
                    .map(ServiceLoader.Provider::get)
                    .filter(p -> p.getName().equals(format))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchArchiverException(format));

            UnArchiver unArchiver = new ConfiguringUnArchiverFactory(provider).newUnArchiver(configuration, options);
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
