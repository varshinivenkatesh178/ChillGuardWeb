
package com.chillguard.web;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

@Route("")
public class DashboardView extends VerticalLayout {

    private final H1 temperatureValue = new H1("-- °C");
    private final H1 humidityValue = new H1("-- %");
    private final H1 fanValue = new H1("WAITING");

    private final Span connectionBadge = new Span("CONNECTING...");
    private final Span roomBadge = new Span("WAITING FOR DATA");

    private final Paragraph lastUpdate =
            new Paragraph("Waiting for ESP32 sensor data...");

    public DashboardView() {

        setSizeFull();
        setPadding(true);
        setSpacing(false);

        getStyle()
            .set("background", "#f5f3ff")
            .set("font-family", "Arial, sans-serif")
            .set("box-sizing", "border-box");

        // Header
        H1 title = new H1("CHILL GUARD");
        title.getStyle()
            .set("color", "#5b21b6")
            .set("font-size", "34px")
            .set("font-weight", "800")
            .set("margin", "0");

        Paragraph subtitle =
                new Paragraph("SMART HOSTEL COOLING SYSTEM");

        subtitle.getStyle()
            .set("color", "#7c3aed")
            .set("font-size", "13px")
            .set("font-weight", "bold")
            .set("letter-spacing", "2px")
            .set("margin-top", "5px");

        Div header = new Div(title, subtitle);
        header.getStyle()
            .set("text-align", "center")
            .set("margin", "15px 0 30px 0");

        // Connection status
        connectionBadge.getStyle()
            .set("background", "#ede9fe")
            .set("color", "#6d28d9")
            .set("padding", "9px 18px")
            .set("border-radius", "20px")
            .set("font-size", "12px")
            .set("font-weight", "bold");

        Div connectionBox = new Div(connectionBadge);
        connectionBox.getStyle()
            .set("text-align", "center")
            .set("margin-bottom", "25px");

        // Section heading
        H2 heading = new H2("ROOM MONITORING");
        heading.getStyle()
            .set("color", "#312e81")
            .set("font-size", "20px")
            .set("text-align", "center");

        // Monitoring cards
        Div temperatureCard =
                createCard("TEMPERATURE", temperatureValue,
                        "🌡", "#f97316");

        Div humidityCard =
                createCard("HUMIDITY", humidityValue,
                        "💧", "#0891b2");

        Div fanCard =
                createCard("FAN STATUS", fanValue,
                        "🌀", "#16a34a");

        Div cards = new Div(
                temperatureCard,
                humidityCard,
                fanCard
        );

        cards.getStyle()
            .set("display", "grid")
            .set("grid-template-columns",
                    "repeat(auto-fit, minmax(210px, 1fr))")
            .set("gap", "20px")
            .set("width", "100%")
            .set("max-width", "950px")
            .set("margin", "15px auto 30px auto");

        // Room condition
        H2 roomHeading = new H2("ROOM CONDITION");
        roomHeading.getStyle()
            .set("font-size", "16px")
            .set("color", "#6b7280");

        roomBadge.getStyle()
            .set("background", "#ede9fe")
            .set("color", "#5b21b6")
            .set("padding", "12px 25px")
            .set("border-radius", "12px")
            .set("font-weight", "bold");

        Div roomBox = new Div(roomHeading, roomBadge);
        roomBox.getStyle()
            .set("text-align", "center")
            .set("background", "white")
            .set("padding", "20px")
            .set("border-radius", "16px")
            .set("box-shadow", "0 4px 15px rgba(0,0,0,0.05)")
            .set("width", "100%")
            .set("max-width", "500px")
            .set("margin", "0 auto 20px auto");

        // Automatic mode
        Paragraph automaticMode =
                new Paragraph("AUTOMATIC COOLING MODE");

        automaticMode.getStyle()
            .set("font-weight", "bold")
            .set("color", "#5b21b6")
            .set("font-size", "14px");

        Paragraph threshold =
                new Paragraph("Fan activation threshold: 30 °C");

        threshold.getStyle()
            .set("color", "#6b7280")
            .set("font-size", "13px");

        Div modeBox = new Div(automaticMode, threshold);
        modeBox.getStyle()
            .set("text-align", "center")
            .set("background", "#ede9fe")
            .set("padding", "18px")
            .set("border-radius", "14px")
            .set("margin", "0 auto 20px auto")
            .set("width", "100%")
            .set("max-width", "500px");

        // Update information
        lastUpdate.getStyle()
            .set("color", "#6b7280")
            .set("font-size", "12px")
            .set("text-align", "center");

        Paragraph footer =
                new Paragraph("POWERED BY ESP32 • DHT11 • JAVA");

        footer.getStyle()
            .set("color", "#8b5cf6")
            .set("font-size", "11px")
            .set("font-weight", "bold")
            .set("letter-spacing", "1px")
            .set("text-align", "center")
            .set("margin-top", "20px");

        add(
            header,
            connectionBox,
            heading,
            cards,
            roomBox,
            modeBox,
            lastUpdate,
            footer
        );

        setAlignItems(Alignment.CENTER);

        UI ui = UI.getCurrent();

        if (ui != null) {
            ui.setPollInterval(1000);
            ui.addPollListener(event -> updateDashboard());
        }
    }

    private Div createCard(
            String heading,
            H1 value,
            String symbol,
            String color) {

        H2 cardHeading = new H2(symbol + "  " + heading);

        cardHeading.getStyle()
            .set("font-size", "15px")
            .set("color", "#6b7280");

        value.getStyle()
            .set("font-size", "30px")
            .set("color", color)
            .set("margin", "20px 0 5px 0");

        Div card = new Div(cardHeading, value);

        card.getStyle()
            .set("background", "white")
            .set("border-radius", "18px")
            .set("padding", "22px")
            .set("min-height", "125px")
            .set("box-shadow", "0 5px 20px rgba(91,33,182,0.08)")
            .set("text-align", "center")
            .set("box-sizing", "border-box");

        return card;
    }

    private void updateDashboard() {

        if (SensorData.connected) {

            temperatureValue.setText(
                String.format("%.1f °C", SensorData.temperature)
            );

            humidityValue.setText(
                String.format("%.1f %%", SensorData.humidity)
            );

            fanValue.setText(SensorData.fanStatus);

            connectionBadge.setText("● ESP32 CONNECTED");

            connectionBadge.getStyle()
                .set("background", "#dcfce7")
                .set("color", "#15803d");

            lastUpdate.setText("Live sensor data received from COM3");

            if (SensorData.temperature >= 30) {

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

        } else {

            connectionBadge.setText("● ESP32 DISCONNECTED");

            connectionBadge.getStyle()
                .set("background", "#fee2e2")
                .set("color", "#b91c1c");

            lastUpdate.setText("Waiting for ESP32 connection...");
        }
    }
}
