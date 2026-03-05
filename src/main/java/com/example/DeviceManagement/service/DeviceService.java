package com.example.DeviceManagement.service;

import com.example.DeviceManagement.dto.DeviceCreation;
import com.example.DeviceManagement.dto.DeviceRequest;
import com.example.DeviceManagement.dto.DeviceResponse;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
            throw new RuntimeException("Device not found");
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
        String deviceId = UUID.randomUUID().toString();
//        int count = device.getNumOfSP();
//        boolean deleted = false;
//
//        List<Map<String,Object>> spList = new ArrayList<>();
//        for(int i = 1;i<=count;i++){
//            spList.add(Map.of(
//                    "spId" , UUID.randomUUID().toString()
//
//            ));
//        }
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


        Record record = result.records().getFirst();

        List<String> shelfPositionIds = record.get("spIds").asList(Value :: asString);

        return new DeviceResponse(
                record.get("deviceId").asString(),
                record.get("deviceName").asString(),
                device.getNumOfSP(),
                shelfPositionIds
        );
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
            throw new RuntimeException("Device not found or deleted");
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
                OPTIONAL MATCH (d)-[:HAS]-(sp : ShelfPosition {deleted : false})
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
            throw new RuntimeException("Device not found or already deleted");
        }

    }



}
