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
 * Configuration values: immutable values that describe <em>what</em> an archive operation should do.
 * <p>
 * These types have no state that changes over time and can be shared and reused between operations.
 * They are passed to the settings in {@link org.codehaus.plexus.archivers.settings}. Examples:
 * <ul>
 *   <li>resource selection: {@link org.codehaus.plexus.archivers.config.ResourceScan},
 *       {@link org.codehaus.plexus.archivers.config.NamePatternBuilder} and
 *       {@link org.codehaus.plexus.archivers.config.NameMatcher};</li>
 *   <li>policies: {@link org.codehaus.plexus.archivers.config.DuplicateHandling},
 *       {@link org.codehaus.plexus.archivers.config.PermissionPolicy} and
 *       {@link org.codehaus.plexus.archivers.config.ArchiverFinalizationPolicy};</li>
 *   <li>permissions: {@link org.codehaus.plexus.archivers.config.FilePermissions},
 *       {@link org.codehaus.plexus.archivers.config.FileMode} and
 *       {@link org.codehaus.plexus.archivers.config.DirectoryMode}.</li>
 *   <li>options: {@link org.codehaus.plexus.archivers.config.CreateOption},
 *       {@link org.codehaus.plexus.archivers.config.ExtractOption},
 *       {@link org.codehaus.plexus.archivers.config.DirectoryScanOption},
 *       {@link org.codehaus.plexus.archivers.config.ArchiveScanOption}.</li>
 * </ul>
 *
 * @since 5.0.0
 */
package org.codehaus.plexus.archivers.config;
