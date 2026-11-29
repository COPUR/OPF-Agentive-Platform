package com.xbank.opf.acl.infrastructure.adapter.out;

import com.xbank.opf.acl.domain.port.out.FinacleTransportPort;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Local sandbox transport returning well-formed Finacle FIXML responses when no live SOAP endpoint is wired.
 */
@Component
public class LocalFinacleTransportAdapter implements FinacleTransportPort {

    private static final Pattern REQUEST_ID = Pattern.compile("<RequestId>(.*?)</RequestId>");
    private static final Pattern ACCOUNT_ID = Pattern.compile("<AccountId>(.*?)</AccountId>");
    private static final Pattern CURRENCY = Pattern.compile("<Currency>(.*?)</Currency>");

    @Override
    public String sendSoapXml(String soapXmlPayload) {
        String requestId = extract(REQUEST_ID, soapXmlPayload, "req-local");
        String accountId = extract(ACCOUNT_ID, soapXmlPayload, "ACCT-UNKNOWN");
        String currency = extract(CURRENCY, soapXmlPayload, "AED");

        return "<FIXML>"
                + "<Header><RequestId>" + requestId + "</RequestId></Header>"
                + "<Body><executeFinacleScriptResponse>"
                + "<AccountId>" + accountId + "</AccountId>"
                + "<Status>SUCCESS</Status>"
                + "<StatusCode>000</StatusCode>"
                + "<AvailableBalance>15250.00</AvailableBalance>"
                + "<Currency>" + currency + "</Currency>"
                + "<ReferenceId>FIN-" + requestId + "</ReferenceId>"
                + "</executeFinacleScriptResponse></Body>"
                + "</FIXML>";
    }

    private String extract(Pattern pattern, String source, String fallback) {
        if (source == null) {
            return fallback;
        }
        Matcher matcher = pattern.matcher(source);
        return matcher.find() ? matcher.group(1) : fallback;
    }
}
