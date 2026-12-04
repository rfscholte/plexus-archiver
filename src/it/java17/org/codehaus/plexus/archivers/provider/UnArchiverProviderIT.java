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

package org.codehaus.plexus.archivers.provider;

import java.nio.file.Path;
import java.util.List;

import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archiver.zip.ZipUnArchiverProvider;
import org.codehaus.plexus.archivers.config.ConfiguringUnArchiverFactory;
import org.codehaus.plexus.archivers.config.ExistingFileHandling;
import org.codehaus.plexus.archivers.config.PermissionHandling;
import org.codehaus.plexus.archivers.config.UnArchiverConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class UnArchiverProviderIT {

    @Test
    void configuresUnarchiverBeforeReturningIt(@TempDir Path directory) {
        Path source = directory.resolve("source.zip");
        Path destination = directory.resolve("output");

        ZipUnArchiverProvider provider = new ZipUnArchiverProvider();

        UnArchiverConfiguration config = UnArchiverConfiguration.config(configurer -> {
            configurer.setDestination(destination);
            configurer.setExistingFileHandling(ExistingFileHandling.KEEP_NEWER);
            configurer.setFileMappers(List.of());
            configurer.setFileSelectors(List.of());
            configurer.setPermissionHandling(PermissionHandling.IGNORE);
        });

        UnArchiver unarchiver = new ConfiguringUnArchiverFactory(provider).newUnArchiver(config);
        unarchiver.setSourceFile(source.toFile());

        assertThat(unarchiver.getSourceFile()).isEqualTo(source.toFile());
        assertThat(unarchiver.getDestDirectory()).isEqualTo(destination.toFile());
        assertThat(unarchiver.isOverwrite()).isFalse();
        assertThat(unarchiver.isIgnorePermissions()).isTrue();
        assertThat(unarchiver.getFileMappers()).isEmpty();
        assertThat(unarchiver.getFileSelectors()).isEmpty();
    }
}
