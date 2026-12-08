package com.example.poll;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ClassroomPollApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClassroomPollApplication.class, args);
        System.out.println("Classroom Poll Arena started at http://localhost:8087/");
    }
}
