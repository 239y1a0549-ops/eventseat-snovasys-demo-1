package com.eventseat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EventSeatApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventSeatApplication.class, args);
    }
}
