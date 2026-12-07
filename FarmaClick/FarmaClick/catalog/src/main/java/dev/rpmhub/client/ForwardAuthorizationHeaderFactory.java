
package dev.rpmhub.client;

import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MultivaluedMap;

public class ForwardAuthorizationHeaderFactory
        implements ClientHeadersFactory {

    @Override
    public MultivaluedMap<String, String> update(
            MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> outgoingHeaders) {

        String authorization =
                incomingHeaders.getFirst(HttpHeaders.AUTHORIZATION);

        if (authorization != null) {
            outgoingHeaders.putSingle(
                    HttpHeaders.AUTHORIZATION,
                    authorization
            );
        }

        return outgoingHeaders;
    }
}
