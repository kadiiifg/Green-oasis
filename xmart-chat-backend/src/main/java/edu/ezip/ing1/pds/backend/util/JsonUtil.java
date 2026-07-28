package edu.ezip.ing1.pds.backend.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Centralised Jackson {@link ObjectMapper} configuration used across the
 * backend.  Keeping a single static instance avoids creating many mappers
 * (which is inexpensive but unnecessary) and guarantees identical settings
 * everywhere (root‑value unwrap/wrap as required by the protocol).
 */
public final class JsonUtil {
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.UNWRAP_ROOT_VALUE, true)
            .configure(SerializationFeature.WRAP_ROOT_VALUE, true);

    private JsonUtil() {}
}
