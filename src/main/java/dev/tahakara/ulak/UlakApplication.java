package dev.tahakara.ulak;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UlakApplication {
    public static void main(String[] args) {
		SpringApplication.run(UlakApplication.class, args);
        System.out.println("asdas");
	}

}
