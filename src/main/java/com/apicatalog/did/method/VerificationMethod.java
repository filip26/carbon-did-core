package com.apicatalog.did.method;

import java.util.Map;
import java.util.Optional;

import com.apicatalog.did.Did;
import com.apicatalog.did.DidDocument;
import com.apicatalog.did.DidUrl;
import com.apicatalog.did.DidDocument.Relationship;

/**
 * Represents a verification method in a DID Document.
 *
 * @see <a href="https://www.w3.org/TR/did-core/#verification-methods"> DID
 *      Core: Verification Methods</a>
 */
public interface VerificationMethod {

    /**
     * Resolves a verification method from a DID URL.
     */
    @FunctionalInterface
    public interface Resolver {

        /**
         * Resolves a verification method.
         *
         * @param url          verification method DID URL
         * @param relationship verification relationship, if applicable
         * @param options      resolution options
         * @return resolved verification method, or empty if not found
         */
        Optional<VerificationMethod> resolveMethod(DidUrl url, Relationship rel, Map<String, Object> options);
        //FIXME exception or resolution error
    }

    /**
     * Finds a verification method in a DID Document.
     */
    @FunctionalInterface
    public interface Dereferencer {
        /**
         * Finds a verification method.
         *
         * @param document     DID Document
         * @param url          verification method DID URL
         * @param relationship verification relationship, if applicable
         * @return matching verification method, or empty if not found
         */
        Optional<VerificationMethod> findMethod(DidDocument document, DidUrl url, Relationship rel);
    }

    /**
     * Returns the unique identifier of this verification method.
     *
     * @return verification method DID URL
     */
    DidUrl id();

    /**
     * Returns the verification method type.
     *
     * @return verification method type
     */
    String type();

    /**
     * Returns the DID controlling this verification method.
     *
     * @return controller DID
     */
    Did controller();

    /**
     * Checks whether all required verification method properties are present.
     *
     * <p>
     * The required properties are {@code id}, {@code type}, and {@code controller}.
     *
     * @return {@code true} if all required properties are present
     */
    default boolean hasRequiredProperties() {
        return id() != null && type() != null && controller() != null;
    }
}
