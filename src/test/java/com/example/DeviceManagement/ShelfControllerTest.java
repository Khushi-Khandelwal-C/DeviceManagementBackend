package com.example.DeviceManagement;

import com.example.DeviceManagement.controller.ShelfController;
import com.example.DeviceManagement.dto.ShelfCreate;
import com.example.DeviceManagement.dto.ShelfResponse;
import com.example.DeviceManagement.dto.ShelfSummary;
import com.example.DeviceManagement.service.ShelfService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShelfController.class)
class ShelfControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ShelfService service;

    @Test
    void createShelf() throws Exception {
        ShelfCreate request = new ShelfCreate("Shelf One", "PART-123");

        when(service.createShelf(request)).thenReturn("shelf-001");

        mockMvc.perform(post("/api/shelf/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("shelf-001"));
    }

    @Test
    void deleteShelf() throws Exception {
        doNothing().when(service).deleteShelf("shelf-001");

        mockMvc.perform(delete("/api/shelf/{shelfId}", "shelf-001"))
                .andExpect(status().isOk())
                .andExpect(content().string("Shelf Deleted"));
    }

    @Test
    void updateShelf() throws Exception {
        ShelfCreate request = new ShelfCreate("Updated Shelf", "PART-456");

        ShelfResponse mockResponse = new ShelfResponse("shelf-001", "Updated Shelf", "PART-456");

        when(service.updateShelf("shelf-001", request)).thenReturn(mockResponse);

        mockMvc.perform(put("/api/shelf/{id}", "shelf-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shelfId").value("shelf-001"))
                .andExpect(jsonPath("$.shelfName").value("Updated Shelf"))
                .andExpect(jsonPath("$.partNumber").value("PART-456"));
    }

    @Test
    void getAvailableShelves() throws Exception {
        List<ShelfResponse> mockResponse = List.of(
                new ShelfResponse("shelf-001", "Shelf One", "PART-123"),
                new ShelfResponse("shelf-002", "Shelf Two", "PART-456")
        );

        when(service.getAvailableShelves()).thenReturn(mockResponse);

        mockMvc.perform(get("/api/shelf/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].shelfId").value("shelf-001"))
                .andExpect(jsonPath("$[0].shelfName").value("Shelf One"))
                .andExpect(jsonPath("$[0].partNumber").value("PART-123"))
                .andExpect(jsonPath("$[1].shelfId").value("shelf-002"))
                .andExpect(jsonPath("$[1].shelfName").value("Shelf Two"))
                .andExpect(jsonPath("$[1].partNumber").value("PART-456"));
    }

    @Test
    void getShelf() throws Exception {
        ShelfSummary mockResponse = new ShelfSummary();
        mockResponse.setShelfId("shelf-001");
        mockResponse.setShelfName("Shelf One");
        mockResponse.setPartNumber("PART-123");
        mockResponse.setDeviceName("Device One");
        mockResponse.setShelfPositionId("sp-1");

        when(service.getShelf("shelf-001")).thenReturn(mockResponse);

        mockMvc.perform(get("/api/shelf/{id}", "shelf-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shelfId").value("shelf-001"))
                .andExpect(jsonPath("$.shelfName").value("Shelf One"))
                .andExpect(jsonPath("$.partNumber").value("PART-123"))
                .andExpect(jsonPath("$.deviceName").value("Device One"))
                .andExpect(jsonPath("$.shelfPositionId").value("sp-1"));
    }

    @Test
    void getAllShelves() throws Exception {
        List<ShelfResponse> mockResponse = List.of(
                new ShelfResponse("shelf-001", "Shelf One", "PART-123"),
                new ShelfResponse("shelf-002", "Shelf Two", "PART-456")
        );

        when(service.getAllShelves()).thenReturn(mockResponse);

        mockMvc.perform(get("/api/shelf/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].shelfId").value("shelf-001"))
                .andExpect(jsonPath("$[0].shelfName").value("Shelf One"))
                .andExpect(jsonPath("$[0].partNumber").value("PART-123"))
                .andExpect(jsonPath("$[1].shelfId").value("shelf-002"))
                .andExpect(jsonPath("$[1].shelfName").value("Shelf Two"))
                .andExpect(jsonPath("$[1].partNumber").value("PART-456"));
    }
}

