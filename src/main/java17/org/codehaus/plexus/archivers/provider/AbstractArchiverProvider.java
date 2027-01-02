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

package org.codehaus.plexus.archivers.provider;

import org.codehaus.plexus.archiver.Archiver;

/**
 * Base implementation that keeps unconfigured archiver creation internal to service providers.
 *
 * @since 5.0.0
 */
public abstract non-sealed class AbstractArchiverProvider implements ArchiverProvider {

    /** @return a new archiver instance for this format, never shared */
    protected abstract Archiver createArchiver();

    @Override
    public final Archiver newArchiver() {
        return createArchiver();
    }

    /** @return the description of this format; see {@link ArchiverProviderDescriptor.TimestampStorage} */
    protected abstract ArchiverProviderDescriptor createDescriptor();

    @Override
    public final ArchiverProviderDescriptor descriptor() {
        return createDescriptor();
    }
}
