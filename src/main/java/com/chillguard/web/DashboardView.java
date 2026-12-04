
package com.chillguard.web;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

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

    public DashboardView(CloudDataController cloudDataController) {

        this.cloudDataController = cloudDataController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background", "#f1f5f9")
                .set("font-family", "Arial")
                .set("align-items", "center");

        H2 title = new H2("CHILL GUARD");
        title.getStyle()
                .set("color", "#0f172a")
                .set("font-size", "32px")
                .set("margin-bottom", "0");

        Span subtitle = new Span("Smart Hostel Cooling System");
        subtitle.getStyle()
                .set("color", "#64748b")
                .set("font-size", "16px");

        connectionBadge = new Span("● ESP32 DISCONNECTED");
        connectionBadge.getStyle()
                .set("background", "#fee2e2")
                .set("color", "#b91c1c")
                .set("padding", "10px 18px")
                .set("border-radius", "20px")
                .set("font-weight", "bold");

        Div temperatureCard = createCard(
                "TEMPERATURE",
                "0.0 °C"
        );

        temperatureValue = (Span) temperatureCard.getChildren()
                .filter(component -> component instanceof Span)
                .reduce((first, second) -> second)
                .orElseThrow();

        Div humidityCard = createCard(
                "HUMIDITY",
                "0.0 %"
        );

        humidityValue = (Span) humidityCard.getChildren()
                .filter(component -> component instanceof Span)
                .reduce((first, second) -> second)
                .orElseThrow();

        Div fanCard = createCard(
                "FAN STATUS",
                "WAITING"
        );

        fanValue = (Span) fanCard.getChildren()
                .filter(component -> component instanceof Span)
                .reduce((first, second) -> second)
                .orElseThrow();

        Div cards = new Div(
                temperatureCard,
                humidityCard,
                fanCard
        );

        cards.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(180px, 1fr))")
                .set("gap", "18px")
                .set("width", "100%")
                .set("max-width", "850px");

        H3 roomTitle = new H3("ROOM CONDITION");

        roomBadge = new Span("WAITING FOR SENSOR DATA");
        roomBadge.getStyle()
                .set("background", "#e2e8f0")
                .set("color", "#334155")
                .set("padding", "12px 20px")
                .set("border-radius", "12px")
                .set("font-weight", "bold");

        lastUpdate = new Span("Waiting for ESP32 connection...");
        lastUpdate.getStyle()
                .set("color", "#64748b")
                .set("font-size", "13px");

        add(
                title,
                subtitle,
                connectionBadge,
                cards,
                roomTitle,
                roomBadge,
                lastUpdate
        );

        setDefaultHorizontalComponentAlignment(
                Alignment.CENTER
        );

        UI ui = UI.getCurrent();

        ui.setPollInterval(1000);

        ui.addPollListener(event -> updateDashboard());

        updateDashboard();
    }

    private Div createCard(String heading, String initialValue) {

        Div card = new Div();

        card.getStyle()
                .set("background", "white")
                .set("padding", "25px")
                .set("border-radius", "16px")
                .set("box-shadow", "0 4px 12px rgba(0,0,0,0.06)")
                .set("min-width", "180px")
                .set("text-align", "center");

        Span label = new Span(heading);
        label.getStyle()
                .set("display", "block")
                .set("color", "#64748b")
                .set("font-size", "13px")
                .set("font-weight", "bold")
                .set("margin-bottom", "15px");

        Span value = new Span(initialValue);
        value.getStyle()
                .set("display", "block")
                .set("color", "#0f172a")
                .set("font-size", "28px")
                .set("font-weight", "bold");

        card.add(label, value);

        return card;
    }

    private void updateDashboard() {

        double temperature;
        double humidity;
        String fanStatus;

        if (SensorData.connected) {

            // Local dashboard: read directly from ESP32
            temperature = SensorData.temperature;
            humidity = SensorData.humidity;
            fanStatus = SensorData.fanStatus;

        } else {

            // Online dashboard: read data received by Render
            Map<String, Object> data =
                    cloudDataController.getSensorData();

            boolean connected =
                    Boolean.TRUE.equals(data.get("connected"));

            if (!connected) {

                connectionBadge.setText("● ESP32 DISCONNECTED");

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

                lastUpdate.setText("Invalid cloud sensor data");
                return;
            }
        }

        temperatureValue.setText(
                String.format("%.1f °C", temperature)
        );

        humidityValue.setText(
                String.format("%.1f %%", humidity)
        );

        fanValue.setText(fanStatus);

        connectionBadge.setText("● ESP32 CONNECTED");

        connectionBadge.getStyle()
                .set("background", "#dcfce7")
                .set("color", "#15803d");

        lastUpdate.setText(
                "Live sensor data received successfully"
        );

        if (temperature >= 30) {

            roomBadge.setText("HOT - COOLING REQUIRED");

            roomBadge.getStyle()
                    .set("background", "#fee2e2")
                    .set("color", "#b91c1c");

        } else {

            roomBadge.setText("NORMAL - COMFORTABLE");

            roomBadge.getStyle()
                    .set("background", "#dcfce7")
                    .set("color", "#15803d");
        }
    }
}
