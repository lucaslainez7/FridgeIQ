
package com.fridgeiq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup
        .SecurityMockMvcConfigurers.springSecurity;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.*;

import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:fridgeiq_security_test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
@Transactional
class WebSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private static final String EMAIL =
            "security-test@example.com";

    private static final String FOOD_JSON = """
            {
                "name": "Chicken",
                "category": "Meat",
                "quantity": 2,
                "expirationDate": "2030-12-31"
            }
            """;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        userRepository.save(new User(
                "Security Test User",
                EMAIL,
                passwordEncoder.encode("TestPassword123!")
        ));
    }

    @Test
    void unauthenticatedUserShouldBeRedirected()
            throws Exception {

        mockMvc.perform(get("/api/foods")
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void authenticatedUserShouldAccessInventory()
            throws Exception {

        mockMvc.perform(get("/api/foods")
                        .with(user(EMAIL).roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    void csrfEndpointShouldBePublic()
            throws Exception {

        mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.headerName").exists());
    }

    @Test
    void shouldRejectPostWithoutCsrfToken()
            throws Exception {

        mockMvc.perform(post("/api/foods")
                        .with(user(EMAIL).roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FOOD_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectInvalidCsrfToken()
            throws Exception {

        mockMvc.perform(post("/api/foods")
                        .with(user(EMAIL).roles("USER"))
                        .with(csrf().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FOOD_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAcceptValidCsrfToken()
            throws Exception {

        mockMvc.perform(post("/api/foods")
                        .with(user(EMAIL).roles("USER"))
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FOOD_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectDeleteWithoutCsrfToken()
            throws Exception {

        mockMvc.perform(delete("/api/foods/1")
                        .with(user(EMAIL).roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectShoppingRequestWithoutCsrf()
            throws Exception {

        mockMvc.perform(post("/api/shopping")
                        .with(user(EMAIL).roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[\"Milk\"]"))
                .andExpect(status().isForbidden());
    }
}
