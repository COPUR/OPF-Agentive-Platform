package com.xbank.opf.sdk;

import com.xbank.opf.sdk.adapter.HttpNebrasTransportAdapter;
import com.xbank.opf.sdk.domain.CarLeaseLoanRequest;
import com.xbank.opf.sdk.domain.SalaryBatchRequest;
import com.xbank.opf.sdk.port.DpopProofProviderPort;
import com.xbank.opf.sdk.port.NebrasResponse;
import com.xbank.opf.sdk.port.NebrasTransportPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

public class NebrasClientTest {

    @Test
    public void testClientSalaryBatch() {
        NebrasClient client = new NebrasClient("clientId", "privateKeyPem");
        SalaryBatchRequest req = new SalaryBatchRequest("123", 10, 1000.0);
        String intentId = client.executeSalaryBatch(req);
        assertNotNull(intentId);
        assertTrue(intentId.startsWith("INTENT_ID_"));
    }

    @Test
    public void testClientCarLease() {
        NebrasClient client = new NebrasClient("clientId", "privateKeyPem");
        CarLeaseLoanRequest req = new CarLeaseLoanRequest("L-123", "C-123", 500.0);
        String intentId = client.executeCarLeasePayment(req);
        assertNotNull(intentId);
        assertTrue(intentId.startsWith("INTENT_ID_"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testInjectedPortsReceivePayloadAndDpopHeaderForSalaryBatch() {
        NebrasTransportPort transportPort = Mockito.mock(NebrasTransportPort.class);
        DpopProofProviderPort dpopPort = Mockito.mock(DpopProofProviderPort.class);

        Mockito.when(dpopPort.generateProof("POST", NebrasClient.SALARY_BATCH_ENDPOINT, "tpp-client-9", "pem-secret"))
                .thenReturn("signed.dpop.jwt");
        Mockito.when(transportPort.send(eq("POST"), eq(NebrasClient.SALARY_BATCH_ENDPOINT), anyString(), anyMap()))
                .thenReturn(new NebrasResponse(201, "INTENT_ID_REAL_01", "{\"intentId\":\"INTENT_ID_REAL_01\"}"));

        NebrasClient client = new NebrasClient("tpp-client-9", "pem-secret", transportPort, dpopPort);
        String intentId = client.executeSalaryBatch(new SalaryBatchRequest("EMP-99", 5, 5000.0));

        assertEquals("INTENT_ID_REAL_01", intentId);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Map<String, String>> headersCaptor = ArgumentCaptor.forClass(Map.class);
        Mockito.verify(transportPort).send(
                eq("POST"),
                eq(NebrasClient.SALARY_BATCH_ENDPOINT),
                payloadCaptor.capture(),
                headersCaptor.capture()
        );
        assertTrue(payloadCaptor.getValue().contains("SALARY_BATCH"));
        Map<String, String> headers = headersCaptor.getValue();
        assertEquals("signed.dpop.jwt", headers.get("DPoP"));
        assertEquals("tpp-client-9", headers.get("X-FAPI-Client-Id"));
        assertEquals("application/json", headers.get("Content-Type"));
        assertNotNull(headers.get("X-Idempotency-Key"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testInjectedPortsPropagateDpopForCarLeaseAndRejectFailedHttpStatus() {
        NebrasTransportPort transportPort = Mockito.mock(NebrasTransportPort.class);
        DpopProofProviderPort dpopPort = Mockito.mock(DpopProofProviderPort.class);

        Mockito.when(dpopPort.generateProof("POST", NebrasClient.CAR_LEASE_ENDPOINT, "tpp-car", "pem-key"))
                .thenReturn("car.dpop.jwt");
        Mockito.when(transportPort.send(eq("POST"), eq(NebrasClient.CAR_LEASE_ENDPOINT), anyString(), anyMap()))
                .thenReturn(new NebrasResponse(401, null, "{\"error\":\"invalid_dpop_proof\"}"));

        NebrasClient client = new NebrasClient("tpp-car", "pem-key", transportPort, dpopPort);
        assertThrows(IllegalStateException.class,
                () -> client.executeCarLeasePayment(new CarLeaseLoanRequest("L-77", "C-88", 1200.0)));

        ArgumentCaptor<Map<String, String>> headersCaptor = ArgumentCaptor.forClass(Map.class);
        Mockito.verify(transportPort).send(eq("POST"), eq(NebrasClient.CAR_LEASE_ENDPOINT), anyString(), headersCaptor.capture());
        assertEquals("car.dpop.jwt", headersCaptor.getValue().get("DPoP"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testHttpNebrasTransportAdapterPropagatesHeadersAndParsesIntentId() throws Exception {
        HttpClient mockHttpClient = Mockito.mock(HttpClient.class);
        HttpResponse<String> mockHttpResponse = Mockito.mock(HttpResponse.class);
        Mockito.when(mockHttpResponse.statusCode()).thenReturn(201);
        Mockito.when(mockHttpResponse.body()).thenReturn("{\"intentId\":\"INTENT_ID_HTTP_99\"}");
        Mockito.when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockHttpResponse);

        HttpNebrasTransportAdapter adapter = new HttpNebrasTransportAdapter("https://nebras.cbuae.gov.ae", mockHttpClient);
        NebrasResponse response = adapter.send(
                "POST",
                NebrasClient.SALARY_BATCH_ENDPOINT,
                "{\"intent\":\"DOMESTIC_PAYMENT\"}",
                Map.of("DPoP", "hdr.pay.sig", "X-FAPI-Client-Id", "tpp-1")
        );

        assertTrue(response.isSuccess());
        assertEquals("INTENT_ID_HTTP_99", response.intentId());

        ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
        Mockito.verify(mockHttpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));
        HttpRequest sent = requestCaptor.getValue();
        assertEquals("https://nebras.cbuae.gov.ae/open-banking/v3.1/pisp/salary-batches", sent.uri().toString());
        assertEquals("hdr.pay.sig", sent.headers().firstValue("DPoP").orElse(null));
    }

    @Test
    public void testConstructorRejectsNullPortsAndBlankCredentials() {
        NebrasTransportPort transportPort = Mockito.mock(NebrasTransportPort.class);
        DpopProofProviderPort dpopPort = Mockito.mock(DpopProofProviderPort.class);

        assertThrows(IllegalArgumentException.class, () -> new NebrasClient(" ", "pem", transportPort, dpopPort));
        assertThrows(NullPointerException.class, () -> new NebrasClient("cid", "pem", null, dpopPort));
        assertThrows(NullPointerException.class, () -> new NebrasClient("cid", "pem", transportPort, null));
    }
}
