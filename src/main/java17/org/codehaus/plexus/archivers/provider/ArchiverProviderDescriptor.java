package org.codehaus.plexus.archivers.provider;

public sealed interface ArchiverProviderDescriptor permits DefaultArchiverProviderDescriptor {

    TimestampStorage timestampStorage();

    static Builder builder() {
        return new DefaultArchiverProviderDescriptor.DefaultBuilder();
    }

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

        /** Entry time stored as local wall-clock time (zip family); must be normalized. */
        TimestampStorage LOCAL_TIME = new LocalTime();
        /** Entry time stored as an absolute instant (tar family). */
        TimestampStorage UTC = new Utc();
        /** No archive; the time is written as file modification time (dir). */
        TimestampStorage FILE_SYSTEM = new FileSystem();
        /** The format stores no entry timestamp (single-file compressors). */
        TimestampStorage NONE = new None();
    }

    sealed interface Builder permits DefaultArchiverProviderDescriptor.DefaultBuilder {
        Builder timestampStorage(TimestampStorage timestampStorage);

        ArchiverProviderDescriptor build();
    }
}
