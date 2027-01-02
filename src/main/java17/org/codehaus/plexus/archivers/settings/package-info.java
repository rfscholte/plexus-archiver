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
 * Settings: mutable forms that describe a single archive operation.
 * <p>
 * A settings instance is never created by the user. It is handed to the {@code Consumer} callback of a
 * configurer, which fills it in with values from {@link org.codehaus.plexus.archivers.config}.
 * Every setting is optional: a setting that is not set keeps the default of the underlying archive format.
 * <ul>
 *   <li>{@link org.codehaus.plexus.archivers.settings.ArchiverSettings}: what goes into an archive and how.</li>
 *   <li>{@link org.codehaus.plexus.archivers.settings.ResourceEmitSettings}: how the entries of a single
 *       resource scan are written.</li>
 *   <li>{@link org.codehaus.plexus.archivers.settings.ReproducibleBuildSettings}: settings for reproducible
 *       archives.</li>
 *   <li>{@link org.codehaus.plexus.archivers.settings.UnArchiverSettings}: where an archive is extracted and which entries are extracted.</li>
 * </ul>
 *
 * @see org.codehaus.plexus.archivers.ArchiverConfigurer
 * @see org.codehaus.plexus.archivers.UnArchiverConfigurer
 * @since 5.0.0
 */
package org.codehaus.plexus.archivers.settings;
