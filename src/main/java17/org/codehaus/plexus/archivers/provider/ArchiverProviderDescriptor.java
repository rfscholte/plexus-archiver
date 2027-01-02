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

/**
 * Immutable description of how a provider's format behaves. Not configurable by users.
 *
 * @since 5.0.0
 */
public sealed interface ArchiverProviderDescriptor permits DefaultArchiverProviderDescriptor {

    /** @return how the format stores entry times */
    TimestampStorage timestampStorage();

    /** @return a builder; all properties are required */
    static Builder builder() {
        return new DefaultArchiverProviderDescriptor.DefaultBuilder();
    }

    /** How a format stores the last-modified time of its entries. */
    sealed interface TimestampStorage
            permits TimestampStorage.LocalTime,
                    TimestampStorage.Utc,
                    TimestampStorage.FileSystem,
                    TimestampStorage.None {

        final class LocalTime implements TimestampStorage {
            LocalTime() {}
        }

        final class Utc implements TimestampStorage {
            Utc() {}
        }

        final class FileSystem implements TimestampStorage {
            FileSystem() {}
        }

        final class None implements TimestampStorage {
            None() {}
        }

        /**
         * Local wall-clock time without zone (zip, jar, war, ear, rar). The requested time is corrected for the
         * default time zone, so the archive is identical on every build machine.
         */
        TimestampStorage LOCAL_TIME = new LocalTime();
        /** Absolute instant (tar family). Stored as requested. */
        TimestampStorage UTC = new Utc();
        /** Not an archive; the time becomes the file modification time (dir). Stored as requested. */
        TimestampStorage FILE_SYSTEM = new FileSystem();
        /** No entry time (gzip, bzip2, xz, zstd, snappy). The requested time is ignored. */
        TimestampStorage NONE = new None();
    }

    sealed interface Builder permits DefaultArchiverProviderDescriptor.DefaultBuilder {
        Builder timestampStorage(TimestampStorage timestampStorage);

        ArchiverProviderDescriptor build();
    }
}
