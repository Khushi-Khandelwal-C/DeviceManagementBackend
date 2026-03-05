package com.example.DeviceManagement.service;



import com.example.DeviceManagement.dto.ShelfAdd;
import com.example.DeviceManagement.dto.ShelfCreate;
import com.example.DeviceManagement.dto.ShelfResponse;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Values;
import org.springframework.stereotype.Service;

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
                RETURN s.shelfId
                
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "shelfId" , shelfId,
                "partNumber" , shelf.getPartNumber(),
                "shelfName" , shelf.getShelfName()
        )).execute();

        return result.records().getFirst().get("shelfId").asString();

    }

    public void addShelfToShelfPosition(ShelfAdd shelf){
        String cypher = """
                MATCH (sp:ShelfPosition {shelfPositionId: $spId,deleted : false})
                MATCH (s:Shelf {shelfId: $shelfId,deleted : false})
                WHERE NOT (sp)-[:HAS]->(:Shelf {deleted : false})
                
                AND NOT (:ShelfPosition)-[:HAS]->(s)
                
                CREATE (sp)-[:HAS]->(s)
                SET sp.occupied = true
                RETURN sp.shelfPositionId as spId
                """;
        var result = driver.executableQuery(cypher)
                .withParameters(Map.of(
                        "spId" , shelf.getShelfPositionId(),
                        "shelfId" , shelf.getShelfId()
                )).execute();
        if(result.records().isEmpty()){
            throw new RuntimeException("Shelf already allocated or shelf position occupied");
        }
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
             throw new RuntimeException("Shelf not found");
         }

    }

    public void updateShelf(String shelfId,ShelfCreate shelf){
        String cypher = """
    MATCH (s:Shelf {shelfId : $shelfId,deleted : false})
    SET s.shelfName = $name,
    s.partNumber = $part
    RETURN s.id as shelfId;
    """;
        var result = driver.executableQuery(cypher)
                .withParameters(Map.of(
                        "shelfId", shelfId,
                        "name" , shelf.getShelfName(),
                        "part" , shelf.getPartNumber()
                )).execute();
        if(result.records().isEmpty()){
            throw new RuntimeException("Shelf Not found");
        }
    }

    public ShelfResponse getShelf(String shelfId){
        String cypher = """
                MATCH (s:Shelf {shelfId : $shelfId, deleted : false})
                RETURN s.shelfId as shelfId,
                s.shelfName as shelfName,
                s.partNumber as partNumber
                """;
        var result = driver.executableQuery(cypher)
                .withParameters(Map.of(
                        "shelfId" , shelfId
                )).execute();
        if(result.records().isEmpty()){
            throw new RuntimeException("Shelf Not found");
        }

        var record = result.records().getFirst();
        return new ShelfResponse(
                record.get("shelfId").asString(),
                record.get("shelfName").asString(),
                record.get("partNumber").asString()
        );
    }

//    public List<ShelfResponse> getAllShelves(){
//        String cypher = """
//                MATCH(s :Shelf {deleted : false})
//                OPTIONAL MATCH (sp : ShelfPosition)-[:HAS]->(s)
//                OPTIONAL MATCH (d : Device)-[:HAS]->(sp)
//                RETURN s.shelfId
//                """
//    }


}
