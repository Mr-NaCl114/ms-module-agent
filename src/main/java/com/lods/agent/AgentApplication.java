package com.lods.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AgentApplication {

    static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
        System.out.println("========================= Agent Init Done =========================");
    }

}
