
package com.chillguard.web;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Route("")
public class DashboardView extends VerticalLayout {

    private final CloudDataController cloudDataController;

    private Span temperatureValue;
    private Span humidityValue;
    private Span fanValue;
    private Span connectionBadge;
    private Span roomBadge;
    private Span lastUpdate;
    private Span temperatureSummary;
    private Span humiditySummary;

    private Div temperatureChart;
    private Div humidityChart;

    private final ArrayDeque<Double> temperatureHistory =
            new ArrayDeque<>();

    private final ArrayDeque<Double> humidityHistory =
            new ArrayDeque<>();

    private static final int MAX_HISTORY = 24;

    public DashboardView(CloudDataController cloudDataController) {

        this.cloudDataController = cloudDataController;

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background", "#f1f5f9")
                .set("font-family", "Arial, sans-serif")
                .set("overflow-x", "hidden");

        // HEADER
        Div header = new Div();

        header.getStyle()
                .set("background",
                        "linear-gradient(120deg,#0f172a,#164e63)")
                .set("padding", "30px 5%")
                .set("width", "100%")
                .set("box-sizing", "border-box")
                .set("color", "white");

        H2 title = new H2("CHILL GUARD");
        title.getStyle()
                .set("font-size", "30px")
                .set("font-weight", "bold")
                .set("margin", "0")
                .set("color", "white");

        Span subtitle = new Span(
                "SMART HOSTEL COOLING SYSTEM | IoT MONITORING"
        );

        subtitle.getStyle()
                .set("color", "#bae6fd")
                .set("font-size", "12px")
                .set("letter-spacing", "2px");

        Span headerInfo = new Span(
                "Real-time Temperature & Humidity Monitoring"
        );

        headerInfo.getStyle()
                .set("display", "block")
                .set("margin-top", "15px")
                .set("color", "#e2e8f0");

        header.add(title, subtitle, headerInfo);

        // MAIN CONTENT
        Div content = new Div();

        content.getStyle()
                .set("width", "100%")
                .set("max-width", "1200px")
                .set("margin", "auto")
                .set("padding", "25px")
                .set("box-sizing", "border-box");

        // CONNECTION STATUS
        Div statusPanel = new Div();

        statusPanel.getStyle()
                .set("display", "flex")
                .set("justify-content", "space-between")
                .set("align-items", "center")
                .set("flex-wrap", "wrap")
                .set("gap", "12px")
                .set("margin-bottom", "22px");

        H3 overview = new H3("Dashboard Overview");
        overview.getStyle()
                .set("margin", "0")
                .set("color", "#0f172a");

        connectionBadge = new Span("● ESP32 DISCONNECTED");

        connectionBadge.getStyle()
                .set("background", "#fee2e2")
                .set("color", "#b91c1c")
                .set("padding", "10px 16px")
                .set("border-radius", "30px")
                .set("font-size", "12px")
                .set("font-weight", "bold");

        statusPanel.add(overview, connectionBadge);

        // SENSOR CARDS
        temperatureValue = new Span("-- °C");
        humidityValue = new Span("-- %");
        fanValue = new Span("WAITING");

        Div temperatureCard = createCard(
                "TEMPERATURE",
                temperatureValue,
                "#f97316",
                "Current room temperature"
        );

        Div humidityCard = createCard(
                "HUMIDITY",
                humidityValue,
                "#0284c7",
                "Current room humidity"
        );

        Div fanCard = createCard(
                "FAN STATUS",
                fanValue,
                "#059669",
                "Automatic cooling system"
        );

        Span systemValue = new Span("ONLINE");

        Div systemCard = createCard(
                "MONITORING",
                systemValue,
                "#7c3aed",
                "Sensor monitoring status"
        );

        Div cards = new Div(
                temperatureCard,
                humidityCard,
                fanCard,
                systemCard
        );

        cards.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit,minmax(210px,1fr))")
                .set("gap", "18px")
                .set("margin-bottom", "28px");

        // CHART SECTION
        Div chartGrid = new Div();

