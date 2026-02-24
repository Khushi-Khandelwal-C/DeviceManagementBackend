package com.example.DeviceManagement.service;

import com.example.DeviceManagement.dto.Device;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeviceService {
    private final Driver driver;

    public Device createDevice(Device device){
        String cypher = """
                CREATE (d:Device{
                deviceName : $deviceName,
                partNumber : $partNumber,
                buildingName : $buildingName,
                deviceType : $deviceType,
                numOfSP : $numOfSP
                })
                
                RETURN elementId(d) AS id
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "deviceName" , device.getDeviceType(),
                "partNumber" , device.getPartNumber(),
                "buildingName" , device.getBuildingName(),
                "deviceType" , device.getDeviceType(),
                "numOfSP" , device.getNumOfSP()
        )).execute();

        String id = result.records().getFirst().get("id").asString();
        device.setId(id);
        return device;
        }


    public void updateDevice(Device device){
        String cypher = """
                MATCH (d : Device)
                WHERE elementId(d) =  $id
                SET
                d.deviceName = $deviceName,
                d.partNumber = $partNumber,
                d.buildingName = $buildingName,
                d.deviceType = $deviceType,
                d.numOfSP = $numOfSP
                
                """;

        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "id" , device.getId(),
                "deviceName" , device.getDeviceName(),
                "partNumber", device.getPartNumber(),
                "buildingName" , device.getBuildingName(),
                "deviceType" , device.getDeviceType(),
                "numOfSP" , device.getNumOfSP()
        )).execute();

    }



}
