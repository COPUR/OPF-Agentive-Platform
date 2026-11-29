package com.xbank.opf.sdk.port;

import java.util.Map;

/**
 * Outbound transport port decoupling {@link com.xbank.opf.sdk.NebrasClient} from
 * concrete HTTP client implementations or local sandbox mocks.
 */
public interface NebrasTransportPort {

    NebrasResponse send(String httpMethod, String endpointPath, String jsonPayload, Map<String, String> headers);
}
