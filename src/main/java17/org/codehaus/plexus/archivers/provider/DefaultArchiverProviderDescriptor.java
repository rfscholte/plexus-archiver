package org.codehaus.plexus.archivers.provider;

import java.util.Objects;

record DefaultArchiverProviderDescriptor(TimestampStorage timestampStorage) implements ArchiverProviderDescriptor {

    DefaultArchiverProviderDescriptor {
        Objects.requireNonNull(timestampStorage, "timestampStorage");
    }

    static final class DefaultBuilder implements Builder {

        private TimestampStorage timestampStorage;

        @Override
        public Builder timestampStorage(TimestampStorage timestampStorage) {
            this.timestampStorage = Objects.requireNonNull(timestampStorage, "timestampStorage");
            return this;
        }

        @Override
        public ArchiverProviderDescriptor build() {
            return new DefaultArchiverProviderDescriptor(timestampStorage);
        }
    }
}
