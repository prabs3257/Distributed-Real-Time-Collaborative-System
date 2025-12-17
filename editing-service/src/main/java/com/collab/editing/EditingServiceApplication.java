package com.collab.editing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.cassandra.repository.config.EnableCassandraRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCassandraRepositories
@EnableScheduling
public class EditingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EditingServiceApplication.class, args);
    }

}
