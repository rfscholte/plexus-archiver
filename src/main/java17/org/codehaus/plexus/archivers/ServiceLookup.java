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

import java.util.ServiceLoader;

@FunctionalInterface
interface ServiceLookup {

    <S> ServiceLoader<S> load(Class<S> service);

    static ServiceLookup of(ClassLoader classLoader) {
        return new ServiceLookup() {
            @Override
            public <S> ServiceLoader<S> load(Class<S> service) {
                return ServiceLoader.load(service, classLoader);
            }
        };
    }

    static ServiceLookup of(ModuleLayer layer) {
        return new ServiceLookup() {
            @Override
            public <S> ServiceLoader<S> load(Class<S> service) {
                return ServiceLoader.load(layer, service);
            }
        };
    }
}
