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
