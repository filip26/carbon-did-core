package com.apicatalog.did.adapter;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.apicatalog.did.DidVocab;
import com.apicatalog.did.service.GenericService;

/**
 * Adapter for parsing generic DID services.
 *
 * <p>
 * Recognizes standard service properties and preserves additional properties
 * without interpreting their semantics.
 *
 * <p>
 * This adapter can serve as a fallback for service representations that do not
 * have a dedicated service adapter.
 *
 * @see GenericService
 * @see DidDocumentAdapter.ServiceAdapter
 */
public class GenericServiceAdapter implements DidDocumentAdapter.ServiceAdapter {

    /**
     * Creates a {@link GenericService} from a compacted service representation.
     *
     * @param context service context
     * @param service compacted service representation
     * @return parsed generic service
     */
    @Override
    public GenericService from(List<?> context, Map<String, ?> service) {

        String id = null;
        Set<String> type = null;

        Collection<?> endpoints = List.of();
        Map<String, Object> unmapped = new HashMap<>();

        for (var entry : service.entrySet()) {

            if (entry.getValue() == null) {
                continue;
            }

            switch (entry.getKey()) {
            case DidVocab.KEY_ID -> id = EntryAdapter.url(entry);
            case DidVocab.KEY_TYPE -> type = EntryAdapter.setOfStrings(entry);
            case DidVocab.KEY_SERVICE_ENDPOINT -> endpoints = EntryAdapter.toCollection(entry);
            default -> unmapped.put(entry.getKey(), entry.getValue());
            }
        }
        return new GenericService(id, type, endpoints, unmapped);
    }
}
