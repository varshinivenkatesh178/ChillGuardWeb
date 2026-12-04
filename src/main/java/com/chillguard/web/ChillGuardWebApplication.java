
package com.chillguard.web;

import java.awt.Desktop;
import java.net.URI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class ChillGuardWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChillGuardWebApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openDashboard() {

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(
                    new URI("http://localhost:8080/")
                );

                System.out.println("Chill Guard Dashboard opened!");
            } else {
                System.out.println(
                    "Open http://localhost:8080/ manually"
                );
            }

        } catch (Exception e) {
            System.out.println(
                "Could not open browser: " + e.getMessage()
            );
        }
    }
}
