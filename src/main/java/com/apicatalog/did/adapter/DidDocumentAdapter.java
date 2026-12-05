package com.apicatalog.did.adapter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.Predicate;

import com.apicatalog.did.Did;
import com.apicatalog.did.DidDocument;
import com.apicatalog.did.DidDocument.Relationship;
import com.apicatalog.did.DidVocab;
import com.apicatalog.did.method.VerificationMethod;
import com.apicatalog.did.service.Service;

public final class DidDocumentAdapter {

    @FunctionalInterface
    public interface MethodAdapter {
        VerificationMethod from(List<?> context, Map<String, ?> method);
    }

    @FunctionalInterface
    public interface ServiceAdapter {
        Service from(List<?> context, Map<String, ?> method);
    }

    public static final String ANY_SERVICE_TYPE = "*";

    private final Predicate<List<?>> isAccepted;

    private final Map<String, Entry<Predicate<List<?>>, MethodAdapter>> methodAdapters;
    private final Map<String, Entry<Predicate<List<?>>, ServiceAdapter>> serviceAdapters;

    private DidDocumentAdapter(
            Predicate<List<?>> isAccepted,
            Map<String, Entry<Predicate<List<?>>, MethodAdapter>> methodAdapters,
            Map<String, Entry<Predicate<List<?>>, ServiceAdapter>> serviceAdapters) {
        this.isAccepted = isAccepted;
        this.methodAdapters = methodAdapters;
        this.serviceAdapters = serviceAdapters;
    }

    public DidDocument from(Did did, Map<String, ?> document) {

        Objects.requireNonNull(did);
        Objects.requireNonNull(document);

        var context = contexts(document);

        if (!isAccepted.test(context)) {
            throw new IllegalArgumentException();
        }

        if (!did.toString().equals(document.get(DidVocab.KEY_ID))) {
            throw new IllegalArgumentException();
        }

        var builder = DidDocument.newBuilder(did);

        for (var entry : document.entrySet()) {

            switch (entry.getKey()) {
            case DidVocab.KEY_ID, "@context":
                break;

            case DidVocab.KEY_AUTHENTICATION,
                    DidVocab.KEY_VERIFICATION_METHOD,
                    DidVocab.KEY_ASSERTION_METHOD,
                    DidVocab.KEY_KEY_AGREEMENT,
                    DidVocab.KEY_CAPABILITY_INVOCATION,
                    DidVocab.KEY_CAPABILITY_DELEGATION:

                for (var method : EntryAdapter.toCollection(entry)) {

                    var rel = Relationship.from(entry.getKey());

                    if (method instanceof String stringValue) {
                        builder.reference(rel, stringValue);

                    } else if (method instanceof Map mapValue) {

                        var methodType = mapValue.get(DidVocab.KEY_TYPE);

                        if (methodType == null) {
                            throw new IllegalArgumentException(
                                    "Required verification method type is missing: " + mapValue);
                        }

                        var methodAdapter = methodAdapters.get(methodType);

                        if (methodAdapter == null) {
                            throw new IllegalArgumentException(
                                    "No adapter is configured for verification method type: " + methodType);
                        }

                        if (!methodAdapter.getKey().test(context)) {
                            throw new IllegalArgumentException(
                                    "The context " + context + " does not support the method type " + methodType);
                        }

                        if (mapValue.get(DidVocab.KEY_ID) instanceof String idValue && idValue.startsWith("#")) {

                            var mapClone = HashMap.<String, Object>newHashMap(mapValue.size());
                            mapClone.putAll(mapValue);
                            mapClone.put(DidVocab.KEY_ID, did.toString() + idValue);

                            builder.method(rel, methodAdapter.getValue().from(context, mapClone));

                        } else {
                            builder.method(rel, methodAdapter.getValue().from(context, mapValue));
                        }

                    } else {
                        throw new IllegalArgumentException();
                    }
                }
                break;

            case DidVocab.KEY_SERVICE:
                var services = EntryAdapter.toCollection(entry);
                if (!services.isEmpty()) {
                    var serviceContainer = new ArrayList<Service>(services.size());
                    for (var service : services) {
                        if (service instanceof Map mapValue) {

                            var serviceType = mapValue.get(DidVocab.KEY_TYPE);

                            if (serviceType == null) {
                                throw new IllegalArgumentException();
                            }

                            if (!(serviceType instanceof String)) {
                                throw new IllegalArgumentException(
                                        "Only services with one type are supported by this implementation, was "
                                                + serviceType);
                            }

                            var serviceAdapter = serviceAdapters.get(serviceType);

                            if (serviceAdapter == null) {
                                serviceAdapter = serviceAdapters.get(ANY_SERVICE_TYPE);
                            }

                            if (serviceAdapter == null) {
                                throw new IllegalArgumentException(
                                        "No adapter is configured for service type '" + serviceType + "'.");
                            }

                            if (!serviceAdapter.getKey().test(context)) {
                                throw new IllegalArgumentException();
                            }

                            serviceContainer.add(serviceAdapter.getValue().from(context, mapValue));

                        } else {
                            throw new IllegalArgumentException();
                        }
                    }
                    builder.service(serviceContainer);
                }
                break;

            case DidVocab.KEY_CONTROLLER:
                var controllers = EntryAdapter.toCollection(entry);
                if (!controllers.isEmpty()) {
                    var controllerContainer = new ArrayList<Did>(controllers.size());
                    for (var controller : controllers) {
                        if (controller instanceof String stringValue) {
                            controllerContainer.add(Did.parse(stringValue));

                        } else {
                            throw new IllegalArgumentException();
                        }
                    }
                    builder.controller(controllerContainer);
                }
                break;

            case DidVocab.KEY_ALSO_KNOWN_AS:
                builder.alsoKnownAs(EntryAdapter.listOfStrings(entry));
                break;

            default:
                throw new IllegalArgumentException("Unrecognized DID document property '" + entry.getKey() + "'.");
            }
        }

        return builder.build();
    }

