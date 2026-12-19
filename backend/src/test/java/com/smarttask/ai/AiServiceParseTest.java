package com.smarttask.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarttask.dto.Dtos.AiPlanRes;
import com.smarttask.entity.Priority;
import com.smarttask.exception.ApiExceptions.AiUnavailableException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AiServiceParseTest {
    private final AiService ai = new AiService(new ObjectMapper(), "key", "http://localhost:9", "m", false);

    @Test void parsesFencedJsonAndSanitises() throws Exception {
        String raw = "```json\n{\"summary\":\"s\",\"items\":[{\"dayNumber\":0,\"title\":\"A\",\"durationMinutes\":99999,\"priority\":\"bogus\"},{\"title\":\"\"}]}\n```";
        AiPlanRes r = ai.parse(raw);
        assertEquals("AI", r.source());
        assertEquals(1, r.items().size());
        assertEquals(1, r.items().get(0).dayNumber());
        assertEquals(720, r.items().get(0).durationMinutes());
        assertEquals(Priority.MEDIUM, r.items().get(0).priority());
    }

    @Test void emptyItemsIsAnError() {
        assertThrows(AiUnavailableException.class, () -> ai.parse("{\"items\":[]}"));
    }
}
