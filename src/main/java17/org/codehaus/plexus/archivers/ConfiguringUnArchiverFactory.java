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

final class ConfiguringUnArchiverFactory {

    private final UnArchiverProvider provider;

    ConfiguringUnArchiverFactory(UnArchiverProvider provider) {
        this.provider = Objects.requireNonNull(provider, "provider");
    }

    UnArchiver newUnArchiver(UnArchiverConfigurer configuration) {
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
