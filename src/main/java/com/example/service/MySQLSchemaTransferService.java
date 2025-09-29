package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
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

            // 1️⃣ Tables
            List<String> tables = sourceJdbcTemplate.query(
                    "SHOW TABLES",
                    (rs, rowNum) -> rs.getString(1)  // first column is table name
            );
            for (String table : tables) {
                String createTableSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE TABLE " + table,
                        (rs, rowNum) -> rs.getString(2) // second column contains CREATE TABLE statement
                );
                writer.write(createTableSql + ";\n\n");
            }

            // 2️⃣ Triggers
            List<String> triggers = sourceJdbcTemplate.query(
                    "SHOW TRIGGERS",
                    (rs, rowNum) -> rs.getString("Trigger")
            );
            for (String trigger : triggers) {
                String createTriggerSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE TRIGGER " + trigger,
                        (rs, rowNum) -> rs.getString("SQL Original Statement")
                );
                writer.write(createTriggerSql + ";\n\n");
            }

            // 3️⃣ Procedures
            List<String> procedures = sourceJdbcTemplate.query(
                    "SHOW PROCEDURE STATUS WHERE Db = DATABASE()",
                    (rs, rowNum) -> rs.getString("Name")
            );
            for (String procedure : procedures) {
                String createProcSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE PROCEDURE " + procedure,
                        (rs, rowNum) -> rs.getString("Create Procedure")
                );
                writer.write(createProcSql + ";\n\n");
            }

            // 4️⃣ Functions
            List<String> functions = sourceJdbcTemplate.query(
                    "SHOW FUNCTION STATUS WHERE Db = DATABASE()",
                    (rs, rowNum) -> rs.getString("Name")
            );
            for (String function : functions) {
                String createFuncSql = sourceJdbcTemplate.queryForObject(
                        "SHOW CREATE FUNCTION " + function,
                        (rs, rowNum) -> rs.getString("Create Function")
                );
                writer.write(createFuncSql + ";\n\n");
            }

            System.out.println("Schema exported to file: " + exportFilePath);
        }
    }

    // Step 2: Import schema from local file into target DB
    public void importSchemaFromFile() throws IOException {
        List<String> sqlStatements = Files.readAllLines(Paths.get(exportFilePath));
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
