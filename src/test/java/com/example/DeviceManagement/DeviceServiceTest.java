package com.example.DeviceManagement;

import com.example.DeviceManagement.dto.*;
import com.example.DeviceManagement.service.DeviceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.neo4j.bolt.connection.ResultSummary;
import org.neo4j.bolt.connection.SummaryCounters;
import org.neo4j.driver.*;
import org.neo4j.driver.Record;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DeviceServiceTest {

    @Mock
    private Driver driver;

    @Mock
    private ExecutableQuery executableQuery;

    @Mock
    private EagerResult eagerResult;

    @Mock
    private Record record;

    @Mock
    private Value deviceIdValue;

    @Mock
    private Value deviceNameValue;

    @Mock
    private Value buildingNameValue;

    @Mock
    private Value partNumberValue;

    @Mock
    private Value deviceTypeValue;

    @Mock
    private Value numOfSPValue;

    @Mock
    private Value spIdsValue;

    @Mock
    private Value shelfPositionIdValue;

    @Mock
    private Value occupiedValue;

    @Mock
    private Value shelfIdValue;

    @Mock
    private Value shelfNameValue;

    @Mock
    private Value partNumberValue2;

    @Mock
    private SummaryCounters summaryCounters;

    @Mock
    private ResultSummary resultSummary;


    @InjectMocks
    private DeviceService service;

    @Test
    void getDevice_deviceExists(){
        String deviceId = "device-1";

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("deviceId")).thenReturn(deviceIdValue);
        when(record.get("deviceName")).thenReturn(deviceNameValue);
        when(record.get("buildingName")).thenReturn(buildingNameValue);
        when(record.get("partNumber")).thenReturn(partNumberValue);
        when(record.get("deviceType")).thenReturn(deviceTypeValue);
        when(record.get("numOfSP")).thenReturn(numOfSPValue);
        when(record.get("spIds")).thenReturn(spIdsValue);

        when(deviceIdValue.asString()).thenReturn("device-1");
        when(deviceNameValue.asString()).thenReturn("Device-One");
        when(buildingNameValue.asString()).thenReturn("Building-A");
        when(partNumberValue.asString()).thenReturn("Part-123");
        when(deviceTypeValue.asString()).thenReturn("Type-A");
        when(numOfSPValue.asInt()).thenReturn(2);
        when(spIdsValue.asList(ArgumentMatchers.<Function<Value, String>>any())).thenReturn(List.of("sp-1","sp-2"));

        DeviceCreation result = service.getDevice(deviceId);

        assertNotNull(result);
        assertEquals("device-1",result.getDeviceId());
        assertEquals("Device-One",result.getDeviceName());
        assertEquals("Building-A",result.getBuildingName());
        assertEquals("Part-123",result.getPartNumber());
        assertEquals("Type-A",result.getDeviceType());
        assertEquals(2,result.getNumOfSP());
        assertEquals(List.of("sp-1","sp-2"),result.getSpIds());

    }

    @Test
    void getDevice_DeviceDoesNotExists(){
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getDevice("non-existent-id"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Device not found with id"));
    }

    @Test
    void getAllDevices(){
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("deviceId")).thenReturn(deviceIdValue);
        when(record.get("deviceName")).thenReturn(deviceNameValue);
        when(record.get("numOfSP")).thenReturn(numOfSPValue);
        when(record.get("spIds")).thenReturn(spIdsValue);

        when(deviceIdValue.asString()).thenReturn("device-1");
        when(deviceNameValue.asString()).thenReturn("Device-One");
        when(numOfSPValue.asInt()).thenReturn(2);
        when(spIdsValue.asList(ArgumentMatchers.<Function<Value,String>> any()))
                .thenReturn(List.of("sp-1","sp-2"));

        List<DeviceResponse> result = service.getAllDevices();

        assertNotNull(result);
        assertEquals(1,result.size());
        assertEquals("device-1",result.get(0).getDeviceId());
        assertEquals("Device-One",result.get(0).getDeviceName());
        assertEquals(2,result.get(0).getNumOfSP());
        assertEquals(List.of("sp-1","sp-2"),result.get(0).getSpIds());
    }

    @Test
    void createDevice_whenValidRequest() {
        DeviceRequest request = new DeviceRequest(
                "Device One",
                "PART-123",
                "Building A",
                "TypeX",
                3
        );

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("deviceId")).thenReturn(deviceIdValue);
        when(record.get("deviceName")).thenReturn(deviceNameValue);
        when(record.get("spIds")).thenReturn(spIdsValue);
        when(deviceIdValue.asString()).thenReturn("device-001");
        when(deviceNameValue.asString()).thenReturn("Device One");
        when(spIdsValue.asList(ArgumentMatchers.<Function<Value, String>>any()))
                .thenReturn(List.of("sp-1", "sp-2", "sp-3"));

        DeviceResponse result = service.createDevice(request);
        assertNotNull(result);
        assertEquals("device-001", result.getDeviceId());
        assertEquals("Device One", result.getDeviceName());
        assertEquals(3, result.getNumOfSP());
        assertEquals(List.of("sp-1", "sp-2", "sp-3"), result.getSpIds());
    }

    @Test
    void createDevice_whenDeviceNameIsBlank() {
        DeviceRequest request = new DeviceRequest(
                "",
                "PART-123",
                "Building A",
                "TypeX",
                3
        );
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createDevice(request));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Device name is required", exception.getReason());
    }

    @Test
    void createDevice_whenNumOfSPIsZero() {
        DeviceRequest request = new DeviceRequest(
                "Device One",
                "PART-123",
                "Building A",
                "TypeX",
                0
        );
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createDevice(request));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Number of shelf positions must be greater than 0", exception.getReason());

    }

    @Test
    void getShelfPositions() {
        String deviceId = "device-001";

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("shelfPositionId")).thenReturn(shelfPositionIdValue);
        when(record.get("occupied")).thenReturn(occupiedValue);
        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(record.get("shelfName")).thenReturn(shelfNameValue);
        when(shelfPositionIdValue.asString()).thenReturn("sp-1");
        when(occupiedValue.asBoolean()).thenReturn(true);
        when(shelfIdValue.isNull()).thenReturn(false);
        when(shelfIdValue.asString()).thenReturn("shelf-1");
        when(shelfNameValue.asString()).thenReturn("Shelf One");

        List<Map<String, Object>> result = service.getShelfPositions(deviceId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("sp-1", result.get(0).get("shelfPositionId"));
        assertEquals(true, result.get(0).get("occupied"));
        assertEquals("shelf-1", result.get(0).get("shelfId"));
        assertEquals("Shelf One", result.get(0).get("shelfName"));

    }

    @Test
    void getShelfPositions_whenNoShelfAttached() {
        String deviceId = "device-001";

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("shelfPositionId")).thenReturn(shelfPositionIdValue);
        when(record.get("occupied")).thenReturn(occupiedValue);
        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(shelfPositionIdValue.asString()).thenReturn("sp-2");
        when(occupiedValue.asBoolean()).thenReturn(false);
        when(shelfIdValue.isNull()).thenReturn(true);

        List<Map<String, Object>> result = service.getShelfPositions(deviceId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("sp-2", result.getFirst().get("shelfPositionId"));
        assertEquals(false, result.getFirst().get("occupied"));
        assertNull(result.getFirst().get("shelfId"));
        assertNull(result.getFirst().get("shelfName"));

    }

    @Test
    void getShelfPositions_whenNoShelfPositionsFound() {
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getShelfPositions("non-existent-id"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("No shelf positions found for device"));

    }

    @Test
    void attachShelf() {

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(record.get("shelfName")).thenReturn(shelfNameValue);
        when(record.get("partNumber")).thenReturn(partNumberValue2);
        when(record.get("deviceName")).thenReturn(deviceNameValue);
        when(record.get("shelfPositionId")).thenReturn(shelfPositionIdValue);

        when(shelfIdValue.asString()).thenReturn("shelf-1");
        when(shelfNameValue.asString()).thenReturn("Shelf One");
        when(partNumberValue2.asString()).thenReturn("PART-123");
        when(deviceNameValue.asString()).thenReturn("Device One");
        when(shelfPositionIdValue.asString()).thenReturn("sp-1");

        ShelfSummary result = service.attachShelf("device-001", "sp-1", "shelf-1");

        assertNotNull(result);
        assertEquals("shelf-1", result.getShelfId());
        assertEquals("Shelf One", result.getShelfName());
        assertEquals("PART-123", result.getPartNumber());
        assertEquals("Device One", result.getDeviceName());
        assertEquals("sp-1", result.getShelfPositionId());

    }

    @Test
    void attachShelf_whenShelfPositionOccupied() {

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of());  // empty = conflict

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.attachShelf("device-001", "sp-1", "shelf-1"));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Cannot attach shelf"));
    }

    @Test
    void updateDevice(){
        DeviceRequest request = new DeviceRequest(
                "Updated Device",
                "PART-456",
                "Building B",
                "TypeY",
                3
        );

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("deviceId")).thenReturn(deviceIdValue);
        when(record.get("deviceName")).thenReturn(deviceNameValue);
        when(record.get("numOfSP")).thenReturn(numOfSPValue);
        when(record.get("spIds")).thenReturn(spIdsValue);
        when(deviceIdValue.asString()).thenReturn("device-001");
        when(deviceNameValue.asString()).thenReturn("Updated Device");
        when(numOfSPValue.asInt()).thenReturn(3);
        when(spIdsValue.asList(ArgumentMatchers.<Function<Value, String>>any()))

            .thenReturn(List.of("sp-1", "sp-2", "sp-3"));

        DeviceResponse result = service.updateDevice("device-001", request);

        assertNotNull(result);
        assertEquals("device-001", result.getDeviceId());
        assertEquals("Updated Device", result.getDeviceName());
        assertEquals(3, result.getNumOfSP());
        assertEquals(List.of("sp-1", "sp-2", "sp-3"), result.getSpIds());
    }

    @Test
    void updateDevice_whenDeviceNotFound() {
        DeviceRequest request = new DeviceRequest(
                "Updated Device",
                "PART-456",
                "Building B",
                "TypeY",
                3
        );

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.updateDevice("non-existent-id", request));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Device not found or already deleted with id"));

    }

    @Test
    void deleteDevice() {
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);

        when(resultSummary.counters()).thenReturn(summaryCounters);
        when(summaryCounters.propertiesSet()).thenReturn(2);

        assertDoesNotThrow(() -> service.deleteDevice("device-001"));
    }
















}
