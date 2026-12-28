package com.twilio.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class RestExceptionTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    public void fromJsonShouldDeserializeValidJson() {
        final RestException exception = parse("{\"code\":20003,\"message\":\"Authenticate\",\"status\":401}");

        assertEquals(20003, (int) exception.getCode());
        assertEquals("Authenticate", exception.getMessage());
        assertEquals(401, (int) exception.getStatus());
    }

    @Test
    public void fromJsonShouldReturnNullForMalformedJson() {
        assertNull(parse("{message\":test\", \"code:81022}"));
    }

    @Test
    public void fromJsonShouldReturnNullForNonJsonContent() {
        assertNull(parse("<html><body>502 Bad Gateway</body></html>"));
    }

    @Test
    public void fromJsonShouldReturnNullForEmptyBody() {
        assertNull(parse(""));
    }

    @Test(expected = ApiConnectionException.class)
    public void fromJsonShouldThrowWhenTheBodyCannotBeRead() {
        RestException.fromJson(new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Connection reset");
            }
        }, OBJECT_MAPPER);
    }

    private static RestException parse(final String body) {
        return RestException.fromJson(new ByteArrayInputStream(body.getBytes()), OBJECT_MAPPER);
    }
}