    /**
     * Extracts the JSON-LD {@code @context} value from a document.
     *
     * <p>
     * Accepts a single string, a single map, or a collection containing strings and
     * maps. Returns an empty list if {@code @context} is absent or {@code null}.
     *
     * @param document the document containing the {@code @context} entry
     * @return a list of context strings and maps
     * @throws IllegalArgumentException if {@code @context} has an unsupported type
     *                                  or its collection contains unsupported
     *                                  elements
     */
    private static List<?> contexts(Map<String, ?> document) {
        return switch (document.get(DidVocab.KEY_CONTEXT)) {
        case Collection<?> col -> {
            var result = new ArrayList<>(col.size());

            for (var item : col) {
                if (item instanceof String || item instanceof Map<?, ?>) {
                    result.add(item);
                } else {
                    throw new IllegalArgumentException(
                            "The @context collection contains invalid elements: expected strings or maps");
                }
            }

            yield result;
        }
        case String context -> List.of(context);
        case Map<?, ?> context -> List.of(context);
        case null -> List.of();
        default -> throw new IllegalArgumentException(
                "Invalid @context type: expected a string, map, or collection of strings and maps");
        };
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private Predicate<List<?>> isAccepted;

        private Map<String, Entry<Predicate<List<?>>, MethodAdapter>> methodAdapters;
        private Map<String, Entry<Predicate<List<?>>, ServiceAdapter>> serviceAdapters;

        public Builder context(Predicate<List<?>> accepts) {
            this.isAccepted = accepts;
            this.methodAdapters = null;
            this.serviceAdapters = null;
            return this;
        }

        public Builder method(String typeName, Predicate<List<?>> context, MethodAdapter adapter) {
            if (methodAdapters == null) {
                methodAdapters = new HashMap<>();
            }
            methodAdapters.put(typeName, Map.entry(context, adapter));
            return this;
        }

        public Builder service(String typeName, Predicate<List<?>> context, ServiceAdapter adapter) {
            if (serviceAdapters == null) {
                serviceAdapters = new HashMap<>();
            }
            serviceAdapters.put(typeName, Map.entry(context, adapter));
            return this;
        }

        public Builder genericServiceAdapter() {
            return service(ANY_SERVICE_TYPE,
                    _ -> true, // any context is accepted to get generic service
                    new GenericServiceAdapter());
        }

        public DidDocumentAdapter build() {

            if (methodAdapters.isEmpty() && serviceAdapters.isEmpty()) {
                throw new IllegalArgumentException();
            }

            return new DidDocumentAdapter(
                    isAccepted,
                    methodAdapters != null
                            ? Map.copyOf(methodAdapters)
                            : Map.of(),
                    serviceAdapters != null
                            ? Map.copyOf(serviceAdapters)
                            : Map.of());
        }
    }
}
