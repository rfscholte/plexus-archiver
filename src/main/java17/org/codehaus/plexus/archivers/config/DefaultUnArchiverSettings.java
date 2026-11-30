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

package org.codehaus.plexus.archivers.config;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archivers.provider.UnArchiverProviderDescriptor;
import org.codehaus.plexus.archivers.provider.UnArchiverProviderDescriptor.Destination;
import org.codehaus.plexus.components.io.filemappers.FileMapper;
import org.codehaus.plexus.components.io.fileselectors.FileSelector;

/**
 * Applies the configuration to the applied unarchiver
 * 
 * @Since 5.0.0
 */
final class DefaultUnArchiverSettings implements UnArchiverSettings {

	private Optional<Path> destinationDirectory = Optional.empty();
	private Optional<ExistingFileHandling> existingFileHandling = Optional.empty();
	private Optional<List<FileMapper>> fileMappers = Optional.empty();
	private Optional<List<FileSelector>> fileSelectors = Optional.empty();
	private Optional<PermissionHandling> permissionHandling = Optional.empty();
	
	@Override
    public void setDestinationDirectory(Path destinationDirectory) {
		this.destinationDirectory = Optional.of(destinationDirectory);
    }

    @Override
    public void setExistingFileHandling(ExistingFileHandling existingFileHandling) {
    	this.existingFileHandling = Optional.of(existingFileHandling);
    }

    @Override
    public void setFileMappers(List<FileMapper> fileMappers) {
    	this.fileMappers = Optional.of(fileMappers);
    }

    @Override
    public void setFileSelectors(List<FileSelector> fileSelectors) {
    	this.fileSelectors = Optional.of(fileSelectors);
    }

    @Override
    public void setPermissionHandling(PermissionHandling permissionHandling) {
    	this.permissionHandling = Optional.of(permissionHandling);
    }
    
    UnArchiverApplier apply(UnArchiverProviderDescriptor descriptor) {
    	return unarchiver -> {
        	destinationDirectory.map(Path::toFile).ifPresent(p -> {
        		if(descriptor.destination() == Destination.FILE) {
        			unarchiver.setDestFile(p);
        		} else if(descriptor.destination() == Destination.DIRECTORY) {
        			unarchiver.setDestDirectory(p);       			
        		} else {
        			throw new IncompatibleClassChangeError();
        		}
        	});
        	existingFileHandling.map(h -> h == ExistingFileHandling.OVERWRITE).ifPresent(unarchiver::setOverwrite);
        	fileMappers.ifPresent(l -> unarchiver.setFileMappers(List.copyOf(l).toArray(FileMapper[]::new)));
        	fileSelectors.ifPresent(l -> unarchiver.setFileSelectors(List.copyOf(l).toArray(FileSelector[]::new)));
        	permissionHandling.map(h -> h == PermissionHandling.IGNORE).ifPresent(unarchiver::setIgnorePermissions);
    	};
    }
}
