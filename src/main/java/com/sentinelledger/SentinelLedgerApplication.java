package com.sentinelledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;
@SpringBootApplication
public class SentinelLedgerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentinelLedgerApplication.class, args);
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
