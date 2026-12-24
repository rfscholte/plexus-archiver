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

/**
 * Service provider interface for archive formats.
 * <p>
 * Implementations extend {@link org.codehaus.plexus.archivers.provider.AbstractArchiverProvider} or
 * {@link org.codehaus.plexus.archivers.provider.AbstractUnArchiverProvider} and are registered through
 * {@link java.util.ServiceLoader}. A provider is selected when its name matches the file extension of the
 * archive.
 * <p>
 * Providers are looked up with the context class loader by default, or with the {@link java.lang.ClassLoader}
 * or {@link java.lang.ModuleLayer} passed to {@link org.codehaus.plexus.archivers.Archivers}.
 *
 * @since 5.0.0
 */
package org.codehaus.plexus.archivers.provider;
