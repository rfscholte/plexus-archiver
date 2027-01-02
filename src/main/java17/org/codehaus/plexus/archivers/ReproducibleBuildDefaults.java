package org.codehaus.plexus.archivers;

import java.util.Comparator;

/**
 * Neutral values used by a reproducible build for every setting the user did not adjust.
 * They are not recommendations; they only remove build-machine dependent data.
 *
 * Used by {@link ConfiguringArchiverFactory} for every reproducible build setting that is not adjusted.
 */
final class ReproducibleBuildDefaults {

    static final Comparator<String> FILENAME_COMPARATOR = Comparator.naturalOrder();
    static final int UID = 0;
    static final String USER_NAME = "root";
    static final int GID = 0;
    static final String GROUP_NAME = "root";

    private ReproducibleBuildDefaults() {}
}
