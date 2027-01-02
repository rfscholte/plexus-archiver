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
package org.codehaus.plexus.archivers.settings;

import java.nio.file.attribute.FileTime;
import java.util.Comparator;

/**
 * Collects adjustments for a reproducible build, which removes data from the archive that depends on the build
 * machine. Settings that are not adjusted are decided by the library.
 *
 * <p>File permissions are not part of these settings: they decide how extracted files can be used, which matters
 * for every archive. Use {@link ArchiverSettings#setPermissionPolicy(PermissionPolicy)}; a fixed
 * {@link PermissionPolicy#modes(FileMode, DirectoryMode)} gives fully reproducible permissions.</p>
 *
 * <p>Single-valued settings; last call wins.</p>
 *
 * @since 5.0.0
 */
public interface ReproducibleBuildSettings {

    /** Sets the order of entries found when scanning directories. */
    void setFilenameComparator(Comparator<String> filenameComparator);

    /**
     * Sets the last-modified time of all entries. The time is stored the same way regardless of the build machine's
     * time zone. Ignored by formats that store no entry time.
     */
    void setOverrideLastModifiedTime(FileTime fileTime);

    /** Sets the uid of all entries. Ignored by formats without ownership metadata. */
    void setOverrideUid(int uid);

    /** Sets the user name of all entries. Ignored by formats without ownership metadata. */
    void setOverrideUserName(String userName);

    /** Sets the gid of all entries. Ignored by formats without ownership metadata. */
    void setOverrideGid(int gid);

    /** Sets the group name of all entries. Ignored by formats without ownership metadata. */
    void setOverrideGroupName(String groupName);
}
