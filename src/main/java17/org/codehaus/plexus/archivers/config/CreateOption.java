package org.codehaus.plexus.archivers.config;

/**
 * Option for a single archive creation, passed to
 * {@link org.codehaus.plexus.archivers.ArchiveCreator#createArchive(java.nio.file.Path, CreateOption...)}.
 *
 * <p>Options describe how the target file is written, not what goes into the archive.
 * If several options of the same kind are passed, the last one wins.</p>
 *
 * @since 5.0.0
 */
public sealed interface CreateOption permits ArchiveCreation {}
