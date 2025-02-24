package controllers.eventManagement.user;

import entities.Evenement;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import service.EventService;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

public class Calendar {

    @FXML
    private GridPane calendarGrid;
    @FXML
    private Label lblCurrentMonth;
    @FXML
    private Button btnPrevMonth, btnNextMonth;
    @FXML
    private ListView<String> skillsListView;
    @FXML
    private Label labelType, labelDateDebut, labelNomEvent, labelDateFin, labelDescription;

    private YearMonth currentMonth;
    private final EventService eventService = new EventService(); // Initialize once

    public void initialize() {
        currentMonth = YearMonth.now();

        updateCalendar();

        btnPrevMonth.setOnAction(e -> changeMonth(-1));
        btnNextMonth.setOnAction(e -> changeMonth(1));
    }

    private void changeMonth(int shift) {
        currentMonth = currentMonth.plusMonths(shift);
        updateCalendar();
    }

    private void updateCalendar() {
        lblCurrentMonth.setText(currentMonth.getMonth() + " " + currentMonth.getYear());
        calendarGrid.getChildren().clear();
        calendarGrid.getColumnConstraints().clear();
        calendarGrid.getRowConstraints().clear();

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();

        // ✅ Ensure GridPane evenly distributes columns
        for (int i = 0; i < 7; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / 7); // Make each column take equal space
            calendarGrid.getColumnConstraints().add(col);
        }

        for (int i = 0; i < 6; i++) { // Max 6 rows
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / 6); // Ensure rows are evenly spaced
            calendarGrid.getRowConstraints().add(row);
        }

        int row = 0;
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate currentDate = currentMonth.atDay(day);
            StackPane dayPane = new StackPane();
            Text dayText = new Text(String.valueOf(day));

            // ✅ Bigger font to make it readable
            dayText.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

            // 🎨 Correct background color based on events
            boolean hasEvent = eventService.getAll().stream()
                    .anyMatch(e -> e.getDateDebut().toLocalDate().equals(currentDate));

            if (hasEvent) {
                dayPane.setStyle("-fx-background-color: #D6A2E8; -fx-border-color: gray; -fx-padding: 20px; -fx-border-radius: 10px;");
            } else {
                dayPane.setStyle("-fx-border-color: gray; -fx-padding: 20px; -fx-border-radius: 10px;");
            }

            dayPane.getChildren().add(dayText);
            dayPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); // ✅ Make the cell resize properly

            // 📌 Set Click Event
            dayPane.setOnMouseClicked(event -> handleDaySelection(currentDate));

            int columnIndex = (dayOfWeek + day - 1) % 7;
            calendarGrid.add(dayPane, columnIndex, row);

            if ((dayOfWeek + day) % 7 == 0) row++;
        }
    }




    /**
     * Handles clicking on a day to show event details
     */
    private void handleDaySelection(LocalDate selectedDate) {
        // 🔥 Get the logged-in user
        User currentUser = UserSession.getInstance().getUser();
        List<Evenement> events;

        if (currentUser.getRoles().contains(Role.ADMIN)) {
            events = eventService.getAll(); // ✅ Admin sees all events
        } else if (currentUser.getRoles().contains(Role.REPRESENTATIVE)) {
            events = eventService.getEventsCreatedByUser(currentUser.getId()); // ✅ Representative sees own events
        } else {
            events = eventService.getEventsForUser(currentUser.getId()); // ✅ Regular user sees joined events
        }

        // 🔍 Find event for selected date
        List<Evenement> selectedEvents = events.stream()
                .filter(e -> e.getDateDebut().toLocalDate().equals(selectedDate))
                .collect(Collectors.toList());

        if (selectedEvents.isEmpty()) {
            clearEventDetails();
            showAlert("Aucun événement pour cette date.");
        } else {
            displayEventDetails(selectedEvents.get(0)); // ✅ Show first event for now
        }
    }



    /**
     * Updates the right panel with event details
     */
    private void displayEventDetails(Evenement event) {
        labelNomEvent.setText(event.getNomEvent());
        labelType.setText(event.getType().toString());
        labelDescription.setText(event.getDescription());
        labelDateDebut.setText(event.getDateDebut().toLocalDate().toString());
        labelDateFin.setText(event.getDateFin().toLocalDate().toString());

        skillsListView.getItems().clear();
        event.getSkillsRequired().forEach(skill -> skillsListView.getItems().add(skill.getName()));
    }

    /**
     * Clears event details panel
     */
    private void clearEventDetails() {
        labelNomEvent.setText("-");
        labelType.setText("-");
        labelDescription.setText("-");
        labelDateDebut.setText("-");
        labelDateFin.setText("-");
        skillsListView.getItems().clear();
    }

    /**
     * Shows an alert
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Event Info");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



}
