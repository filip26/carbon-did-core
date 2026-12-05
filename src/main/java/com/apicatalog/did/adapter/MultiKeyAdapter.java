package com.apicatalog.did.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import com.apicatalog.did.Did;
import com.apicatalog.did.DidUrl;
import com.apicatalog.did.DidVocab;
import com.apicatalog.did.method.MultiKey;

/**
 * Adapter for parsing {@link MultiKey} verification methods.
 *
 * <p>
 * Decodes public and private keys from their multibase representations and
 * optionally validates their multicodec values.
 *
 * @see MultiKey
 * @see DidDocumentAdapter.MethodAdapter
 */
public class MultiKeyAdapter implements DidDocumentAdapter.MethodAdapter {

    private final String typeName;
    private final Function<String, byte[]> multibaseDecoder;
    private final Predicate<byte[]> isPublicKeySupported;
    private final Predicate<byte[]> isPrivateKeySupported;

    /**
     * Creates an adapter for the standard {@link MultiKey} type.
     *
     * @param multibaseDecoder multibase decoder
     */
    public MultiKeyAdapter(Function<String, byte[]> multibaseDecoder) {
        this(MultiKey.TYPE_NAME, multibaseDecoder);
    }

    /**
     * Creates an adapter for a custom verification method type.
     *
     * @param typeName         verification method type name
     * @param multibaseDecoder multibase decoder
     */
    public MultiKeyAdapter(String typeName, Function<String, byte[]> multibaseDecoder) {
        this(typeName, multibaseDecoder, _ -> true, _ -> true);
    }

    /**
     * Creates an adapter with configurable type and multicodec validation.
     *
     * @param typeName            verification method type name
     * @param multibaseDecoder    multibase decoder
     * @param isPublicKeyAccepted predicate determining whether a decoded public
     *                            key's multicodec is supported
     * @param isPublicKeyAccepted predicate determining whether a decoded private
     *                            key's multicodec is supported
     */
    public MultiKeyAdapter(
            String typeName,
            Function<String, byte[]> multibaseDecoder,
            Predicate<byte[]> isPublicKeySupported,
            Predicate<byte[]> isPrivateKeySupported) {

        this.typeName = Objects.requireNonNull(typeName, "typeName");
        this.multibaseDecoder = Objects.requireNonNull(multibaseDecoder, "multibaseDecoder");
        this.isPublicKeySupported = Objects.requireNonNull(isPublicKeySupported, "isPublicKeyCodecSupported");
        this.isPrivateKeySupported = Objects.requireNonNull(isPrivateKeySupported, "isPrivateKeyCodecSupported");
    }

    /**
     * Creates a {@link MultiKey} verification method from a compacted object.
     *
     * @param context   the method context
     * @param compacted compacted verification method representation
     * @return parsed verification method
     * @throws NullPointerException     if {@code compacted} is {@code null}
     * @throws IllegalArgumentException if the type, property value, or multicodec
     *                                  is invalid or unsupported
     */
    public MultiKey from(List<?> context, Map<String, ?> compacted) {

        DidUrl id = null;
        Did controller = null;

        Instant expires = null;
        Instant revoked = null;

        byte[] publicKey = null;
        byte[] privateKey = null;

        for (var entry : compacted.entrySet()) {

            if (entry.getValue() == null) {
                continue;
            }

            switch (entry.getKey()) {
            case DidVocab.KEY_ID -> id = EntryAdapter.didUrl(entry);
            case DidVocab.KEY_TYPE -> {
                if (!typeName.equals(entry.getValue())) {
                    throw new IllegalArgumentException(
                            "Expected type '" + MultiKey.TYPE_NAME + "' but found '" + entry.getValue() + '\'');
                }
            }
            case DidVocab.KEY_CONTROLLER ->
                controller = EntryAdapter.did(entry);
            case DidVocab.KEY_EXPIRES ->
                expires = EntryAdapter.instant(entry);
            case DidVocab.KEY_REVOKED ->
                revoked = EntryAdapter.instant(entry);
            case DidVocab.KEY_PUBLIC_KEY_MULTIBASE ->
                publicKey = EntryAdapter.mulicodecKey(entry, multibaseDecoder, isPublicKeySupported);
            case DidVocab.KEY_SECRET_KEY_MULTIBASE ->
                privateKey = EntryAdapter.mulicodecKey(entry, multibaseDecoder, isPrivateKeySupported);

            default -> throw new IllegalArgumentException(
                    "Unsupported property: " + entry.getKey());
            }
        }

        return new MultiKey(
                id,
                typeName,
                controller,
                expires,
                revoked,
                publicKey,
                privateKey);
    }
}