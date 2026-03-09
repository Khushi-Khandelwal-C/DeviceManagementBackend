package com.example.DeviceManagement;

import com.example.DeviceManagement.controller.DeviceController;
import com.example.DeviceManagement.dto.DeviceCreation;
import com.example.DeviceManagement.dto.DeviceRequest;
import com.example.DeviceManagement.dto.DeviceResponse;
import com.example.DeviceManagement.dto.ShelfSummary;
import com.example.DeviceManagement.service.DeviceService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebMvcTest(DeviceController.class)
public class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DeviceService service;

    @Test
    void getDevice() throws Exception{
        String deviceId = "device-1";

        DeviceCreation mockDevice = new DeviceCreation(
                "device-1",
                "My-device",
                "Building-A",
                "Part-123",
                "Type-A",
                3,
                List.of("sp-1","sp-2","sp-3")
        );

        when(service.getDevice(deviceId)).thenReturn(mockDevice);

        mockMvc.perform(get("/api/device/{deviceId}",deviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceId").value("device-1"))
                .andExpect(jsonPath("$.deviceName").value("My-device"))
                .andExpect(jsonPath("$.buildingName").value("Building-A"))
                .andExpect(jsonPath("$.partNumber").value("Part-123"))
                .andExpect(jsonPath("$.deviceType").value("Type-A"))
                .andExpect(jsonPath("$.numOfSP").value(3))
                .andExpect(jsonPath("$.spIds").isArray())
                .andExpect(jsonPath("$.spIds[0]").value("sp-1"))
                .andExpect(jsonPath("$.spIds[1]").value("sp-2"))
                .andExpect(jsonPath("$.spIds[2]").value("sp-3"));



    }

    @Test
    void getAllDevices() throws Exception{
        List<DeviceResponse> mockDevices = List.of(
                new DeviceResponse("device-1","DeviceOne",2,List.of("sp-1","sp-2")),
                new DeviceResponse("device-2","DeviceTwo",1,List.of("sp-3"))
        );

        when(service.getAllDevices()).thenReturn(mockDevices);

        mockMvc.perform(get("/api/device/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].deviceId").value("device-1"))
                .andExpect(jsonPath("$[0].deviceName").value("DeviceOne"))
                .andExpect(jsonPath("$[0].numOfSP").value(2))
                .andExpect(jsonPath("$[0].spIds[0]").value("sp-1"))
                .andExpect(jsonPath("$[0].spIds[1]").value("sp-2"))
                .andExpect(jsonPath("$[1].deviceId").value("device-2"))
                .andExpect(jsonPath("$[1].deviceName").value("DeviceTwo"))
                .andExpect(jsonPath("$[1].numOfSP").value(1))
                .andExpect(jsonPath("$[1].spIds[0]").value("sp-3"));


    }

    @Test
    void createDevice() throws Exception{

        DeviceRequest request = new DeviceRequest(
                "DeviceOne",
                "Part-123",
                "Building-A",
                "Type-A",
                3
        );

        DeviceResponse response = new DeviceResponse(
                "device-1",
                "DeviceOne",
                3,
                List.of("sp-1","sp-2","sp-3")
        );

        when(service.createDevice(request)).thenReturn(response);

        mockMvc.perform(post("/api/device/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(jsonPath("$.deviceId").value("device-1"))
                .andExpect(jsonPath("$.deviceName").value("DeviceOne"))
                .andExpect(jsonPath("$.numOfSP").value(3))
                .andExpect(jsonPath("$.spIds").isArray())
                .andExpect(jsonPath("$.spIds[0]").value("sp-1"))
                .andExpect(jsonPath("$.spIds[1]").value("sp-2"))
                .andExpect(jsonPath("$.spIds[2]").value("sp-3"));
    }

    @Test
    void attachShelf() throws Exception{
        String deviceId = "device-1";
        String shelfPositionId = "sp-1";
        String shelfId = "shelf-1";

        ShelfSummary mockResponse = new ShelfSummary();
        mockResponse.setShelfId("shelf-1");
        mockResponse.setShelfName("Shelf-One");
        mockResponse.setPartNumber("Part-123");
        mockResponse.setDeviceName("Device One");
        mockResponse.setShelfPositionId("sp-1");

        when(service.attachShelf(deviceId,shelfPositionId,shelfId)).thenReturn(mockResponse);

        mockMvc.perform(post("/api/device/{deviceId}/shelf-positions/{shelfPositionId}/shelf/{shelfId}",
                deviceId,shelfPositionId,shelfId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shelfId").value("shelf-1"))
                .andExpect(jsonPath("$.shelfName").value("Shelf-One"))
                .andExpect(jsonPath("$.partNumber").value("Part-123"))
                .andExpect(jsonPath("$.deviceName").value("Device One"))
                .andExpect(jsonPath("$.shelfPositionId").value("sp-1"));


    }

    @Test
    void getShelfPositions() throws Exception{
        String deviceId = "device-1";

        Map<String,Object> withShelf = new HashMap<>();
        withShelf.put("shelfPositionId","sp-1");
        withShelf.put("occupied",true);
        withShelf.put("shelfId","shelf-1");
        withShelf.put("shelfName","Shelf-One");

        Map<String,Object> withoutShelf = new HashMap<>();
        withoutShelf.put("shelfPositionId","sp-2");
        withoutShelf.put("occupied",false);

        List<Map<String,Object>> mockResponse = List.of(withShelf,withoutShelf);

        when(service.getShelfPositions(deviceId)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/device/{deviceId}/shelf-positions",deviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].shelfPositionId").value("sp-1"))
                .andExpect(jsonPath("$[0].occupied").value(true))
                .andExpect(jsonPath("$[0].shelfId").value("shelf-1"))
                .andExpect(jsonPath("$[0].shelfName").value("Shelf-One"))
                .andExpect(jsonPath("$[1].shelfPositionId").value("sp-2"))
                .andExpect(jsonPath("$[1].occupied").value(false))
                .andExpect(jsonPath("$[1].shelfId").doesNotExist())
                .andExpect(jsonPath("$[1].shelfName").doesNotExist());
    }

    @Test
    void updateDevice() throws Exception{
        String deviceId = "device-1";

        DeviceRequest request = new DeviceRequest(
                "Device-One",
                "Part-123",
                "Building-A",
                "Type-A",
                2
        );

        DeviceResponse mockResponse = new DeviceResponse(
                "device-1",
                "Device-One",
                2,
                List.of("sp-1","sp-2")
        );
        when(service.updateDevice(deviceId,request)).thenReturn(mockResponse);

        mockMvc.perform(put("/api/device/update/{deviceId}",deviceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceId").value("device-1"))
                .andExpect(jsonPath("$.deviceName").value("Device-One"))
                .andExpect(jsonPath("$.numOfSP").value(2))
                .andExpect(jsonPath("$.spIds").isArray())
                .andExpect(jsonPath("$.spIds[0]").value("sp-1"))
                .andExpect(jsonPath("$.spIds[1]").value("sp-2"));
    }

    @Test
    void deleteDevice() throws Exception{
        String deviceId = "device-1";


        doNothing().when(service).deleteDevice(deviceId);
        mockMvc.perform(delete("/api/device/{deviceId}",deviceId))
                .andExpect(status().isOk())
                .andExpect(content().string("Device deleted Successfully"));

    }

    @Test
    void detachShelf() throws Exception{
        String deviceId = "device-1";
        String shelfPositionId = "sp-1";

        doNothing().when(service).detachShelf(deviceId,shelfPositionId);

        mockMvc.perform(delete("/api/device/{deviceId}/shelf-positions/{shelfPositionId}/shelf",deviceId,shelfPositionId))
                .andExpect(status().isOk())
                .andExpect(content().string("Shelf detached successfully"));
    }






}
