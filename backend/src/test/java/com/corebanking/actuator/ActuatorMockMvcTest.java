package com.corebanking.actuator;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.corebanking.web.MockMvcSecurityTestConfig;
import com.corebanking.auth.CustomUserDetailsService;
import com.corebanking.auth.JwtService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

@WebMvcTest(controllers = HealthController.class)
@Import({MockMvcSecurityTestConfig.class, ActuatorMockMvcTest.TestActuatorEndpointConfiguration.class})
class ActuatorMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void actuatorHealth_shouldBePublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void customHealth_shouldBePublic() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk());
    }

    @Test
    void actuatorInfo_shouldRejectCustomer() throws Exception {
        mockMvc.perform(get("/actuator/info")
                        .with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void actuatorInfo_shouldAllowStaff() throws Exception {
        mockMvc.perform(get("/actuator/info")
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());
    }

    @Test
    void actuatorMetrics_shouldAllowAdmin() throws Exception {
        mockMvc.perform(get("/actuator/metrics")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @TestConfiguration
    static class TestActuatorEndpointConfiguration {

        @Bean
        TestActuatorEndpointController testActuatorEndpointController() {
            return new TestActuatorEndpointController();
        }
    }

    @RestController
    static class TestActuatorEndpointController {

        @GetMapping("/actuator/health")
        Map<String, String> health() {
            return Map.of("status", "UP");
        }

        @GetMapping("/actuator/info")
        Map<String, String> info() {
            return Map.of("application", "core-banking-backend");
        }

        @GetMapping("/actuator/metrics")
        Map<String, String> metrics() {
            return Map.of("status", "available");
        }
    }
}
