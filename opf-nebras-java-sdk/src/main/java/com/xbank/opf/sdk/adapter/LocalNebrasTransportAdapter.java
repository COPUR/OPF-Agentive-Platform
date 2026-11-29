package com.xbank.opf.sdk.adapter;

import com.xbank.opf.sdk.port.NebrasResponse;
import com.xbank.opf.sdk.port.NebrasTransportPort;

import java.util.Map;
import java.util.UUID;

/**
 * Default local mock transport adapter preserving offline/sandbox execution for the 2-arg NebrasClient constructor.
 */
public class LocalNebrasTransportAdapter implements NebrasTransportPort {

    @Override
    public NebrasResponse send(String httpMethod, String endpointPath, String jsonPayload, Map<String, String> headers) {
        String intentId = "INTENT_ID_" + UUID.randomUUID();
        String responseBody = "{\"intentId\":\"" + intentId + "\",\"status\":\"ACCEPTED\"}";
        return new NebrasResponse(201, intentId, responseBody);
    }
}
