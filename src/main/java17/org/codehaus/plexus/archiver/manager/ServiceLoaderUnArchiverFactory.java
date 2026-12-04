package org.codehaus.plexus.archiver.manager;

import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archivers.provider.UnArchiverProvider;

class ServiceLoaderUnArchiverFactory implements UnArchiverFactory {

    private final UnArchiverProvider provider;

    ServiceLoaderUnArchiverFactory(UnArchiverProvider provider) {
        this.provider = provider;
    }

    @Override
    public UnArchiver create() {
        return provider.newUnArchiver();
    }
}
