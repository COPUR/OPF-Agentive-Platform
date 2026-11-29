package com.xbank.opf.acl.domain.port.out;

/**
 * Transport port isolating Finacle XML/SOAP wire exchange for testability and protocol swap.
 */
public interface FinacleTransportPort {

    String sendSoapXml(String soapXmlPayload);
}
