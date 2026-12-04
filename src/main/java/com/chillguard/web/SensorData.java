
package com.chillguard.web;

public class SensorData {

    public static volatile double temperature = 0.0;
    public static volatile double humidity = 0.0;
    public static volatile String fanStatus = "WAITING";
    public static volatile boolean connected = false;
}
