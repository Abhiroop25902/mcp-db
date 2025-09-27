package com.abhiroop.mcpdb.service;

import com.abhiroop.mcpdb.dto.SqlQueryRequest;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.*;
import java.util.regex.Pattern;


@Service
public class TableService {
    private final DataSource dataSource;
    private static final Pattern FORBIDDEN = Pattern.compile(
            "\\b(INSERT|UPDATE|DELETE|MERGE|DROP|ALTER|CREATE|TRUNCATE|GRANT|REVOKE|;|--|/\\*)\\b",
            Pattern.CASE_INSENSITIVE);

    @Autowired
    public TableService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Tool(description = "Get all the table names with their columns")
    public List<Map<String, Object>> getTableDetails() throws Exception {
        try (Connection c = dataSource.getConnection()) {
            DatabaseMetaData md = c.getMetaData();
            String catalog = c.getCatalog();
            String schema = c.getSchema();
            ResultSet trs = md.getTables(catalog, schema, "%", new String[] {"TABLE"});
            List<Map<String,Object>> tables = new ArrayList<>();
            while (trs.next()) {
                String tableName = trs.getString("TABLE_NAME");
                Map<String,Object> table = new HashMap<>();
                table.put("table", tableName);
                List<Map<String,String>> cols = new ArrayList<>();
                ResultSet crs = md.getColumns(catalog, schema, tableName, "%");
                while (crs.next()) {
                    Map<String,String> col = new HashMap<>();
                    col.put("name", crs.getString("COLUMN_NAME"));
                    col.put("type", crs.getString("TYPE_NAME"));
                    cols.add(col);
                }
                crs.close();
                table.put("columns", cols);
                tables.add(table);
            }
            trs.close();
            return tables;
        }
    }

    @Tool(description = "Execute provided sql command. Only SELECT statements are allowed. Only JDBC Dialect will be executed")
    public ResponseEntity<?> executeSelectSqlCommand(
            @ToolParam(description = "This param requires the db name, the sql with ? as wildcard params, and array of params and an optional maxRow (which will default to 500 if not provided)")
            SqlQueryRequest sqlQueryRequest
    ) {
        if (sqlQueryRequest == null || sqlQueryRequest.sql() == null) {
            return ResponseEntity.badRequest().body("sql is required");
        }

        String sql = sqlQueryRequest.sql().trim();

        if (FORBIDDEN.matcher(sql).find()) {
            return ResponseEntity.badRequest().body("query contains forbidden keywords or comments");
        }

        if (!sql.regionMatches(true, 0, "SELECT", 0, 6)) {
            return ResponseEntity.badRequest().body("only SELECT queries allowed");
        }

        try {
            JdbcTemplate jt = new JdbcTemplate(dataSource);
            Integer maxRows = Optional.ofNullable(sqlQueryRequest.maxRows()).orElse(500);
            jt.setMaxRows(maxRows);

            List<Map<String, Object>> rows = (sqlQueryRequest.params() == null || sqlQueryRequest.params().length == 0)
                    ? jt.queryForList(sql)
                    : jt.queryForList(sql, sqlQueryRequest.params());

            return ResponseEntity.ok(Map.of(
                    "rowCount", rows.size(),
                    "rows", rows
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }

    }

}
