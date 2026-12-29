package org.codehaus.plexus.archivers.config;

/**
 * Option for a single archive extraction, passed to
 * {@link org.codehaus.plexus.archivers.ArchiveExtractor#extractArchive(java.nio.file.Path, java.nio.file.Path, ExtractOption...)}.
 *
 * <p>Options describe how the destination is written, not which entries are extracted.
 * If several options of the same kind are passed, the last one wins.</p>
 *
 * @since 5.0.0
 */
public sealed interface ExtractOption permits ExistingFileHandling, PermissionHandling {}
