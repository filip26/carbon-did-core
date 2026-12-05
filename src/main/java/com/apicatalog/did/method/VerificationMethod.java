package com.apicatalog.did.method;

import java.util.Map;

import com.apicatalog.did.Did;
import com.apicatalog.did.DidDocument.Relationship;
import com.apicatalog.did.DidUrl;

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
         * @return resolved verification method
         */
        VerificationMethod resolveMethod(DidUrl url, Relationship rel, Map<String, Object> options);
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
