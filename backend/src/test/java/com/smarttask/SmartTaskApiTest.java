package com.smarttask;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SmartTaskApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    String register(String email) throws Exception {
        String body = om.writeValueAsString(Map.of("name", "Test User", "email", email, "password", "Password1!"));
        MvcResult r = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn();
        return JsonPath.read(r.getResponse().getContentAsString(), "$.token");
    }
    String email() { return UUID.randomUUID() + "@example.com"; }
    String json(Object o) throws Exception { return om.writeValueAsString(o); }
    Map<String, Object> task(String title) {
        return new HashMap<>(Map.of("title", title, "priority", "HIGH", "dueDate", java.time.LocalDate.now().plusDays(2).toString()));
    }
    long createTask(String token, String title) throws Exception {
        MvcResult r = mvc.perform(post("/api/tasks").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(json(task(title)))).andExpect(status().isCreated()).andReturn();
        return ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
    }

    @Test void registerLoginAndDuplicate() throws Exception {
        String e = email();
        register(e);
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json(Map.of("email", e, "password", "Password1!"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json(Map.of("email", e, "password", "wrong"))))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("name", "X", "email", e, "password", "Password1!")))).andExpect(status().isConflict());
    }

    @Test void protectedEndpointNeedsToken() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
    }

    @Test void taskCrudAndValidation() throws Exception {
        String t = register(email());
        long id = createTask(t, "Write report");
        mvc.perform(get("/api/tasks/" + id).header("Authorization", "Bearer " + t)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Write report"));
        Map<String, Object> upd = task("Write final report");
        mvc.perform(put("/api/tasks/" + id).header("Authorization", "Bearer " + t).contentType(MediaType.APPLICATION_JSON).content(json(upd)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Write final report"));
        mvc.perform(patch("/api/tasks/" + id + "/status").header("Authorization", "Bearer " + t).contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("status", "COMPLETED")))).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("COMPLETED"));
        mvc.perform(get("/api/tasks?q=final&status=COMPLETED").header("Authorization", "Bearer " + t)).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(delete("/api/tasks/" + id).header("Authorization", "Bearer " + t)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/" + id).header("Authorization", "Bearer " + t)).andExpect(status().isNotFound());

        Map<String, Object> bad = task("");
        mvc.perform(post("/api/tasks").header("Authorization", "Bearer " + t).contentType(MediaType.APPLICATION_JSON).content(json(bad)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.details.title").exists());
        Map<String, Object> badDates = task("Dates");
        badDates.put("startDate", java.time.LocalDate.now().plusDays(10).toString());
        mvc.perform(post("/api/tasks").header("Authorization", "Bearer " + t).contentType(MediaType.APPLICATION_JSON).content(json(badDates)))
                .andExpect(status().isBadRequest());
    }

    @Test void usersCannotTouchEachOthersTasks() throws Exception {
        String a = register(email()), b = register(email());
        long id = createTask(a, "Private task");
        mvc.perform(get("/api/tasks/" + id).header("Authorization", "Bearer " + b)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/tasks/" + id).header("Authorization", "Bearer " + b)).andExpect(status().isNotFound());
        mvc.perform(get("/api/tasks").header("Authorization", "Bearer " + b)).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test void dashboardCountsRealData() throws Exception {
        String t = register(email());
        long id = createTask(t, "One");
        createTask(t, "Two");
        mvc.perform(patch("/api/tasks/" + id + "/status").header("Authorization", "Bearer " + t).contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("status", "COMPLETED"))));
        mvc.perform(get("/api/dashboard/summary").header("Authorization", "Bearer " + t)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.completed").value(1))
                .andExpect(jsonPath("$.pending").value(1)).andExpect(jsonPath("$.completionPercentage").value(50.0))
                .andExpect(jsonPath("$.overdue").value(0));
        mvc.perform(get("/api/dashboard/weekly-productivity").header("Authorization", "Bearer " + t)).andExpect(jsonPath("$", hasSize(7)));
    }

    @Test void studyPlanPersistsAndIsPrivate() throws Exception {
        String a = register(email()), b = register(email());
        Map<String, Object> plan = Map.of("title", "Java week", "goal", "Interview", "hoursPerDay", 2.0, "days", 2,
                "items", List.of(Map.of("dayNumber", 1, "title", "Collections", "durationMinutes", 90, "priority", "HIGH", "completed", false)));
        MvcResult r = mvc.perform(post("/api/study-plans").header("Authorization", "Bearer " + a).contentType(MediaType.APPLICATION_JSON).content(json(plan)))
                .andExpect(status().isCreated()).andReturn();
        long id = ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
        mvc.perform(get("/api/study-plans/" + id).header("Authorization", "Bearer " + a)).andExpect(jsonPath("$.items", hasSize(1)));
        mvc.perform(get("/api/study-plans/" + id).header("Authorization", "Bearer " + b)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/study-plans/" + id).header("Authorization", "Bearer " + a)).andExpect(status().isNoContent());
    }

    @Test void aiWithoutKeyReturnsClearError() throws Exception {
        String t = register(email());
        mvc.perform(post("/api/ai/breakdown").header("Authorization", "Bearer " + t).contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("goal", "Prepare for Java interview"))))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.message", containsString("AI_API_KEY")));
    }
}
