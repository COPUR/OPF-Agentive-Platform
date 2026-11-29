package com.xbank.opf.acl.infrastructure.adapter.out;

import com.xbank.opf.acl.domain.model.CoreBankingRequest;
import com.xbank.opf.acl.domain.model.CoreBankingResponse;
import com.xbank.opf.acl.domain.port.out.CoreBankingPort;
import com.xbank.opf.acl.domain.port.out.FinacleTransportPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Anti-Corruption Layer adapter translating typed Open Finance requests into
 * Finacle FIXML SOAP payloads and parsing typed core-banking responses.
 */
@Component
public class FinacleAdapter implements CoreBankingPort {

    private final FinacleXmlMapper xmlMapper;
    private final FinacleTransportPort transportPort;

    public FinacleAdapter() {
        this(new FinacleXmlMapper(), new LocalFinacleTransportAdapter());
    }

    @Autowired
    public FinacleAdapter(FinacleXmlMapper xmlMapper, FinacleTransportPort transportPort) {
        this.xmlMapper = Objects.requireNonNull(xmlMapper, "xmlMapper must not be null");
        this.transportPort = Objects.requireNonNull(transportPort, "transportPort must not be null");
    }

    @Override
    public CoreBankingResponse execute(CoreBankingRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        String requestXml = xmlMapper.toFinacleRequestXml(request);
        String responseXml = transportPort.sendSoapXml(requestXml);
        return xmlMapper.fromFinacleResponseXml(responseXml);
    }
}
