package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Service
public class MySQLSchemaTransferService {

    @Autowired
    private JdbcTemplate sourceJdbcTemplate;

    @Autowired
    private JdbcTemplate targetJdbcTemplate;

    private final String exportFilePath = "schema_export.sql";

    // Step 1: Export schema to local file
    public void exportSchemaToFile() throws IOException {
        try (FileWriter writer = new FileWriter(exportFilePath)) {

            // 1. Tables
            List<String> tables = sourceJdbcTemplate.queryForList("SHOW TABLES", String.class);
            for (String table : tables) {
                String createTableSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE TABLE " + table, String.class,
                        (rs, rowNum) -> rs.getString(2)
                );
                writer.write(createTableSql + ";

");
            }

            // 2. Triggers
            List<String> triggers = sourceJdbcTemplate.queryForList(
                    "SHOW TRIGGERS", String.class,
                    (rs, rowNum) -> rs.getString("Trigger")
            );
            for (String trigger : triggers) {
                String createTriggerSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE TRIGGER " + trigger, String.class,
                        (rs, rowNum) -> rs.getString("SQL Original Statement")
                );
                writer.write(createTriggerSql + ";

");
            }

            // 3. Procedures
            List<String> procedures = sourceJdbcTemplate.queryForList(
                    "SHOW PROCEDURE STATUS WHERE Db = DATABASE()", String.class,
                    (rs, rowNum) -> rs.getString("Name")
            );
            for (String procedure : procedures) {
                String createProcSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE PROCEDURE " + procedure, String.class,
                        (rs, rowNum) -> rs.getString("Create Procedure")
                );
                writer.write(createProcSql + ";

");
            }

            // 4. Functions
            List<String> functions = sourceJdbcTemplate.queryForList(
                    "SHOW FUNCTION STATUS WHERE Db = DATABASE()", String.class,
                    (rs, rowNum) -> rs.getString("Name")
            );
            for (String function : functions) {
                String createFuncSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE FUNCTION " + function, String.class,
                        (rs, rowNum) -> rs.getString("Create Function")
                );
                writer.write(createFuncSql + ";

");
            }

            System.out.println("Schema exported to file: " + exportFilePath);
        }
    }

    // Step 2: Import schema from local file into target DB
    public void importSchemaFromFile() throws IOException {
        List<String> sqlStatements = java.nio.file.Files.readAllLines(java.nio.file.Paths.get(exportFilePath));
        StringBuilder sb = new StringBuilder();
        for (String line : sqlStatements) {
            sb.append(line).append("\n");
            if (line.trim().endsWith(";")) {
                targetJdbcTemplate.execute(sb.toString());
                sb.setLength(0);
            }
        }
        System.out.println("Schema imported to target DB successfully!");
    }
}