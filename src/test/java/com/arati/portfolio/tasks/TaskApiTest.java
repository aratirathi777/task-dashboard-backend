package com.arati.portfolio.tasks;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class TaskApiTest {
    @Autowired MockMvc mvc;
    private String registerAndLogin(String email) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"secret1\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());
        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return login.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
    }
    @Test void tasksRequireToken() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
    }
    @Test void crudWithPaginationAndOwnerIsolation() throws Exception {
        String token = registerAndLogin("demo1@example.com");
        for (int i = 1; i <= 3; i++) {
            mvc.perform(post("/api/tasks").header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"Task " + i + "\",\"description\":\"demo\"}"))
                .andExpect(status().isCreated());
        }
        mvc.perform(get("/api/tasks?page=0&size=2").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.content.length()").value(2));
        String other = registerAndLogin("demo2@example.com");
        mvc.perform(get("/api/tasks").header("Authorization", "Bearer " + other))
            .andExpect(jsonPath("$.totalElements").value(0));
    }
}
