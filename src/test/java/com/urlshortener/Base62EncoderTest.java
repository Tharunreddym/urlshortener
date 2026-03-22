package com.urlshortener;

import com.urlshortener.service.Base62Encoder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Base62EncoderTest {

    private final Base62Encoder encoder = new Base62Encoder();

    @Test
    void encodeAndDecodeRoundTrip() {
        long id = 123456789L;
        String code = encoder.encode(id);
        assertEquals(id, encoder.decode(code));
    }

    @Test
    void shortCodesAreShort() {
        // IDs up to ~3.5 billion fit in 6 chars
        String code = encoder.encode(1_000_000L);
        assertTrue(code.length() <= 6, "Expected short code, got: " + code);
    }

    @Test
    void encodeThrowsOnZero() {
        assertThrows(IllegalArgumentException.class, () -> encoder.encode(0));
    }

    @Test
    void differentIdsProduceDifferentCodes() {
        assertNotEquals(encoder.encode(1L), encoder.encode(2L));
    }
}
