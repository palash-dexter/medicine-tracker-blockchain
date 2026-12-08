package com.example.medicine_tracker_blockchain;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FlowTest {

    @Autowired
    MockMvc mvc;

    // ids shared between steps
    String abcId, distId, pharmId, regId;
    String batchId;

    private String firstOrgId(String type) throws Exception {
        String json = mvc.perform(get("/api/v1/organizations").param("type", type))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$[0].id");
    }

    @Test @Order(1)
    void step01_getOrganizations() throws Exception {
        abcId = firstOrgId("MANUFACTURER");
        distId = firstOrgId("DISTRIBUTOR");
        pharmId = firstOrgId("PHARMACY");
        regId = firstOrgId("REGULATOR");
    }

    @Test @Order(2)
    void step02_createBatch() throws Exception {
        String body = """
            {
              "medicineName": "Paracetamol",
              "strength": "500 mg",
              "batchNumber": "TEST-PCM-001",
              "manufactureDate": "2026-01-10",
              "expiryDate": "2028-01-09",
              "quantity": 5,
              "mrp": 45.00
            }
            """;

        String json = mvc.perform(post("/api/v1/batches")
                        .header("X-Org-Id", abcId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andReturn().getResponse().getContentAsString();

        batchId = JsonPath.read(json, "$.id");
    }

    @Test @Order(3)
    void step03_distributorCannotCreateBatch() throws Exception {
        String body = """
            {
              "medicineName": "Fake",
              "batchNumber": "TEST-FAIL-001",
              "manufactureDate": "2026-01-10",
              "expiryDate": "2028-01-09",
              "quantity": 5,
              "mrp": 45.00
            }
            """;

        mvc.perform(post("/api/v1/batches")
                        .header("X-Org-Id", distId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }
}