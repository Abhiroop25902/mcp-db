package com.abhiroop.mcpdb;

import com.abhiroop.mcpdb.service.TableService;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpdbApplication {

    static void main(String[] args) {
        SpringApplication.run(McpdbApplication.class, args);
    }


    @Bean
    public MethodToolCallbackProvider tableTools(TableService tableService) {
        return MethodToolCallbackProvider.builder().toolObjects(tableService).build();
    }
}
