package org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.Client_Java.Admin_Side.AddtlFeaturesMVCs;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Movie;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Schedule;

import java.time.LocalDate;
import java.util.List;

public class DashboardView {
    @FXML private ComboBox<String> genreComboBox;
    @FXML private Label systemTotalRevenueResult;
    @FXML private Label selectedMovieTitleLabel;
    @FXML private Label selectedMovieRevenueResult;
    @FXML private Label selectedMovieOccupancyResult;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label detailedReportStandardSalesResult;
    @FXML private Label detailedReportVipSalesResult;

    // Table Views
    @FXML public TableView<Movie> nowShowingTableView;
    @FXML public TableView<Movie> upcomingTableView;
    @FXML public TableView<Movie> doneTableView;
    @FXML private TableView<Movie> topMoviesTableView;
    @FXML public TableView<Movie> allMoviesTableView;

    // All Movies Table Columns
    @FXML private TableColumn<Movie, Integer> allColId;
    @FXML private TableColumn<Movie, String> allColTitle;
    @FXML private TableColumn<Movie, String> allColGenre;
    @FXML private TableColumn<Movie, String> allColStatus;

    // Now Showing Table Columns
    @FXML private TableColumn<Movie, Integer> nsColId;
    @FXML private TableColumn<Movie, String> nsColTitle;
    @FXML private TableColumn<Movie, String> nsColGenre;
    @FXML private TableColumn<Movie, Integer> nsColBookings;

    // Upcoming Table Columns
    @FXML private TableColumn<Movie, Integer> upColId;
    @FXML private TableColumn<Movie, String> upColTitle;
    @FXML private TableColumn<Movie, String> upColGenre;
    @FXML private TableColumn<Movie, String> upColRelease;

    // Done Table Columns
    @FXML private TableColumn<Movie, Integer> doneColId;
    @FXML private TableColumn<Movie, String> doneColTitle;
    @FXML private TableColumn<Movie, String> doneColGenre;
    @FXML private TableColumn<Movie, String> doneColRevenue;

    // Top Movies Table Columns
    @FXML private TableColumn<Movie, Integer> topColId;
    @FXML private TableColumn<Movie, String> topColTitle;
    @FXML private TableColumn<Movie, String> topColGenre;
    @FXML private TableColumn<Movie, Integer> topColBookings;

    @FXML
    public void initialize() {
        setupTableColumns();
    }

    private void setupTableColumns() {
        // Configure All Movies Table
        allColId.setCellValueFactory(new PropertyValueFactory<>("movieId"));
        allColTitle.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        allColGenre.setCellValueFactory(cellData -> new SimpleStringProperty("N/A")); // Genre needs separate lookup
        allColStatus.setCellValueFactory(cellData -> new SimpleStringProperty("Active")); // Status placeholder

        // Configure Now Showing Table
        nsColId.setCellValueFactory(new PropertyValueFactory<>("movieId"));
        nsColTitle.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        nsColGenre.setCellValueFactory(cellData -> new SimpleStringProperty("N/A"));
        nsColBookings.setCellValueFactory(cellData -> new SimpleStringProperty("N/A")); // Bookings need calculation

        // Configure Upcoming Table
        upColId.setCellValueFactory(new PropertyValueFactory<>("movieId"));
        upColTitle.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        upColGenre.setCellValueFactory(cellData -> new SimpleStringProperty("N/A"));
        upColRelease.setCellValueFactory(cellData -> new SimpleStringProperty("TBA"));

        // Configure Done Table
        doneColId.setCellValueFactory(new PropertyValueFactory<>("movieId"));
        doneColTitle.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        doneColGenre.setCellValueFactory(cellData -> new SimpleStringProperty("N/A"));
        doneColRevenue.setCellValueFactory(cellData -> new SimpleStringProperty("₱0.00"));

        // Configure Top Movies Table
        topColId.setCellValueFactory(new PropertyValueFactory<>("movieId"));
        topColTitle.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        topColGenre.setCellValueFactory(cellData -> new SimpleStringProperty("N/A"));
        topColBookings.setCellValueFactory(cellData -> new SimpleStringProperty("N/A"));
    }

    // Getters
    public String getSelectedGenre() {
        return genreComboBox.getValue();
    }

    public LocalDate getStartDate() {
        return startDatePicker.getValue();
    }

    public LocalDate getEndDate() {
        return endDatePicker.getValue();
    }

    // Event Handlers
    public void setGenreComboBoxAction(Runnable action) {
        if (genreComboBox != null) {
            genreComboBox.setOnAction(event -> action.run());
        }
    }

    public void setDateRangeAction(Runnable action) {
        if (startDatePicker != null) {
            startDatePicker.setOnAction(event -> action.run());
        }
        if (endDatePicker != null) {
            endDatePicker.setOnAction(event -> action.run());
        }
    }

    public void setAllMoviesSelectionListener(Runnable action) {
        if (allMoviesTableView != null) {
            allMoviesTableView.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) action.run();
                    }
            );
        }
    }

    public void setNowShowingSelectionListener(Runnable action) {
        if (nowShowingTableView != null) {
            nowShowingTableView.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) action.run();
                    }
            );
        }
    }

    public void setUpcomingSelectionListener(Runnable action) {
        if (upcomingTableView != null) {
            upcomingTableView.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) action.run();
                    }
            );
        }
    }

    public void setDoneSelectionListener(Runnable action) {
        if (doneTableView != null) {
            doneTableView.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) action.run();
                    }
            );
        }
    }

    // Data setters
    public void setGenreComboBoxOptions(List<String> genreNames) {
        if (genreComboBox != null) {
            genreComboBox.setItems(FXCollections.observableArrayList(genreNames));
            if (!genreNames.isEmpty()) {
                genreComboBox.getSelectionModel().selectFirst();
            }
        }
    }

    public void updateSystemTotalRevenue(double revenue) {
        systemTotalRevenueResult.setText(String.format("₱ %,.2f", revenue));
    }

    public void updateMovieAnalytics(String title, double revenue, double occupancyPercentage) {
        selectedMovieTitleLabel.setText(title);
        selectedMovieRevenueResult.setText(String.format("₱ %,.2f", revenue));
        selectedMovieOccupancyResult.setText(String.format("%.1f%%", occupancyPercentage));
    }

    public void updateDetailedSalesReport(int standardTickets, int vipTickets) {
        detailedReportStandardSalesResult.setText(String.format("%,d", standardTickets));
        detailedReportVipSalesResult.setText(String.format("%,d", vipTickets));
    }

    // Table data setters
    public void setAllMoviesTableData(List<Movie> data) {
        if (allMoviesTableView != null) {
            allMoviesTableView.setItems(FXCollections.observableArrayList(data));
        }
    }

    public void setNowShowingTableData(List<Movie> data) {
        if (nowShowingTableView != null) {
            nowShowingTableView.setItems(FXCollections.observableArrayList(data));
        }
    }

    public void setUpcomingTableData(List<Movie> data) {
        if (upcomingTableView != null) {
            upcomingTableView.setItems(FXCollections.observableArrayList(data));
        }
    }

    public void setDoneTableData(List<Movie> data) {
        if (doneTableView != null) {
            doneTableView.setItems(FXCollections.observableArrayList(data));
        }
    }

    public void setTopMoviesTableData(List<Movie> data) {
        if (topMoviesTableView != null) {
            topMoviesTableView.setItems(FXCollections.observableArrayList(data));
        }
    }
}