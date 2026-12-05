package com.apicatalog.did;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.apicatalog.did.adapter.DidDocumentAdapter;
import com.apicatalog.did.adapter.JsonWebKeyAdapter;
import com.apicatalog.did.adapter.MultiKeyAdapter;
import com.apicatalog.did.method.JsonWebKey;
import com.apicatalog.did.method.MultiKey;
import com.apicatalog.multibase.Multibase;
import com.apicatalog.multibase.MultibaseDecoder;
import com.apicatalog.multicodec.codec.KeyCodec;
import com.apicatalog.tree.io.Tree;
import com.apicatalog.tree.io.jackson.Jackson2Parser;
import com.fasterxml.jackson.core.JsonFactory;

class DidDocumentAdapterTest {

    static final DidDocumentAdapter DOCUMENT_ADAPTER = DidDocumentAdapter.builder()
            .context(DidDocument::isDefinedBy)

            .method(MultiKey.TYPE_NAME,
                    MultiKey::isDefinedBy,
                    new MultiKeyAdapter(MultibaseDecoder.getInstance()::decode))

            // legacy support - reusing the same semantic but different type
            .method("Ed25519VerificationKey2020",
                    ctx -> ctx.contains("https://w3id.org/security/suites/ed25519-2020/v1"),
                    new MultiKeyAdapter(
                            "Ed25519VerificationKey2020",
                            Multibase.BASE_58_BTC::decode,
                            KeyCodec.ED25519_PUBLIC::isEncoded,
                            KeyCodec.ED25519_PRIVATE::isEncoded))

            .method(JsonWebKey.TYPE_NAME,
                    JsonWebKey::isDefinedBy,
                    new JsonWebKeyAdapter())

            // legacy support
            .method("JsonWebKey2020",
                    ctx -> ctx.contains("https://w3id.org/security/suites/jws-2020/v1"),
                    new JsonWebKeyAdapter("JsonWebKey2020"))

            // add generic service adapter fallback
            .genericServiceAdapter()

            .build();

    @ParameterizedTest(name = "{0}")
    @MethodSource({ "vectors" })
    void testRead(String uri, String resource) throws IOException {

        var did = Did.parse(uri);

        var doc = DOCUMENT_ADAPTER.from(did, read(DidDocumentAdapterTest.class.getResourceAsStream(resource)));
        assertNotNull(doc);
    }

    static final Map<String, ?> read(InputStream is) throws IOException {
        try (var parser = Jackson2Parser.newParser(
                Objects.requireNonNull(is),
                JsonFactory.builder().build())) {
            return Tree.read(parser);
        }
    }

    static final Stream<Arguments> vectors() {
        return Stream.of(
                Arguments.of(
                        "did:example:123456789abcdefghi",
                        "did-doc-1.json"));
    }
}