        chartGrid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit,minmax(280px,1fr))")
                .set("gap", "18px")
                .set("margin-bottom", "25px");

        temperatureChart = new Div();
        humidityChart = new Div();

        temperatureSummary = new Span(
                "Waiting for readings..."
        );

        humiditySummary = new Span(
                "Waiting for readings..."
        );

        Div temperaturePanel = createChartPanel(
                "Temperature History",
                "Recent readings in °C",
                temperatureChart,
                temperatureSummary
        );

        Div humidityPanel = createChartPanel(
                "Humidity History",
                "Recent readings in %",
                humidityChart,
                humiditySummary
        );

        chartGrid.add(temperaturePanel, humidityPanel);

        // ROOM CONDITION
        Div conditionPanel = new Div();

        conditionPanel.getStyle()
                .set("background", "white")
                .set("padding", "24px")
                .set("border-radius", "18px")
                .set("box-shadow",
                        "0 4px 15px rgba(15,23,42,0.06)")
                .set("margin-bottom", "20px");

        H3 conditionTitle = new H3("ROOM CONDITION");

        conditionTitle.getStyle()
                .set("margin-top", "0")
                .set("color", "#0f172a");

        roomBadge = new Span("WAITING FOR SENSOR DATA");

        roomBadge.getStyle()
                .set("display", "inline-block")
                .set("background", "#e2e8f0")
                .set("color", "#334155")
                .set("padding", "12px 18px")
                .set("border-radius", "12px")
                .set("font-weight", "bold");

        Span thresholdInfo = new Span(
                "Cooling threshold: 30 °C"
        );

        thresholdInfo.getStyle()
                .set("display", "block")
                .set("margin-top", "14px")
                .set("color", "#64748b")
                .set("font-size", "13px");

        conditionPanel.add(
                conditionTitle,
                roomBadge,
                thresholdInfo
        );

        // LAST UPDATED
        Div footer = new Div();

        footer.getStyle()
                .set("background", "#0f172a")
                .set("padding", "18px")
                .set("border-radius", "14px")
                .set("text-align", "center");

        lastUpdate = new Span("Waiting for ESP32 connection...");

        lastUpdate.getStyle()
                .set("color", "#cbd5e1")
                .set("font-size", "13px");

        footer.add(lastUpdate);

        content.add(
                statusPanel,
                cards,
                chartGrid,
                conditionPanel,
                footer
        );

        add(header, content);

        // LIVE REFRESH
        UI ui = UI.getCurrent();

        ui.setPollInterval(2000);

        ui.addPollListener(event -> updateDashboard());

        updateDashboard();
    }

    // SENSOR CARD
    private Div createCard(
            String heading,
            Span value,
            String accent,
            String description) {

        Div card = new Div();

        card.getStyle()
                .set("background", "white")
                .set("padding", "24px")
                .set("border-radius", "18px")
                .set("box-shadow",
                        "0 4px 15px rgba(15,23,42,0.06)")
                .set("border-top", "4px solid " + accent)
                .set("min-width", "0");

        Span label = new Span(heading);

        label.getStyle()
                .set("display", "block")
                .set("font-size", "12px")
                .set("font-weight", "bold")
                .set("letter-spacing", "1px")
                .set("color", "#64748b")
                .set("margin-bottom", "16px");

        value.getStyle()
                .set("display", "block")
                .set("font-size", "30px")
                .set("font-weight", "bold")
                .set("color", accent)
                .set("margin-bottom", "12px");

        Span info = new Span(description);

        info.getStyle()
                .set("font-size", "12px")
                .set("color", "#94a3b8");

        card.add(label, value, info);

        return card;
    }

    // CHART PANEL
    private Div createChartPanel(
            String heading,
            String description,
            Div chart,
            Span summary) {

        Div panel = new Div();

        panel.getStyle()
                .set("background", "white")
                .set("padding", "22px")
                .set("border-radius", "18px")
                .set("box-shadow",
                        "0 4px 15px rgba(15,23,42,0.06)")
                .set("min-width", "0");

        H3 title = new H3(heading);

        title.getStyle()
                .set("margin", "0")
                .set("font-size", "18px")
                .set("color", "#0f172a");

        Span info = new Span(description);

        info.getStyle()
                .set("display", "block")
                .set("margin-top", "7px")
                .set("margin-bottom", "20px")
                .set("font-size", "12px")
                .set("color", "#94a3b8");

        chart.getStyle()
                .set("height", "145px")
                .set("display", "flex")
                .set("align-items", "flex-end")
                .set("justify-content", "space-between")
                .set("gap", "4px")
                .set("padding", "10px 0")
                .set("border-bottom", "1px solid #e2e8f0")
                .set("overflow", "hidden");

        summary.getStyle()
                .set("display", "block")
                .set("font-size", "12px")
                .set("color", "#64748b")
                .set("margin-top", "14px");

        panel.add(title, info, chart, summary);

        return panel;
    }

    // DRAW HISTORY BARS
    private void drawChart(
            Div chart,
            ArrayDeque<Double> history,
            String color,
            double maximum) {

        chart.removeAll();

        for (Double reading : history) {

            double percentage =
                    (reading / maximum) * 100.0;

            percentage = Math.max(
                    5,
                    Math.min(100, percentage)
            );

            Div bar = new Div();

            bar.setTitle(String.format("%.1f", reading));

            bar.getStyle()
                    .set("height", percentage + "%")
                    .set("flex", "1")
                    .set("min-width", "3px")
                    .set("max-width", "18px")
                    .set("background", color)
                    .set("border-radius", "5px 5px 0 0")
                    .set("transition", "height 0.3s ease");

            chart.add(bar);
        }
    }

    // READ SENSOR DATA
    private void updateDashboard() {

        double temperature;
        double humidity;
        String fanStatus;

        if (SensorData.connected) {

            temperature = SensorData.temperature;
            humidity = SensorData.humidity;
            fanStatus = SensorData.fanStatus;

        } else {

            Map<String, Object> data =
                    cloudDataController.getSensorData();

            boolean connected =
                    Boolean.TRUE.equals(data.get("connected"));

            if (!connected) {

                connectionBadge.setText(
                        "● ESP32 DISCONNECTED"
                );

                connectionBadge.getStyle()
                        .set("background", "#fee2e2")
                        .set("color", "#b91c1c");

                lastUpdate.setText(
                        "Waiting for cloud sensor data..."
                );

                return;
            }

            try {

                temperature = Double.parseDouble(
                        String.valueOf(data.get("temperature"))
                );

                humidity = Double.parseDouble(
                        String.valueOf(data.get("humidity"))
                );

                fanStatus = String.valueOf(
                        data.get("fanStatus")
                );

            } catch (Exception e) {

                lastUpdate.setText(
                        "Invalid cloud sensor data"
                );

                return;
            }
        }

        // UPDATE SENSOR CARDS
        temperatureValue.setText(
                String.format("%.1f °C", temperature)
        );

        humidityValue.setText(
                String.format("%.1f %%", humidity)
        );

        fanValue.setText(fanStatus);

        connectionBadge.setText(
                "● ESP32 CONNECTED"
        );

        connectionBadge.getStyle()
                .set("background", "#dcfce7")
                .set("color", "#15803d");

        // SAVE HISTORY
        addReading(temperatureHistory, temperature);
        addReading(humidityHistory, humidity);

        // DRAW CHARTS
        drawChart(
                temperatureChart,
                temperatureHistory,
                "#f97316",
                50.0
        );

        drawChart(
                humidityChart,
                humidityHistory,
                "#0284c7",
                100.0
        );

        temperatureSummary.setText(
                String.format(
                        "Latest: %.1f °C | Samples: %d",
                        temperature,
                        temperatureHistory.size()
                )
        );

        humiditySummary.setText(
                String.format(
                        "Latest: %.1f %% | Samples: %d",
                        humidity,
                        humidityHistory.size()
                )
        );

        // ROOM CONDITION
        if (temperature >= 30) {

            roomBadge.setText(
                    "HOT - COOLING REQUIRED"
            );

            roomBadge.getStyle()
                    .set("background", "#fee2e2")
                    .set("color", "#b91c1c");

        } else {

            roomBadge.setText(
                    "NORMAL - COMFORTABLE"
            );

            roomBadge.getStyle()
                    .set("background", "#dcfce7")
                    .set("color", "#15803d");
        }

        // FAN INDICATOR
        if ("ON".equalsIgnoreCase(fanStatus)) {

            fanValue.getStyle()
                    .set("color", "#059669");

        } else {

            fanValue.getStyle()
                    .set("color", "#64748b");
        }

        lastUpdate.setText(
                "● Live sensor data | Updated successfully"
        );
    }

    private void addReading(
            ArrayDeque<Double> history,
            double value) {

        history.addLast(value);

        while (history.size() > MAX_HISTORY) {
            history.removeFirst();
        }
    }
}
