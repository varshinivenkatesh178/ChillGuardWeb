
package com.chillguard.web;

import com.fazecast.jSerialComm.SerialPort;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class SerialReader {

    private static final String CLOUD_URL =
        "https://chillguardweb.onrender.com/api/sensor";

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();

    @PostConstruct
    public void startReading() {

        Thread thread = new Thread(() -> {

            SerialPort port = SerialPort.getCommPort("COM3");

            port.setComPortParameters(
                9600, 8,
                SerialPort.ONE_STOP_BIT,
                SerialPort.NO_PARITY
            );

            port.setComPortTimeouts(
                SerialPort.TIMEOUT_READ_SEMI_BLOCKING,
                10000, 0
            );

            if (!port.openPort()) {
                System.out.println("ERROR: Cannot open COM3");
                SensorData.connected = false;
                return;
            }

            System.out.println("ESP32 connected on COM3");
            SensorData.connected = true;

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                        port.getInputStream(),
                        StandardCharsets.UTF_8))) {

                while (!Thread.currentThread().isInterrupted()) {

                    try {
                        String line = reader.readLine();

                        if (line == null) continue;

                        line = line.trim();

                        if (line.isEmpty()) continue;

                        System.out.println("ESP32 DATA: " + line);

                        try {
                            if (line.startsWith("Temperature:")) {

                                String value = line
                                    .substring("Temperature:".length())
                                    .replace("C", "").trim();

                                SensorData.temperature =
                                    Double.parseDouble(value);
                            }
                            else if (line.startsWith("Humidity:")) {

                                String value = line
                                    .substring("Humidity:".length())
                                    .replace("%", "").trim();

                                SensorData.humidity =
                                    Double.parseDouble(value);
                            }
                            else if (line.startsWith("Fan Status:")) {

                                SensorData.fanStatus =
                                    line.substring("Fan Status:".length())
                                        .trim();

                                // Send one complete reading to Render
                                sendToCloud();
                            }

                        } catch (NumberFormatException e) {
                            System.out.println(
                                "Invalid sensor value: " + line
                            );
                        }

                    } catch (Exception e) {

                        if (e.getMessage() != null &&
                            e.getMessage().toLowerCase()
                                .contains("timed out")) {
                            continue;
                        }

                        System.out.println(
                            "Serial error: " + e.getMessage()
                        );

                        SensorData.connected = false;
                        break;
                    }
                }

            } catch (Exception e) {

                System.out.println(
                    "Serial connection error: " + e.getMessage()
                );

                SensorData.connected = false;

            } finally {
                port.closePort();
                System.out.println("COM3 connection closed.");
            }

        });

        thread.setName("ESP32-Serial-Reader");
        thread.setDaemon(true);
        thread.start();
    }

    private void sendToCloud() {

        String json = "{"
            + "\"temperature\":" + SensorData.temperature + ","
            + "\"humidity\":" + SensorData.humidity + ","
            + "\"fanStatus\":\"" + SensorData.fanStatus + "\","
            + "\"connected\":true"
            + "}";

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(CLOUD_URL))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(15))
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        httpClient.sendAsync(
            request,
            HttpResponse.BodyHandlers.ofString()
        ).whenComplete((response, error) -> {

            if (error != null) {
                System.out.println(
                    "Cloud forwarding error: " + error.getMessage()
                );
            } else {
                System.out.println(
                    "Cloud response: " + response.statusCode()
                );
            }
        });
    }
}
