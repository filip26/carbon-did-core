package com.apicatalog.did.service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.apicatalog.did.DidDocument;
import com.apicatalog.did.DidUrl;

/**
 * Represents a service entry in a DID Document, consisting of an identifier,
 * one or more types, and one or more service endpoints.
 * 
 * @see <a href="https://www.w3.org/TR/did-core/#services">DID Document
 *      service</a>.
 */
public interface Service {

    /**
     * Resolves a service identified by a DID URL.
     */
    @FunctionalInterface
    public interface Resolver {

        /**
         * @param url     the service URL
         * @param options resolution options
         * @return the resolved service, or empty if no service can be resolved
         */
        Optional<Service> resolveService(DidUrl url, Map<String, Object> options);
        // FIXME an exception or resolution error
    }

    /**
     * Finds a service in an existing DID Document.
     */
    @FunctionalInterface
    public interface Dereferencer {

        /**
         * @param document the DID Document to search
         * @param url      the service URL
         * @return the service, or empty if it cannot be found
         */
        Optional<Service> findService(DidDocument document, DidUrl url);
    }

    /**
     * Returns the identifier of this service.
     *
     * @return the service identifier
     */
    String id();

    /**
     * Returns the types of this service.
     *
     * @return the service types
     */
    Set<String> type();

    /**
     * Determines whether this service has at least one endpoint.
     *
     * @return {@code true} if at least one endpoint is present
     */
    boolean hasEndpoint();

    /**
     * Checks whether this service has the required properties: at least one
     * {@code type} value and at least one {@code serviceEndpoint} value.
     *
     * <p>
     * The service {@code id} is optional and is therefore not checked.
     * </p>
     *
     * @return {@code true} if the required properties are present
     */
    default boolean hasRequiredProperties() {
        return type() != null && !type().isEmpty() && hasEndpoint();
    }
}
