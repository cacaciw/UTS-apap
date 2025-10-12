package io.tarissa.sidating_app_be.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@AutoConfigureMockMvc
public class HelloWorldControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testHelloWorldEndpoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("hello"))
                .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC Introduction"))
                .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello World from Spring Boot MVC!"));
    }

@Test
    public void testHelloWorldEndpointWithPathVariable() throws Exception {
        String name = "Caca";

        mockMvc.perform(MockMvcRequestBuilders.get("/" + name))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("hello"))
                .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC Introduction"))
                .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello " + name + "! from Spring Boot MVC!"));
    }
}
