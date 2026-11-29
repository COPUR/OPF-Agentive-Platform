package com.xbank.opf.sdk;

import com.xbank.opf.sdk.adapter.LocalDpopProofProviderAdapter;
import com.xbank.opf.sdk.adapter.LocalNebrasTransportAdapter;
import com.xbank.opf.sdk.domain.CarLeaseLoanRequest;
import com.xbank.opf.sdk.domain.SalaryBatchRequest;
import com.xbank.opf.sdk.mapper.NebrasIntentMapper;
import com.xbank.opf.sdk.port.DpopProofProviderPort;
import com.xbank.opf.sdk.port.NebrasResponse;
import com.xbank.opf.sdk.port.NebrasTransportPort;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class NebrasClient {

    public static final String SALARY_BATCH_ENDPOINT = "/open-banking/v3.1/pisp/salary-batches";
    public static final String CAR_LEASE_ENDPOINT = "/open-banking/v3.1/pisp/car-lease-payments";

    private final String clientId;
    private final String privateKeyPem;
    private final NebrasTransportPort transportPort;
    private final DpopProofProviderPort dpopProofProvider;

    /**
     * Backwards-compatible 2-arg constructor wired to local sandbox adapters.
     */
    public NebrasClient(String clientId, String privateKeyPem) {
        this(clientId, privateKeyPem, new LocalNebrasTransportAdapter(), new LocalDpopProofProviderAdapter());
    }

    /**
     * Hexagonal 4-arg constructor injecting transport and DPoP cryptographic ports.
     */
    public NebrasClient(
            String clientId,
            String privateKeyPem,
            NebrasTransportPort transportPort,
            DpopProofProviderPort dpopProofProvider
    ) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("clientId must not be blank");
        }
        if (privateKeyPem == null || privateKeyPem.isBlank()) {
            throw new IllegalArgumentException("privateKeyPem must not be blank");
        }
        this.clientId = clientId.trim();
        this.privateKeyPem = privateKeyPem;
        this.transportPort = Objects.requireNonNull(transportPort, "transportPort must not be null");
        this.dpopProofProvider = Objects.requireNonNull(dpopProofProvider, "dpopProofProvider must not be null");
    }

    /**
     * Executes a Salary Batch using Open Finance compliance.
     * Automatically generates a DPoP proof and delegates submission to {@link NebrasTransportPort}.
     */
    public String executeSalaryBatch(SalaryBatchRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        String jsonPayload = NebrasIntentMapper.mapToOpenFinanceIntent(request);
        return dispatchIntent(SALARY_BATCH_ENDPOINT, jsonPayload);
    }

    /**
     * Executes a Car Lease Loan Payment using Open Finance compliance.
     */
    public String executeCarLeasePayment(CarLeaseLoanRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        String jsonPayload = NebrasIntentMapper.mapToOpenFinanceIntent(request);
        return dispatchIntent(CAR_LEASE_ENDPOINT, jsonPayload);
    }

    private String dispatchIntent(String endpointPath, String jsonPayload) {
        String dpopToken = dpopProofProvider.generateProof("POST", endpointPath, clientId, privateKeyPem);
        if (dpopToken == null || dpopToken.isBlank()) {
            throw new IllegalStateException("DPoP proof provider returned blank token");
        }

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("DPoP", dpopToken);
        headers.put("X-FAPI-Client-Id", clientId);
        headers.put("X-Idempotency-Key", UUID.randomUUID().toString());

        NebrasResponse response = transportPort.send("POST", endpointPath, jsonPayload, Map.copyOf(headers));
        if (response == null || !response.isSuccess()) {
            int code = response == null ? -1 : response.statusCode();
            throw new IllegalStateException("Nebras gateway call failed with status " + code);
        }
        return response.requireIntentId();
    }
}
