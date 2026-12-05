package com.apicatalog.did.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a generic DID service without imposing a specific endpoint model.
 *
 * <p>
 * Endpoint values may be strings or maps representing structured endpoint
 * descriptions. Properties not explicitly modeled by this implementation are
 * preserved in {@code unmapped}.
 *
 * @param id        service identifier; may be {@code null}
 * @param type      service type; must not be {@code null}
 * @param endpoints service endpoints; must not be {@code null}
 * @param unmapped  properties not explicitly modeled by this service; must not
 *                  be {@code null}
 */
public record GenericService(
        String id,
        Set<String> type,
        Collection<?> endpoints,
        Map<String, ?> unmapped) implements Service {

    /**
     * Creates a generic DID service.
     *
     * @throws NullPointerException if {@code type}, {@code endpoints}, or
     *                              {@code unmapped} is {@code null}
     */
    public GenericService {
        Objects.requireNonNull(type, "type");
        endpoints = List.copyOf(Objects.requireNonNull(endpoints, "endpoints"));
        unmapped = Map.copyOf(Objects.requireNonNull(unmapped, "unmapped"));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasEndpoint() {
        return !endpoints.isEmpty();
    }
}
