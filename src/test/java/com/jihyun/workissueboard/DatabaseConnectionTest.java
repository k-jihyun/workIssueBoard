package com.jihyun.workissueboard;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void connectsToDatabaseAndExecutesSelectOne() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT 1 FROM DUAL")) {
            assertTrue(resultSet.next(), "SELECT 1 FROM DUAL should return a row");
            int result = resultSet.getInt(1);
            assertEquals(1, result);
            System.out.println("SELECT 1 FROM DUAL result: " + result);
        }
    }
}
