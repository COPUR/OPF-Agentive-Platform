package com.xbank.opf.acl.infrastructure.adapter.out;

import com.xbank.opf.acl.domain.model.CoreBankingOperation;
import com.xbank.opf.acl.domain.model.CoreBankingRequest;
import com.xbank.opf.acl.domain.model.CoreBankingResponse;
import com.xbank.opf.acl.domain.port.out.FinacleTransportPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

public class FinacleAdapterTest {

    @Test
    public void testExecuteDelegatesToXmlMapperAndTransportPort() {
        FinacleTransportPort transport = Mockito.mock(FinacleTransportPort.class);
        String finacleXmlReply = "<FIXML><Header><RequestId>req-1</RequestId></Header>"
                + "<Body><executeFinacleScriptResponse>"
                + "<AccountId>ACCT-555</AccountId>"
                + "<Status>SUCCESS</Status>"
                + "<StatusCode>000</StatusCode>"
                + "<AvailableBalance>12000.00</AvailableBalance>"
                + "<Currency>AED</Currency>"
                + "<ReferenceId>FIN-REF-1</ReferenceId>"
                + "</executeFinacleScriptResponse></Body></FIXML>";
        Mockito.when(transport.sendSoapXml(anyString())).thenReturn(finacleXmlReply);

        FinacleAdapter adapter = new FinacleAdapter(new FinacleXmlMapper(), transport);
        CoreBankingRequest request = CoreBankingRequest.accountInquiry("req-1", "ACCT-555");

        CoreBankingResponse response = adapter.execute(request);

        ArgumentCaptor<String> xmlCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(transport).sendSoapXml(xmlCaptor.capture());
        assertTrue(xmlCaptor.getValue().contains("<Operation>ACCOUNT_INQUIRY</Operation>"));
        assertTrue(xmlCaptor.getValue().contains("<AccountId>ACCT-555</AccountId>"));

        assertTrue(response.isSuccess());
        assertEquals("000", response.statusCode());
        assertEquals(new BigDecimal("12000.00"), response.availableBalance());
        assertEquals("FIN-REF-1", response.coreReference());
    }

    @Test
    public void testDefaultLocalAdapterProducesTypedResponse() {
        FinacleAdapter adapter = new FinacleAdapter();
        CoreBankingRequest request = new CoreBankingRequest(
                "req-local-7", "ACCT-777", CoreBankingOperation.BALANCE_INQUIRY, null, "AED", "corr-7");

        CoreBankingResponse response = adapter.execute(request);

        assertTrue(response.isSuccess());
        assertEquals("req-local-7", response.requestId());
        assertEquals("ACCT-777", response.accountId());
        assertEquals("FIN-req-local-7", response.coreReference());
    }

    @Test
    public void testPaymentPostingRequestRequiresPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () -> new CoreBankingRequest(
                "req-bad", "ACCT-1", CoreBankingOperation.PAYMENT_POSTING, BigDecimal.ZERO, "AED", "c1"));
        assertThrows(NullPointerException.class, () -> new CoreBankingRequest(
                "req-bad", "ACCT-1", CoreBankingOperation.PAYMENT_POSTING, null, "AED", "c1"));
    }
}
