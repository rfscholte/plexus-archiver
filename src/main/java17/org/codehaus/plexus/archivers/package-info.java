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
 * Entry point for creating and extracting archives.
 * <p>
 * {@link org.codehaus.plexus.archivers.Archivers} selects a provider based on the file extension of the archive.
 * The archive is created or extracted with the recipe described by a <em>configurer</em>:
 * {@link org.codehaus.plexus.archivers.ArchiverConfigurer} or
 * {@link org.codehaus.plexus.archivers.UnArchiverConfigurer}.
 * <p>
 * Packages are layered so that dependencies run in a single direction:
 * <ul>
 *   <li>{@code org.codehaus.plexus.archivers}: entry point and configurers.</li>
 *   <li>{@link org.codehaus.plexus.archivers.settings}: the mutable settings a configurer fills in.</li>
 *   <li>{@link org.codehaus.plexus.archivers.config}: the immutable configuration values used by those
 *       settings.</li>
 *   <li>{@link org.codehaus.plexus.archivers.provider}: the service provider interface for archive formats.</li>
 * </ul>
 *
 * <pre>{@code
 * Archivers.createArchiver(ArchiverConfigurer.config(settings ->
 *         settings.addResource(ResourceScan.fromDirectory(classes), emit -> {})))
 *     .createArchive(Path.of("target/app.jar"));
 *
 * ArchiverConfigurer configurer = ArchiverConfigurer
 *         .reproducible(rb -> rb.setOverrideLastModifiedTime(FileTime.from(Instant.ofEpochSecond(epoch))))
 *         .config(settings -> settings.addResources(ResourceScan.fromDirectory(Path.of("target/classes"))));
 * Archivers.createArchiver(configurer).createArchive(Path.of("target/app.jar"));
 *
 * Archivers.createUnArchiver(UnArchiverConfigurer.config(settings ->
 *         settings.setDestination(Path.of("target/extracted"))))
 *     .extractArchive(Path.of("app.zip"));
 * }</pre>
 *
 * @since 5.0.0
 */
package org.codehaus.plexus.archivers;
