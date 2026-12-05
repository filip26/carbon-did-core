package com.apicatalog.did.method;

import java.time.Instant;
import java.util.List;

import com.apicatalog.did.Did;
import com.apicatalog.did.DidUrl;

/**
 * Represents a Multikey verification method.
 *
 * <p>
 * A Multikey may contain a public key, a private key, or both. Key values are
 * stored as multicodec-encoded byte arrays.
 *
 * @param id         verification method identifier
 * @param type       verification method type
 * @param controller DID controlling the verification method
 * @param expires    expiration time, or {@code null}
 * @param revoked    revocation time, or {@code null}
 * @param publicKey  multicodec-encoded public key, or {@code null}
 * @param secretKey  multicodec-encoded private key, or {@code null}
 */
public record MultiKey(
        DidUrl id,
        String type,
        Did controller,
        Instant expires,
        Instant revoked,
        byte[] publicKey,
        byte[] secretKey) implements VerificationMethod {

    /** Multikey verification method type URI. */
    public static final String TYPE = "https://w3id.org/security#Multikey";

    /** Multikey verification method type name. */
    public static final String TYPE_NAME = "Multikey";

    /**
     * Checks whether the Multikey verification method type is defined by the given
     * JSON-LD context.
     *
     * @param context JSON-LD context entries
     * @return {@code true} if the context defines the Multikey type, {@code false}
     *         otherwise
     */
    public static boolean isDefinedBy(List<?> context) {
        return context.contains("https://www.w3.org/ns/did/v1.1rc1")
                || context.contains("https://w3id.org/security/multikey/v1");
    }
}
