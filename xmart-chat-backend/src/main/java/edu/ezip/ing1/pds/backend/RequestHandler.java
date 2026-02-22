package edu.ezip.ing1.pds.backend;

import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;
import edu.ezip.ing1.pds.business.server.RequestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Délègue le traitement d'une requête au RequestService.
 * Utilisé par ChatBackendServer pour séparer la logique réseau de la logique métier.
 */
public class RequestHandler {

    private final Logger logger = LoggerFactory.getLogger(RequestHandler.class);

    public Response handle(Request request) throws IOException {
        logger.debug("RequestHandler : traitement de la requête {}", request.getRequestOrder());
        return RequestService.getInstance().handleRequest(request);
    }
}
