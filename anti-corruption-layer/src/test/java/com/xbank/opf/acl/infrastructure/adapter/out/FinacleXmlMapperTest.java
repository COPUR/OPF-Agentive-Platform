package com.xbank.opf.acl.infrastructure.adapter.out;

import com.xbank.opf.acl.domain.model.CoreBankingOperation;
import com.xbank.opf.acl.domain.model.CoreBankingRequest;
import com.xbank.opf.acl.domain.model.CoreBankingResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class FinacleXmlMapperTest {

    private final FinacleXmlMapper mapper = new FinacleXmlMapper();

    @Test
    public void testSerializesRequestToEscapedFinacleXml() {
        CoreBankingRequest request = new CoreBankingRequest(
                "req-101", "ACCT-12&<3>", CoreBankingOperation.PAYMENT_POSTING,
                new BigDecimal("425.50"), "aed", "corr-101");

        String xml = mapper.toFinacleRequestXml(request);

        assertTrue(xml.contains("<RequestId>req-101</RequestId>"));
        assertTrue(xml.contains("<Operation>PAYMENT_POSTING</Operation>"));
        assertTrue(xml.contains("<AccountId>ACCT-12&amp;&lt;3&gt;</AccountId>"));
        assertTrue(xml.contains("<Amount>425.50</Amount>"));
        assertTrue(xml.contains("<Currency>AED</Currency>"));
    }

    @Test
    public void testParsesSuccessAndFailureFinacleResponses() {
        String successXml = "<FIXML><Header><RequestId>req-200</RequestId></Header>"
                + "<Body><executeFinacleScriptResponse>"
                + "<AccountId>ACCT-99</AccountId>"
                + "<Status>SUCCESS</Status>"
                + "<StatusCode>000</StatusCode>"
                + "<AvailableBalance>8750.25</AvailableBalance>"
                + "<Currency>AED</Currency>"
                + "<ReferenceId>FIN-8821</ReferenceId>"
                + "</executeFinacleScriptResponse></Body></FIXML>";

        CoreBankingResponse ok = mapper.fromFinacleResponseXml(successXml);
        assertTrue(ok.isSuccess());
        assertEquals("req-200", ok.requestId());
        assertEquals("ACCT-99", ok.accountId());
        assertEquals(new BigDecimal("8750.25"), ok.availableBalance());
        assertEquals("FIN-8821", ok.coreReference());

        String failureXml = "<FIXML><Header><RequestId>req-402</RequestId></Header>"
                + "<Body><executeFinacleScriptResponse>"
                + "<AccountId>ACCT-99</AccountId>"
                + "<Status>FAILED</Status>"
                + "<StatusCode>INSUFFICIENT_FUNDS</StatusCode>"
                + "<ErrorMessage>Account balance below requested debit</ErrorMessage>"
                + "</executeFinacleScriptResponse></Body></FIXML>";

        CoreBankingResponse err = mapper.fromFinacleResponseXml(failureXml);
        assertFalse(err.isSuccess());
        assertEquals("INSUFFICIENT_FUNDS", err.statusCode());
        assertEquals("Account balance below requested debit", err.errorMessage());
    }

    @Test
    public void testRejectsXxeDoctypeAndMalformedXml() {
        String xxePayload = "<?xml version=\"1.0\"?><!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]>"
                + "<FIXML><RequestId>&xxe;</RequestId><Status>SUCCESS</Status><StatusCode>000</StatusCode></FIXML>";

        assertThrows(IllegalArgumentException.class, () -> mapper.fromFinacleResponseXml(xxePayload));
        assertThrows(IllegalArgumentException.class, () -> mapper.fromFinacleResponseXml("<FIXML><Broken>"));
        assertThrows(IllegalArgumentException.class, () -> mapper.fromFinacleResponseXml("   "));
    }
}
