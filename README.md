# MCP DB

This project is a simple mcp server to expose a database to an MCP supported LLM Client. 

Only two tools are provided
1. getTableDetails(): provides all the tables in the db specified in application.properties for LLM to get details about the data
2. executeSelectSqlCommand(): returns the SQL result if valid, else gives error response

For this repo I have provided two files as a sample data (chinook) in scr/main/java/resources
1. data.sql
2. schema.sql
Please remove these files before you connect your own database

The mcp server will be exposed in http://localhost:8080/sse 

## Sample

![img.png](img.png)