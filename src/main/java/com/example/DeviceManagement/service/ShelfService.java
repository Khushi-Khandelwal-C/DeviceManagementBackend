package com.example.DeviceManagement.service;



import com.example.DeviceManagement.dto.Shelf;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShelfService {
    private final Driver driver;

    public String createShelf(Shelf shelf){
        String shelfId = UUID.randomUUID().toString();

        String cypher = """
                MATCH (sp : ShelfPosition {shelfPositionId : $shelfPositionId, deleted : false})
                WHERE NOT (sp)-[:HAS]-(:Shelf {deleted : false})
                CREATE ( s: Shelf {
                shelfId : $shelfId,
                partNumber : $partNumber,
                shelfName : $shelfName,
                deleted : false
                })
                MERGE (sp)-[:HAS]->(s)
                RETURN s.shelfId AS shelfId
                
                """;
        var result = driver.executableQuery(cypher).withParameters(Map.of(
                "shelfId" , shelfId,
                "partNumber" , shelf.getPartNumber(),
                "shelfName" , shelf.getShelfName(),
                "shelfPositionId" ,shelf.getShelfPositionId()
        )).execute();

        if(result.records().isEmpty()){
            throw new RuntimeException("ShelfPosition not found OR already occupied");
        }

        return result.records().getFirst().get("shelfId").asString();

    }


}
