package org.codehaus.plexus.archivers.provider;

/**
 * Immutable description of how a provider's format behaves. Not configurable by users.
 *
 * @since 5.0.0
 */
public sealed interface UnArchiverProviderDescriptor permits DefaultUnArchiverProviderDescriptor {

    Destination destination();

    static Builder builder() {
        return new DefaultUnArchiverProviderDescriptor.DefaultBuilder();
    }

    sealed interface Destination permits Destination.File, Destination.Directory {
        final class File implements Destination {
            File() {}
        }

        final class Directory implements Destination {
            Directory() {}
        }

        Destination FILE = new File();
        Destination DIRECTORY = new Directory();
    }

    sealed interface Builder permits DefaultUnArchiverProviderDescriptor.DefaultBuilder {
        Builder destination(Destination destination);

        UnArchiverProviderDescriptor build();
    }
}
