package com.almcom.gerenciamentopedido.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateOrderAndFetchByExternalId() throws Exception {
        String payload = """
                {
                  \"externalOrderId\": \"INT-100\",
                  \"items\": [
                    { \"sku\": \"SKU-1\", \"unitPrice\": 10.0, \"quantity\": 3 },
                    { \"sku\": \"SKU-2\", \"unitPrice\": 2.5, \"quantity\": 2 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.externalOrderId").value("INT-100"))
                .andExpect(jsonPath("$.totalAmount").value(35.0));

        mockMvc.perform(get("/api/orders/external/INT-100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void shouldReturnConflictForDuplicateOrder() throws Exception {
        String payload = """
                {
                  \"externalOrderId\": \"INT-200\",
                  \"items\": [
                    { \"sku\": \"SKU-1\", \"unitPrice\": 9.99, \"quantity\": 1 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }
}

