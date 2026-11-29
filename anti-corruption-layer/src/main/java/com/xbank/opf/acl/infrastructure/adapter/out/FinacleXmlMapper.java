package com.xbank.opf.acl.infrastructure.adapter.out;

import com.xbank.opf.acl.domain.model.CoreBankingRequest;
import com.xbank.opf.acl.domain.model.CoreBankingResponse;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Bidirectional XML mapper between typed Open Finance domain models and legacy Finacle FIXML SOAP payloads.
 * Enforces XML escaping on outbound serialization and XXE-hardened parsing on inbound XML.
 */
@Component
public class FinacleXmlMapper {

    public String toFinacleRequestXml(CoreBankingRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        StringBuilder xml = new StringBuilder();
        xml.append("<FIXML>")
                .append("<Header>")
                .append("<RequestId>").append(escapeXml(request.requestId())).append("</RequestId>")
                .append("<CorrelationId>").append(escapeXml(request.correlationId())).append("</CorrelationId>")
                .append("</Header>")
                .append("<Body>")
                .append("<executeFinacleScript>")
                .append("<Operation>").append(escapeXml(request.operation().name())).append("</Operation>")
                .append("<AccountId>").append(escapeXml(request.accountId())).append("</AccountId>")
                .append("<Currency>").append(escapeXml(request.currency())).append("</Currency>");
        if (request.amount() != null) {
            xml.append("<Amount>").append(escapeXml(request.amount().toPlainString())).append("</Amount>");
        }
        xml.append("</executeFinacleScript>")
                .append("</Body>")
                .append("</FIXML>");
        return xml.toString();
    }

    public CoreBankingResponse fromFinacleResponseXml(String responseXml) {
        if (responseXml == null || responseXml.isBlank()) {
            throw new IllegalArgumentException("Finacle response XML must not be blank");
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(responseXml)));

            String requestId = textOf(doc, "RequestId");
            String accountId = textOf(doc, "AccountId");
            String status = textOf(doc, "Status");
            String statusCode = textOf(doc, "StatusCode");
            String balanceText = textOf(doc, "AvailableBalance");
            String currency = textOf(doc, "Currency");
            String coreReference = textOf(doc, "ReferenceId");
            String errorMessage = textOf(doc, "ErrorMessage");

            if (requestId == null || status == null || statusCode == null) {
                throw new IllegalArgumentException("Finacle XML missing required fields (RequestId, Status, StatusCode)");
            }

            BigDecimal availableBalance = (balanceText != null && !balanceText.isBlank())
                    ? new BigDecimal(balanceText.trim())
                    : null;

            return new CoreBankingResponse(
                    requestId,
                    accountId,
                    status,
                    statusCode,
                    availableBalance,
                    currency,
                    coreReference,
                    errorMessage
            );
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Failed to parse Finacle response XML: " + ex.getMessage(), ex);
        }
    }

    private String textOf(Document doc, String tagName) {
        NodeList nodes = doc.getElementsByTagName(tagName);
        if (nodes == null || nodes.getLength() == 0 || nodes.item(0) == null) {
            return null;
        }
        String text = nodes.item(0).getTextContent();
        return text == null ? null : text.trim();
    }

    private String escapeXml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
