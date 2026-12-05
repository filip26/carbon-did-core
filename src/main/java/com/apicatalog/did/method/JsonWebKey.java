package com.apicatalog.did.method;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import com.apicatalog.did.Did;
import com.apicatalog.did.DidUrl;

/**
 * Represents a JSON Web Key (JWK) verification method in accordance with the
 * W3C DID 1.1 specification.
 *
 * <p>
 * This record encapsulates cryptographic keys formatted as JSON Web Keys (RFC
 * 7517), enabling the representation of both public and private key material
 * along with decentralized identity metadata such as controller association and
 * lifecycle timestamps.
 * </p>
 *
 * @param id           The unique identifier of the verification method.
 * @param type
 * @param controller   The entity controlling this verification method.
 * @param expires      The timestamp when this key expires, or null if not
 *                     applicable.
 * @param revoked      The timestamp when this key was revoked, or null if not
 *                     applicable.
 * @param publicKeyJwk A map representing the public key properties in JWK
 *                     format.
 * @param secretKeyJwk A map representing the secret key properties in JWK
 *                     format.
 */
public record JsonWebKey(
        DidUrl id,
        String type,
        Did controller,
        Instant expires,
        Instant revoked,
        Map<String, ?> publicKeyJwk,
        Map<String, ?> secretKeyJwk) implements VerificationMethod {

    /** Verification method type. */
    public static final String TYPE = "https://w3id.org/security#JsonWebKey";

    /** Verification method type. */
    public static final String TYPE_NAME = "JsonWebKey";

    /**
     * Checks whether the JsonWebKey verification method type is defined by the
     * given JSON-LD context.
     *
     * @param context JSON-LD context entries
     * @return {@code true} if the context defines the JsonWebKey type,
     *         {@code false} otherwise
     */
    public static boolean isDefinedBy(List<?> context) {
        return context.contains("https://www.w3.org/ns/did/v1.1rc1")
                || context.contains("https://w3id.org/security/jwk/v1");
    }

}
