package org.codehaus.plexus.archivers.config;

import java.io.IOException;
import java.io.InputStream;

@FunctionalInterface
public interface ContentSupplier {
    InputStream open() throws IOException;
}
