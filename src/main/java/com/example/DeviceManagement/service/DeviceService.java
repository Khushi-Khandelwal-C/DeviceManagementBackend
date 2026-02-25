package com.example.DeviceManagement.service;

import com.example.DeviceManagement.dto.DeviceRequest;
import com.example.DeviceManagement.dto.DeviceResponse;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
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
                "deviceName" , device.getDeviceType(),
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


    public void updateDevice(String deviceId , DeviceRequest device){
        String cypher = """
                MATCH (d : Device {deviceId : $id})
                SET
                d.deviceName = $deviceName,
                d.partNumber = $partNumber,
                d.buildingName = $buildingName,
                d.deviceType = $deviceType
                
                
                """;

        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "id" , deviceId,
                "deviceName" , device.getDeviceName(),
                "partNumber", device.getPartNumber(),
                "buildingName" , device.getBuildingName(),
                "deviceType" , device.getDeviceType()


        )).execute();

    }



}
