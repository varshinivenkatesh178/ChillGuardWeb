
package com.chillguard.web;

import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api")
public class CloudDataController {

    private static final Map<String, Object> latest =
            new ConcurrentHashMap<>();

    @PostMapping("/sensor")
    public Map<String, Object> receiveSensorData(
            @RequestBody Map<String, Object> data) {

        latest.putAll(data);
        latest.put("connected", true);

        System.out.println("Cloud received sensor data: " + latest);

        return latest;
    }

    @GetMapping("/sensor")
    public Map<String, Object> getSensorData() {

        if (latest.isEmpty()) {
            Map<String, Object> waiting = new ConcurrentHashMap<>();
            waiting.put("connected", false);
            waiting.put("message", "Waiting for ESP32 data");
            return waiting;
        }

        return latest;
    }
}
