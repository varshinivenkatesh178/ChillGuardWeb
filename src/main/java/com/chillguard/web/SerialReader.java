
package com.chillguard.web;

import com.fazecast.jSerialComm.SerialPort;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

@Component
public class SerialReader {

    private static final String PORT_NAME = "COM3";
    private static final int BAUD_RATE = 9600;

    private static final String CLOUD_URL =
            "https://chillguardweb.onrender.com/api/sensor";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private volatile double temperature = 0;
    private volatile double humidity = 0;
    private volatile String fanStatus = "WAITING";

    @PostConstruct
    public void startReading() {
        Thread thread = new Thread(this::readSerialData);
        thread.setName("ESP32-Serial-Reader");
        thread.setDaemon(true);
        thread.start();
    }

    private void readSerialData() {

        SerialPort port = SerialPort.getCommPort(PORT_NAME);

        port.setBaudRate(BAUD_RATE);
        port.setNumDataBits(8);
        port.setNumStopBits(SerialPort.ONE_STOP_BIT);
        port.setParity(SerialPort.NO_PARITY);

        // Non-blocking reads: no timeout exception
        port.setComPortTimeouts(
                SerialPort.TIMEOUT_NONBLOCKING, 0, 0
        );

        if (!port.openPort()) {
            System.out.println("ERROR: Cannot open COM3");
            return;
        }

        System.out.println("ESP32 connected on COM3");

        StringBuilder buffer = new StringBuilder();

        try {
            while (port.isOpen()) {

                int available = port.bytesAvailable();

                if (available <= 0) {
                    Thread.sleep(50);
                    continue;
                }

                byte[] data = new byte[available];
                int count = port.readBytes(data, data.length);

                if (count <= 0) {
                    continue;
                }

                for (int i = 0; i < count; i++) {

                    char ch = (char) (data[i] & 0xFF);

                    if (ch == '\n') {
                        String line = buffer.toString().trim();
                        buffer.setLength(0);

                        if (!line.isEmpty()) {
                            processLine(line);
                        }

                    } else if (ch != '\r') {
                        buffer.append(ch);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Serial error: " + e.getMessage()
            );

        } finally {
            if (port.isOpen()) {
                port.closePort();
            }
            System.out.println("ESP32 serial connection closed.");
        }
    }

    private void processLine(String line) {

        System.out.println("ESP32 DATA: " + line);

        try {

            if (line.startsWith("Temperature:")) {

                String value = line.substring(
                        line.indexOf(":") + 1
                ).replace("C", "").trim();

                temperature = Double.parseDouble(value);
                SensorData.temperature = temperature;

            } else if (line.startsWith("Humidity:")) {

                String value = line.substring(
                        line.indexOf(":") + 1
                ).replace("%", "").trim();

                humidity = Double.parseDouble(value);
                SensorData.humidity = humidity;

            } else if (
                    line.startsWith("FAN COMMAND:")
                    || line.startsWith("Fan Status:")
            ) {

                fanStatus = line.substring(
                        line.indexOf(":") + 1
                ).trim();

                SensorData.fanStatus = fanStatus;
                SensorData.connected = true;

                System.out.println("Fan Status: " + fanStatus);

                sendToCloud();
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid reading: " + line);
        }
    }

    private void sendToCloud() {

        String json = String.format(
                Locale.US,
                "{\"temperature\":%.2f,\"humidity\":%.2f,"
                + "\"fanStatus\":\"%s\",\"connected\":true}",
                temperature,
                humidity,
                fanStatus
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(CLOUD_URL))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        client.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenAccept(response -> {

            System.out.println(
                    "Cloud response: " + response.statusCode()
            );

        }).exceptionally(error -> {

            System.out.println(
                    "Cloud sending error: " + error.getMessage()
            );

            return null;
        });
    }
}
