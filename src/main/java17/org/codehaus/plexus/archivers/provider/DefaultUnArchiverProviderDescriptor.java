package org.codehaus.plexus.archivers.provider;

import java.util.Objects;

record DefaultUnArchiverProviderDescriptor(Destination destination) implements UnArchiverProviderDescriptor {

    DefaultUnArchiverProviderDescriptor {
        Objects.requireNonNull(destination, "destination");
    }

    static final class DefaultBuilder implements Builder {

        private Destination destination;

        @Override
        public Builder destination(Destination destination) {
            this.destination = Objects.requireNonNull(destination, "destination");
            return this;
        }

        @Override
        public UnArchiverProviderDescriptor build() {
            return new DefaultUnArchiverProviderDescriptor(destination);
        }
    }
}
