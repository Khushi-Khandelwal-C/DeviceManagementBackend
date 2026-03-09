package com.example.DeviceManagement.service;

import com.example.DeviceManagement.dto.DeviceResponse;
import com.example.DeviceManagement.dto.ShelfSummary;
import com.example.DeviceManagement.dto.ShelfCreate;
import com.example.DeviceManagement.dto.ShelfResponse;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShelfService {
    private final Driver driver;

    public String createShelf(ShelfCreate shelf){
        String shelfId = UUID.randomUUID().toString();

        String cypher = """
                CREATE (s : Shelf {
                shelfName : $shelfName,
                partNumber : $partNumber,
                shelfId : $shelfId,
                deleted : false
                })
                RETURN s.shelfId as shelfId,
                s.shelfName as shelfName,
                s.partNumber as partNumber,
                s.deleted as deleted
                
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "shelfId" , shelfId,
                "partNumber" , shelf.getPartNumber(),
                "shelfName" , shelf.getShelfName()
        )).execute();

        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Shelf creation failed");
        }

        return result.records().getFirst().get("shelfId").asString();

    }

    public void deleteShelf(String shelfId){
        String Cypher = """
                MATCH (s: Shelf {shelfId : $shelfId, deleted : false})
                OPTIONAL MATCH (sp : ShelfPosition)-[r:HAS]->(s)
                SET s.deleted = true
                FOREACH(ignoreMe IN CASE WHEN r IS NOT NULL
                THEN [1] ELSE[] END |
                SET sp.occupied = false
                DELETE r)
                RETURN s.shelfId as shelfId
                """;

         var result = driver.executableQuery(Cypher).withParameters(Map.of(
                 "shelfId",shelfId
         )).execute();

         if(result.records().isEmpty()){
             throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Shelf not found");
         }

    }

    public ShelfResponse updateShelf(String shelfId,ShelfCreate shelf){
        String cypher = """
    MATCH (s:Shelf {shelfId : $shelfId,deleted : false})
    SET s.shelfName = coalesce($name,s.shelfName),
    s.partNumber = coalesce($part,s.partNumber)
    RETURN s.shelfId as shelfId,
    s.shelfName as shelfName,
    s.partNumber as partNumber
    """;
        var result = driver.executableQuery(cypher)
                .withParameters(Map.of(
                        "shelfId", shelfId,
                        "name" , shelf.getShelfName(),
                        "part" , shelf.getPartNumber()
                )).execute();
        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Shelf not found");
        }
        Record record = result.records().getFirst();


        return new ShelfResponse(
                record.get("shelfId").asString(),
                record.get("shelfName").asString(),
                record.get("partNumber").asString()

        );
    }

    public ShelfSummary getShelf(String shelfId){
        String cypher = """
                MATCH (s:Shelf {shelfId : $shelfId, deleted : false})
                OPTIONAL MATCH (sp : ShelfPosition)-[:HAS]->(s)
                OPTIONAL MATCH(d : Device)-[:HAS]->(sp)
                
                RETURN s.shelfId as shelfId,
                s.shelfName as shelfName,
                s.partNumber as partNumber,
                COALESCE(d.deviceName, 'Not attached') AS deviceName,
                COALESCE(sp.shelfPositionId ,'Not attached') AS shelfPositionId
                
                """;
        var result = driver.executableQuery(cypher)
                .withParameters(Map.of(
                        "shelfId" , shelfId
                )).execute();
        if(result.records().isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Shelf not found");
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

    public List<ShelfResponse> getAllShelves(){
        String cypher = """
                MATCH(s :Shelf {deleted : false})
                OPTIONAL MATCH (sp : ShelfPosition)-[:HAS]->(s)
                OPTIONAL MATCH (d : Device)-[:HAS]->(sp)
                RETURN s.shelfId as shelfId,
                s.shelfName as shelfName,
                s.partNumber as partNumber
                """;
        var result = driver.executableQuery(cypher).execute();

        return result.records().stream()
                .map(record -> {
                    return new ShelfResponse(
                            record.get("shelfId").asString(),
                            record.get("shelfName").asString(),
                            record.get("partNumber").asString()
                    );
                }).toList();
    }

    public List<ShelfResponse> getAvailableShelves(){
        String cypher = """
                MATCH (s:Shelf)
                WHERE s.deleted = false
                AND NOT (s)<-[:HAS]-(:ShelfPosition)
                RETURN s.shelfId as shelfId,
                s.shelfName as shelfName,
                s.partNumber as partNumber
                """;

        var result = driver.executableQuery(cypher).execute();

        List<ShelfResponse> shelves = new ArrayList<>();

        result.records().forEach(record -> {
            ShelfResponse res = new ShelfResponse(
                    record.get("shelfId").asString(),
                    record.get("shelfName").asString(),
                    record.get("partNumber").asString()
            );
            shelves.add(res);

        });
        return shelves;
    }


}
