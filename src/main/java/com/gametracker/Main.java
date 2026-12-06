package com.gametracker;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Locale;
import java.util.function.Function;

public class Main extends Application {
    private final Database database = new Database();
    private final ObservableList<Game> games = FXCollections.observableArrayList();
    private final FilteredList<Game> filteredGames = new FilteredList<>(games);
    private final TableView<Game> table = new TableView<>();

    private final TextField titleField = new TextField();
    private final ComboBox<String> platformField = new ComboBox<>();
    private final ComboBox<String> statusField = new ComboBox<>();
    private final TextField ratingField = new TextField();
    private final TextField hoursField = new TextField("0");
    private final TextArea notesField = new TextArea();

    private final TextField searchField = new TextField();
    private final ComboBox<String> platformFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final Label statistics = new Label();
    private final Label resultCount = new Label();
    private final Button updateButton = new Button("Update Game");
    private final Button deleteButton = new Button("Delete Game");

    private static final String[] PLATFORMS = {
            "PC", "PlayStation 5", "PlayStation 4", "Xbox Series X/S",
            "Xbox One", "Nintendo Switch", "Nintendo Switch 2", "Mobile", "Other"
    };
    private static final String[] STATUSES = {"Not Started", "Completed", "Dropped"};

    @Override
    public void start(Stage stage) {
        try {
            database.initialize();
        } catch (SQLException e) {
            showError("Cannot open database: " + e.getMessage());
            return;
        }

        Label heading = new Label("Gaming Backlog & Game Tracker");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        statistics.setWrapText(true);
        statistics.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        configureTable();
        HBox filters = createFilters();
        GridPane form = createForm();

        Button addButton = new Button("Add Game");
        Button clearButton = new Button("Clear Form");
        addButton.setOnAction(e -> saveGame(false));
        updateButton.setOnAction(e -> saveGame(true));
        deleteButton.setOnAction(e -> deleteSelectedGame());
        clearButton.setOnAction(e -> clearForm());
        updateButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, clearButton);

