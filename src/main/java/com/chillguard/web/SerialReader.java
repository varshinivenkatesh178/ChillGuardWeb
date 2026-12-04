
package com.chillguard.web;

import com.fazecast.jSerialComm.SerialPort;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class SerialReader {

    @PostConstruct
    public void startReading() {

        Thread thread = new Thread(() -> {

            SerialPort port = SerialPort.getCommPort("COM3");

            port.setComPortParameters(
                9600,
                8,
                SerialPort.ONE_STOP_BIT,
                SerialPort.NO_PARITY
            );

            // Wait up to 10 seconds for incoming serial data
            port.setComPortTimeouts(
                SerialPort.TIMEOUT_READ_SEMI_BLOCKING,
                10000,
                0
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
                        StandardCharsets.UTF_8
                    ))) {

                while (!Thread.currentThread().isInterrupted()) {

                    try {
                        String line = reader.readLine();

                        if (line == null) {
                            continue;
                        }

                        line = line.trim();

                        if (line.isEmpty()) {
                            continue;
                        }

                        System.out.println("ESP32 DATA: " + line);

                        try {
                            if (line.startsWith("Temperature:")) {

                                String value = line
                                    .substring("Temperature:".length())
                                    .replace("C", "")
                                    .trim();

                                SensorData.temperature =
                                    Double.parseDouble(value);
                            }

                            else if (line.startsWith("Humidity:")) {

                                String value = line
                                    .substring("Humidity:".length())
                                    .replace("%", "")
                                    .trim();

                                SensorData.humidity =
                                    Double.parseDouble(value);
                            }

                            else if (line.startsWith("Fan Status:")) {

                                SensorData.fanStatus =
                                    line.substring("Fan Status:".length())
                                        .trim();
                            }

                        } catch (NumberFormatException e) {
                            System.out.println(
                                "Invalid sensor value: " + line
                            );
                        }

                    } catch (Exception e) {

                        // A read timeout should not stop the reader.
                        if (e.getMessage() != null &&
                            e.getMessage().toLowerCase().contains("timed out")) {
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
}
