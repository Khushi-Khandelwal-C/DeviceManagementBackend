package com.example.DeviceManagement.service;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Service;

@Service
public class TestNeo4jService {
    private final Driver driver;


    public TestNeo4jService(Driver driver) {
        this.driver = driver;
    }
    public String testConnection(){
        try(Session session = driver.session()){
            return session.run("RETURN 'Neo4j connected!' AS msg")
                    .single()
                    .get("msg")
                    .asString();
        }
    }

}
