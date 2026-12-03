package br.com.hotelaurora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class HotelAuroraApplication {

    public static void main(String[] args) {
        SpringApplication.run(HotelAuroraApplication.class, args);
    }
}
