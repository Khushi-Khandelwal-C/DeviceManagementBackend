package com.example.DeviceManagement.controller;



import com.example.device.controller.DeviceController;

import com.example.device.service.DeviceService;

import com.example.device.dto.DeviceDTO;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.anyString;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

        import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(DeviceController.class)

public class DeviceControllerTest {

    @Autowired

    private MockMvc mockMvc;

    @MockBean

    private DeviceService deviceService;

    @Autowired

    private ObjectMapper objectMapper;

    private DeviceDTO deviceDTO;

    @BeforeEach

    public void setup() {

        deviceDTO = new DeviceDTO();

        deviceDTO.setDeviceId("D1");

        deviceDTO.setDeviceName("Device 1");

        deviceDTO.setPartNumber("PN123");

        deviceDTO.setBuildingName("Building A");

        deviceDTO.setDeviceType("Type X");

        deviceDTO.setNumOfSP(5);

    }

    @Test

    public void testGetAllDevices() throws Exception {

        Mockito.when(deviceService.getAllDevices()).thenReturn(List.of(deviceDTO));

        mockMvc.perform(get("/devices"))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$[0].deviceId").value("D1"))

                .andExpect(jsonPath("$[0].deviceName").value("Device 1"));

    }

    @Test

    public void testGetDeviceById() throws Exception {

        Mockito.when(deviceService.getDeviceById("D1")).thenReturn(deviceDTO);

        mockMvc.perform(get("/devices/D1"))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.deviceId").value("D1"))

                .andExpect(jsonPath("$.deviceName").value("Device 1"));

    }

    @Test

    public void testCreateDevice() throws Exception {

        Mockito.when(deviceService.createDevice(any(DeviceDTO.class))).thenReturn(deviceDTO);

        mockMvc.perform(post("/devices")

                        .contentType(MediaType.APPLICATION_JSON)

                        .content(objectMapper.writeValueAsString(deviceDTO)))

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.deviceId").value("D1"))

                .andExpect(jsonPath("$.deviceName").value("Device 1"));

    }

    @Test

    public void testUpdateDevice() throws Exception {

        Mockito.when(deviceService.updateDevice(anyString(), any(DeviceDTO.class))).thenReturn(deviceDTO);

        mockMvc.perform(put("/devices/D1")

                        .contentType(MediaType.APPLICATION_JSON)

                        .content(objectMapper.writeValueAsString(deviceDTO)))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.deviceId").value("D1"))

                .andExpect(jsonPath("$.deviceName").value("Device 1"));

    }

    @Test

    public void testDeleteDevice() throws Exception {

        Mockito.doNothing().when(deviceService).deleteDevice("D1");

        mockMvc.perform(delete("/devices/D1"))

                .andExpect(status().isOk())

                .andExpect(content().string("Device deleted successfully"));

    }

}
