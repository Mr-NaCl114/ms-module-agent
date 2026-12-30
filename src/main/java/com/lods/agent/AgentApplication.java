package com.lods.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication(scanBasePackages = {
        "com.lods.agent",
        "com.lods.beans.tool"
        // TODO:外置独立TOOL
})
@MapperScan("com.lods.agent.infrastructure.repo.mapper")
@ConfigurationPropertiesScan
public class AgentApplication {

    static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
        System.out.println("\n========================= Agent Init Done =========================\n");
    }

}
