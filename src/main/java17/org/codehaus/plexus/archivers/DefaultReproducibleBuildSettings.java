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
package org.codehaus.plexus.archivers;

import java.nio.file.attribute.FileTime;
import java.util.Comparator;

import org.codehaus.plexus.archivers.settings.ReproducibleBuildSettings;

final class DefaultReproducibleBuildSettings implements ReproducibleBuildSettings {

    private Comparator<String> filenameComparator;
    private Integer overrideGid;
    private String overrideGroupName;
    private FileTime overrideLastModifiedTime;
    private Integer overrideUid;
    private String overrideUserName;

    @Override
    public void setFilenameComparator(Comparator<String> filenameComparator) {
        this.filenameComparator = filenameComparator;
    }

    @Override
    public void setOverrideGid(int gid) {
        this.overrideGid = gid;
    }

    @Override
    public void setOverrideLastModifiedTime(FileTime fileTime) {
        this.overrideLastModifiedTime = fileTime;
    }

    @Override
    public void setOverrideUid(int uid) {
        this.overrideUid = uid;
    }

    @Override
    public void setOverrideUserName(String userName) {
        this.overrideUserName = userName;
    }

    @Override
    public void setOverrideGroupName(String groupName) {
        this.overrideGroupName = groupName;
    }

    Comparator<String> filenameComparator() {
        return filenameComparator;
    }

    Integer overrideGid() {
        return overrideGid;
    }

    String overrideGroupName() {
        return overrideGroupName;
    }

    FileTime overrideLastModifiedTime() {
        return overrideLastModifiedTime;
    }

    Integer overrideUid() {
        return overrideUid;
    }

    String overrideUserName() {
        return overrideUserName;
    }
}
