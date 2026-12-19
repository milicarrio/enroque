package com.enroque;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EnroqueApplication {

    public static void main(String[] args) {
        // PostgreSQL rechaza "America/Buenos_Aires", el nombre viejo que Java puede tomar de Windows.
        TimeZone.setDefault(TimeZone.getTimeZone("America/Argentina/Buenos_Aires"));
        SpringApplication.run(EnroqueApplication.class, args);
    }
}
