package com.example.DeviceManagement;

import com.example.DeviceManagement.dto.ShelfCreate;
import com.example.DeviceManagement.dto.ShelfResponse;
import com.example.DeviceManagement.dto.ShelfSummary;
import com.example.DeviceManagement.service.ShelfService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.neo4j.driver.Driver;
import org.neo4j.driver.EagerResult;
import org.neo4j.driver.ExecutableQuery;
import org.neo4j.driver.Record;
import org.neo4j.driver.Value;
import org.neo4j.driver.summary.ResultSummary;
import org.neo4j.driver.summary.SummaryCounters;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShelfServiceTest {

    @Mock
    private Driver driver;

    @Mock
    private ExecutableQuery executableQuery;

    @Mock
    private EagerResult eagerResult;

    @Mock
    private Record record;

    @Mock
    private Value shelfIdValue;

    @Mock
    private Value shelfNameValue;

    @Mock
    private Value partNumberValue;

    @Mock
    private Value deviceNameValue;

    @Mock
    private Value shelfPositionIdValue;

    @InjectMocks
    private ShelfService service;

    @Test
    void createShelf() {
        ShelfCreate request = new ShelfCreate("Shelf One", "PART-123");

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));
        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(shelfIdValue.asString()).thenReturn("shelf-001");

        String result = service.createShelf(request);

        assertNotNull(result);
        assertEquals("shelf-001", result);
    }

    @Test
    void deleteShelf() {
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        assertDoesNotThrow(() -> service.deleteShelf("shelf-001"));
    }

    @Test
    void updateShelf() {
        ShelfCreate request = new ShelfCreate("Updated Shelf", "PART-456");

        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(record.get("shelfName")).thenReturn(shelfNameValue);
        when(record.get("partNumber")).thenReturn(partNumberValue);

        when(shelfIdValue.asString()).thenReturn("shelf-001");
        when(shelfNameValue.asString()).thenReturn("Updated Shelf");
        when(partNumberValue.asString()).thenReturn("PART-456");

        ShelfResponse result = service.updateShelf("shelf-001", request);

        assertNotNull(result);
        assertEquals("shelf-001", result.getShelfId());
        assertEquals("Updated Shelf", result.getShelfName());
        assertEquals("PART-456", result.getPartNumber());
    }

    @Test
    void getShelf() {
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.withParameters(any())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(record.get("shelfName")).thenReturn(shelfNameValue);
        when(record.get("partNumber")).thenReturn(partNumberValue);
        when(record.get("deviceName")).thenReturn(deviceNameValue);
        when(record.get("shelfPositionId")).thenReturn(shelfPositionIdValue);

        when(shelfIdValue.asString()).thenReturn("shelf-001");
        when(shelfNameValue.asString()).thenReturn("Shelf One");
        when(partNumberValue.asString()).thenReturn("PART-123");
        when(deviceNameValue.asString()).thenReturn("Device One");
        when(shelfPositionIdValue.asString()).thenReturn("sp-1");

        ShelfSummary result = service.getShelf("shelf-001");

        assertNotNull(result);
        assertEquals("shelf-001", result.getShelfId());
        assertEquals("Shelf One", result.getShelfName());
        assertEquals("PART-123", result.getPartNumber());
        assertEquals("Device One", result.getDeviceName());
        assertEquals("sp-1", result.getShelfPositionId());
    }

    @Test
    void getAllShelves() {
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(record.get("shelfName")).thenReturn(shelfNameValue);
        when(record.get("partNumber")).thenReturn(partNumberValue);

        when(shelfIdValue.asString()).thenReturn("shelf-001");
        when(shelfNameValue.asString()).thenReturn("Shelf One");
        when(partNumberValue.asString()).thenReturn("PART-123");

        List<ShelfResponse> result = service.getAllShelves();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("shelf-001", result.get(0).getShelfId());
        assertEquals("Shelf One", result.get(0).getShelfName());
        assertEquals("PART-123", result.get(0).getPartNumber());
    }

    @Test
    void getAvailableShelves() {
        when(driver.executableQuery(anyString())).thenReturn(executableQuery);
        when(executableQuery.execute()).thenReturn(eagerResult);
        when(eagerResult.records()).thenReturn(List.of(record));

        when(record.get("shelfId")).thenReturn(shelfIdValue);
        when(record.get("shelfName")).thenReturn(shelfNameValue);
        when(record.get("partNumber")).thenReturn(partNumberValue);

        when(shelfIdValue.asString()).thenReturn("shelf-001");
        when(shelfNameValue.asString()).thenReturn("Shelf One");
        when(partNumberValue.asString()).thenReturn("PART-123");

        List<ShelfResponse> result = service.getAvailableShelves();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("shelf-001", result.get(0).getShelfId());
        assertEquals("Shelf One", result.get(0).getShelfName());
        assertEquals("PART-123", result.get(0).getPartNumber());
    }
}

