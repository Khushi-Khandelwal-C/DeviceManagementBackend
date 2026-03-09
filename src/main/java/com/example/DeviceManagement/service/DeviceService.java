package com.example.DeviceManagement.service;

import com.example.DeviceManagement.dto.*;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DeviceService {
    private final Driver driver;

    public DeviceCreation getDevice(String deviceId){
        String cypher = """
                MATCH (d : Device {deviceId : $deviceId, deleted: false})
                MATCH (d)-[:HAS]->(sp : ShelfPosition {deleted : false})
                RETURN d.deviceId as deviceId,
                d.deviceName as deviceName ,
                d.numOfSP as numOfSP,
                d.deviceType as deviceType,
                d.partNumber as partNumber,
                d.buildingName as buildingName,
                collect(sp.shelfPositionId) as spIds;
                """;
        var result = driver.executableQuery(cypher)
                .withParameters(Map.of("deviceId",deviceId))
                .execute();

        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Device not found with id" + deviceId);
        }
        Record record = result.records().getFirst();

        List<String> spIds = record.get("spIds").asList(Value ::asString);

        return new DeviceCreation(
                record.get("deviceId").asString(),
                record.get("deviceName").asString(),
                record.get("buildingName").asString(),
                record.get("partNumber").asString(),
                record.get("deviceType").asString(),
                record.get("numOfSP").asInt(),
                spIds
        );
    }

    public List<DeviceResponse> getAllDevices(){
        String cypher = """
                MATCH (d : Device {deleted : false})
                MATCH (d)-[:HAS]->(sp: ShelfPosition {deleted : false})
                RETURN d.deviceName as deviceName,
                d.deviceId as deviceId,
                d.numOfSP as numOfSP,
                collect(sp.shelfPositionId) as spIds
                
                """;

        var result = driver.executableQuery(cypher).execute();

        return result.records().stream()
                .map(record -> {
                    List<String> spIds =
                            record.get("spIds").asList(Value :: asString);
                    return new DeviceResponse(
                            record.get("deviceId").asString(),
                            record.get("deviceName").asString(),
                            record.get("numOfSP").asInt(),
                            spIds
                    );

                }).toList();
    }

    public DeviceResponse createDevice(DeviceRequest device){

        if(device.getDeviceName() == null || device.getDeviceName().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Device name is required");
        }
        if(device.getNumOfSP() <=0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Number of shelf positions must be greater than 0");
        }
        String deviceId = UUID.randomUUID().toString();

        String cypher = """
                CREATE (d:Device{
                deviceId : $deviceId,
                deviceName : $deviceName,
                partNumber : $partNumber,
                buildingName : $buildingName,
                deviceType : $deviceType,
                numOfSP : $count,
                deleted : false
                })
                WITH d
                UNWIND range(1,$count) AS ind
                CREATE (sp : ShelfPosition {
                shelfPositionId : randomUUID(),
                occupied : false,
                deleted : false
                })
                
                MERGE (d)-[:HAS]->(sp)
                
                RETURN d.deviceId AS deviceId, d.deviceName as deviceName,
                collect(sp.shelfPositionId) AS spIds
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "deviceId" , deviceId,
                "deviceName" , device.getDeviceName(),
                "partNumber" , device.getPartNumber(),
                "buildingName" , device.getBuildingName(),
                "deviceType" , device.getDeviceType(),
                "count" , device.getNumOfSP()

        )).execute();

        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Device Creation Failed");
        }
        Record record = result.records().getFirst();

        List<String> shelfPositionIds = record.get("spIds").asList(Value :: asString);

        return new DeviceResponse(
                record.get("deviceId").asString(),
                record.get("deviceName").asString(),
                device.getNumOfSP(),
                shelfPositionIds
        );
    }

    public List<Map<String,Object>> getShelfPositions(String deviceId){
        String cypher = """
                MATCH (d:Device {deviceId : $deviceId})-[:HAS]->(sp:ShelfPosition)
                WHERE sp.deleted = false
                OPTIONAL MATCH(sp)-[:HAS]->(s:Shelf)
                RETURN
                sp.shelfPositionId AS shelfPositionId,
                sp.occupied AS occupied,
                s.shelfId as shelfId,
                s.shelfName as shelfName
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "deviceId",deviceId
        )).execute();

        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No shelf positions found for device "+ deviceId);
        }

        List<Map<String,Object>> list = new ArrayList<>();

        result.records().forEach(r->{
            Map<String,Object> row = new HashMap<>();

            row.put("shelfPositionId", r.get("shelfPositionId").asString());
            row.put("occupied", r.get("occupied").asBoolean());

            if(!r.get("shelfId").isNull()){
                row.put("shelfId", r.get("shelfId").asString());
                row.put("shelfName", r.get("shelfName").asString());
            }

            list.add(row);
        });
        return list;
    }

    public ShelfSummary attachShelf(String deviceId, String shelfPositionId, String shelfId){
        String cypher = """
                MATCH(d : Device {deviceId : $deviceId})-[:HAS]->(sp:ShelfPosition {shelfPositionId : $shelfPositionId})
                MATCH(s : Shelf {shelfId : $shelfId})
                WHERE sp.deleted = false AND sp.occupied = false AND s.deleted = false
                MERGE(sp)-[:HAS]->(s)
                SET sp.occupied = true
                RETURN s.shelfId as shelfId,
                s.shelfName as shelfName,
                s.partNumber as partNumber,
                d.deviceName as deviceName,
                sp.shelfPositionId as shelfPositionId
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "deviceId" , deviceId,
                "shelfPositionId" , shelfPositionId,
                "shelfId" , shelfId
        )).execute();

        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot attach shelf : shelf position is occupied, already deleted or Ids are invalid");
        }
        var record = result.records().getFirst();
        ShelfSummary dto = new ShelfSummary();

        dto.setShelfId(record.get("shelfId").asString());
        dto.setShelfName(record.get("shelfName").asString());
        dto.setPartNumber(record.get("partNumber").asString());
        dto.setDeviceName(record.get("deviceName").asString());
        dto.setShelfPositionId(record.get("shelfPositionId").asString());

        return dto;
    }


    public DeviceResponse updateDevice(String deviceId , DeviceRequest device){
        String cypher = """
                MATCH (d : Device {deviceId : $deviceId, deleted : false})
                SET
                d.deviceName = coalesce($deviceName,d.deviceName),
                d.partNumber = coalesce($partNumber,d.partNumber),
                d.buildingName = coalesce($buildingName,d.buildingName),
                d.deviceType = coalesce($deviceType,d.deviceType)
                
                WITH d
                MATCH (d)-[:HAS]->(sp : ShelfPosition {deleted : false})
                RETURN d.deviceId AS deviceId,
                d.deviceName AS deviceName,
                d.numOfSP AS numOfSP,
                collect(sp.shelfPositionId) AS spIds
                """;

        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "deviceId" , deviceId,
                "deviceName" , device.getDeviceName(),
                "partNumber", device.getPartNumber(),
                "buildingName" , device.getBuildingName(),
                "deviceType" , device.getDeviceType()


        )).execute();
        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found or already deleted with id" + deviceId);
        }
        Record record = result.records().getFirst();

        List<String> spIds = record.get("spIds").asList(Value :: asString);
        return new DeviceResponse(
                record.get("deviceId").asString(),
                record.get("deviceName").asString(),
                record.get("numOfSP").asInt(),
                spIds
        );


    }

    public void deleteDevice(String deviceId){
        String cypher = """
                MATCH (d : Device {deviceId : $deviceId, deleted : false})
                OPTIONAL MATCH (d)-[:HAS]->(sp : ShelfPosition {deleted : false})
                OPTIONAL MATCH (sp)-[r:HAS]->(s : Shelf {deleted : false})
                
                SET
                d.deleted = true,
                sp.deleted = true
                
                DELETE r
                
                """;
         Map<String , Object> params = Map.of("deviceId",deviceId);
        var result = driver.executableQuery(cypher)
                .withParameters(params)
                .execute();

        if(result.summary().counters().propertiesSet() == 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Device not found or already deleted");
        }

    }

    public ShelfPositionDto getShelfPositionById(String shelfPositionId){
        String cypher = """
                MATCH (sp : ShelfPosition {shelfPositionId : $shelfPositionId, deleted : false})
                OPTIONAL MATCH (sp)-[:HAS]->(s: Shelf {deleted : false})
                RETURN sp.shelfPositionId as shelfPositionId,
                sp.occupied as occupied,
                s.shelfId as shelfId,
                s.shelfName as shelfName,
                
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of("shelfPositionId",shelfPositionId))
                .execute();

        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Shelf position not found");
        }
        Record record = result.records().getFirst();

        return new ShelfPositionDto(
                record.get("shelfPositionId").asString(),
                record.get("occupied").asBoolean(),
                record.get("shelfId").isNull() ? null : record.get("shelfId").asString(),
                record.get("shelfName").isNull() ? null : record.get("shelfName").asString()
        );


    }

    public void detachShelf(String deviceId, String shelfPositionId){
        String cypher = """
                MATCH (d : Device {deviceId : $deviceId})-[:HAS]->(sp : ShelfPosition {shelfPositionId : $shelfPositionId})
                MATCH(sp)-[r:HAS]->(s:Shelf)
                DELETE r
                SET sp.occupied = false
                """;

        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "deviceId", deviceId,
                "shelfPositionId", shelfPositionId
        )).execute();

        if(result.summary().counters().relationshipsDeleted() == 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No shelf attached to position " + shelfPositionId + " on device " + deviceId);
        }

    }



}
