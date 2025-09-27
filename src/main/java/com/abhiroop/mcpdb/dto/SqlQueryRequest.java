package com.abhiroop.mcpdb.dto;

public record SqlQueryRequest (String sql, Object[] params, Integer maxRows) {}