        VBox root = new VBox(12, heading, statistics, filters, table, resultCount,
                new Separator(), new Label("Game Details"), form, buttons);
        root.setPadding(new Insets(18));
        VBox.setVgrow(table, Priority.ALWAYS);
        stage.setTitle("Gaming Backlog & Game Tracker");
        stage.setScene(new Scene(root, 980, 720));
        stage.setMinWidth(780);
        stage.setMinHeight(650);
        reloadGames();
        stage.show();
    }

    private void configureTable() {
        addColumn("Title", Game::getTitle, 220);
        addColumn("Platform", Game::getPlatform, 150);
        addColumn("Status", Game::getStatus, 130);
        TableColumn<Game, Double> ratingColumn = addColumn("Rating", Game::getRating, 80);
        ratingColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : value == null ? "Unrated" : value.toString());
            }
        });
        addColumn("Hours Played", Game::getHoursPlayed, 110);
        addColumn("Notes", Game::getNotes, 180);
        table.setPlaceholder(new Label("No games to display."));
        // SortedList keeps sorting working even when filters are active.
        SortedList<Game> sortedGames = new SortedList<>(filteredGames);
        sortedGames.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedGames);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldGame, newGame) -> {
            if (newGame != null) {
                fillForm(newGame);
            }
        });
        resultCount.textProperty().bind(javafx.beans.binding.Bindings.size(filteredGames).asString("Showing %d game(s)"));
    }

    private <T> TableColumn<Game, T> addColumn(String name, Function<Game, T> getter, double width) {
        TableColumn<Game, T> column = new TableColumn<>(name);
        column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(getter.apply(data.getValue())));
        column.setPrefWidth(width);
        table.getColumns().add(column);
        return column;
    }

    private HBox createFilters() {
        searchField.setPromptText("Search by game title...");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        platformFilter.getItems().add("All Platforms");
        platformFilter.getItems().addAll(PLATFORMS);
        platformFilter.setValue("All Platforms");
        statusFilter.getItems().add("All Statuses");
        statusFilter.getItems().addAll(STATUSES);
        statusFilter.setValue("All Statuses");
        searchField.textProperty().addListener((obs, old, value) -> applyFilters());
        platformFilter.valueProperty().addListener((obs, old, value) -> applyFilters());
        statusFilter.valueProperty().addListener((obs, old, value) -> applyFilters());
        Button reset = new Button("Reset Filters");
        reset.setOnAction(e -> {
            searchField.clear();
            platformFilter.setValue("All Platforms");
            statusFilter.setValue("All Statuses");
        });
        return new HBox(10, searchField, platformFilter, statusFilter, reset);
    }

    private GridPane createForm() {
        platformField.getItems().addAll(PLATFORMS);
        platformField.setPromptText("Select platform");
        statusField.getItems().addAll(STATUSES);
        statusField.setValue("Not Started");
        ratingField.setPromptText("Optional: 0 to 10");
        notesField.setPromptText("Personal notes (optional)");
        notesField.setPrefRowCount(2);
        notesField.setWrapText(true);
        titleField.setPromptText("Game title");
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Title:"), titleField, new Label("Platform:"), platformField);
        form.addRow(1, new Label("Status:"), statusField, new Label("Rating:"), ratingField);
        form.addRow(2, new Label("Hours played:"), hoursField);
        form.add(new Label("Notes:"), 0, 3);
        form.add(notesField, 1, 3, 3, 1);
        GridPane.setHgrow(titleField, Priority.ALWAYS);
        GridPane.setHgrow(ratingField, Priority.ALWAYS);
        platformField.setMaxWidth(Double.MAX_VALUE);
        statusField.setMaxWidth(Double.MAX_VALUE);
        return form;
    }

    private void applyFilters() {
        String search = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String platform = platformFilter.getValue();
        String status = statusFilter.getValue();
        filteredGames.setPredicate(game ->
                game.getTitle().toLowerCase(Locale.ROOT).contains(search)
                && ("All Platforms".equals(platform) || game.getPlatform().equals(platform))
                && ("All Statuses".equals(status) || game.getStatus().equals(status)));
    }

    private Game readForm(int id) {
        String title = titleField.getText().trim();
        String platform = platformField.getValue();
        String status = statusField.getValue();
        if (title.isEmpty()) throw new IllegalArgumentException("Enter a game title.");
        if (platform == null) throw new IllegalArgumentException("Select a platform.");
        if (status == null) throw new IllegalArgumentException("Select a status.");
        String ratingText = ratingField.getText().trim();
        Double rating = ratingText.isEmpty() ? null : parseNumber(ratingText, "Rating");
        if (rating != null && (rating < 0 || rating > 10)) {
            throw new IllegalArgumentException("Rating must be between 0 and 10.");
        }
        double hours = parseNumber(hoursField.getText().trim(), "Hours played");
        if (hours < 0) throw new IllegalArgumentException("Hours played cannot be negative.");
        return new Game(id, title, platform, status, rating, hours, notesField.getText().trim());
    }

    private double parseNumber(String text, String label) {
        try {
            double number = Double.parseDouble(text);
            if (!Double.isFinite(number)) throw new NumberFormatException();
            return number;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private void saveGame(boolean updating) {
        Game selected = table.getSelectionModel().getSelectedItem();
        if (updating && selected == null) return;
        try {
            Game game = readForm(updating ? selected.getId() : 0);
            if (updating) database.updateGame(game);
            else database.addGame(game);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        } catch (SQLException e) {
            showError("Could not save game: " + e.getMessage());
            return;
        }
        clearForm();
        reloadGames();
    }

    private void deleteSelectedGame() {
        Game selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + selected.getTitle() + "?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try {
            database.deleteGame(selected.getId());
        } catch (SQLException e) {
            showError("Could not delete game: " + e.getMessage());
            return;
        }
        clearForm();
        reloadGames();
    }

    private void fillForm(Game game) {
        titleField.setText(game.getTitle());
        platformField.setValue(game.getPlatform());
        statusField.setValue(game.getStatus());
        ratingField.setText(game.getRating() == null ? "" : game.getRating().toString());
        hoursField.setText(Double.toString(game.getHoursPlayed()));
        notesField.setText(game.getNotes());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        titleField.clear();
        platformField.setValue(null);
        statusField.setValue("Not Started");
        ratingField.clear();
        hoursField.setText("0");
        notesField.clear();
    }

    private void reloadGames() {
        try {
            games.setAll(database.getAllGames());
            updateStatistics();
        } catch (SQLException e) {
            showError("Could not load games: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        int notStarted = 0, completed = 0, dropped = 0;
        double totalHours = 0;
        for (Game game : games) {
            switch (game.getStatus()) {
                case "Not Started" -> notStarted++;
                case "Completed" -> completed++;
                case "Dropped" -> dropped++;
            }
            totalHours += game.getHoursPlayed();
        }
        double completionRate = games.isEmpty() ? 0 : 100.0 * completed / games.size();
        statistics.setText(String.format(Locale.US,
                "Total: %d  |  Not Started: %d  |  Completed: %d  |  Dropped: %d\nTotal hours: %.1f  |  Completion rate: %.1f%%",
                games.size(), notStarted, completed, dropped, totalHours, completionRate));
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Game Tracker");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
