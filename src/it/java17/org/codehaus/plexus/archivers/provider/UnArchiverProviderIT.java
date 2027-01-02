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

import java.util.List;
import java.util.ServiceLoader;

import org.codehaus.plexus.archivers.provider.UnArchiverProviderDescriptor.Destination;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UnArchiverProviderIT {

    private static List<UnArchiverProvider> providers() {
        return ServiceLoader.load(UnArchiverProvider.class).stream()
                .map(ServiceLoader.Provider::get)
                .toList();
    }

    private static UnArchiverProvider provider(String name) {
        return providers().stream()
                .filter(p -> p.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void registersCommonFormats() {
        assertThat(providers())
                .extracting(UnArchiverProvider::getName)
                .containsExactlyInAnyOrder(
                        "bzip2",
                        "car",
                        "ear",
                        "esb",
                        "gzip",
                        "jar",
                        "nar",
                        "par",
                        "rar",
                        "sar",
                        "snappy",
                        "swc",
                        "tar",
                        "tar.bz2",
                        "tar.gz",
                        "tar.snappy",
                        "tar.xz",
                        "tar.zst",
                        "tbz2",
                        "tgz",
                        "txz",
                        "tzst",
                        "war",
                        "xz",
                        "zip",
                        "zst");
    }

    @Test
    void newUnArchiverReturnsFreshInstance() {
        assertThat(providers())
                .allSatisfy(provider -> assertThat(provider.newUnArchiver())
                        .as(provider.getName())
                        .isNotNull()
                        .isNotSameAs(provider.newUnArchiver()));
    }

    @Test
    void describesDestination() {
        assertThat(provider("zip").descriptor().destination()).isSameAs(Destination.DIRECTORY);
        assertThat(provider("gzip").descriptor().destination()).isSameAs(Destination.FILE);
    }
}
