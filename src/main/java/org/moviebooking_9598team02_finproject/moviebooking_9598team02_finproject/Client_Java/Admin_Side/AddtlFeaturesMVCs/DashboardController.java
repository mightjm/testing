package org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.Client_Java.Admin_Side.AddtlFeaturesMVCs;

import javafx.scene.control.Alert;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.AuthenticationException;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Movie;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Genre;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.Client_Java.Admin_Side.AdminParentModel;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardController {

    private final DashboardModel dashboardModel;
    private final DashboardView view;
    private final int currentAdminId;

    private Movie[] cachedAllMovies = new Movie[0];
    private Genre[] cachedGenres = new Genre[0];

    public DashboardController(int adminId, DashboardModel dashboardModel, DashboardView view, AdminDashboardNavManager navManager) {
        this.currentAdminId = adminId;
        this.dashboardModel = dashboardModel;
        this.view = view;
    }

    public void initializeDashboard() {
        loadGenres();
        loadTotalRevenue();
        loadAllMovieData(null);
        loadTopMovies();
        setupEventHandlers();
    }

    private void setupEventHandlers() {
        view.setGenreComboBoxAction(() -> handleGenreFilterChange());
        view.setDateRangeAction(() -> handleDateRangeChange());

        view.setAllMoviesSelectionListener(() -> handleMovieListings("All"));
        view.setNowShowingSelectionListener(() -> handleMovieListings("Now"));
        view.setUpcomingSelectionListener(() -> handleMovieListings("Upcoming"));
        view.setDoneSelectionListener(() -> handleMovieListings("Done"));
    }

    private void loadTotalRevenue() {
        try {
            double totalRevenue = dashboardModel.getMovieRevenue(currentAdminId, 0);
            view.updateSystemTotalRevenue(totalRevenue);
        } catch (AuthenticationException e) {
            System.err.println("Authentication failed for total revenue: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error loading total revenue: " + e.getMessage());
        }
    }

    private void loadGenres() {
        try {
            cachedGenres = AdminParentModel.adminServices.getAllGenres(currentAdminId);
            List<String> genreNames = Arrays.stream(cachedGenres)
                    .map(g -> g.genreName)
                    .collect(Collectors.toList());
            genreNames.add(0, "All Genres");

            view.setGenreComboBoxOptions(genreNames);
        } catch (AuthenticationException e) {
            System.err.println("Authentication failed to load genres: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error loading genres: " + e.getMessage());
        }
    }

    private void loadTopMovies() {
        try {
            Movie[] topMovies = dashboardModel.getPopularMovies(currentAdminId, 3);
            view.setTopMoviesTableData(Arrays.asList(topMovies));
        } catch (AuthenticationException e) {
            System.err.println("Authentication failed to load top movies: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error loading top movies: " + e.getMessage());
        }
    }

    private void loadAllMovieData(String genreName) {
        try {
            // Get all movies
            if (cachedAllMovies.length == 0) {
                cachedAllMovies = AdminParentModel.adminServices.getAllMovies(currentAdminId);
            }

            List<Movie> moviesToFilter = Arrays.asList(cachedAllMovies);

            // Filter by genre if selected
            if (genreName != null && !genreName.isEmpty() && !"All Genres".equals(genreName)) {
                int genreId = Arrays.stream(cachedGenres)
                        .filter(g -> g.genreName.equals(genreName))
                        .map(g -> g.genreId)
                        .findFirst()
                        .orElse(0);

                if (genreId > 0) {
                    try {
                        moviesToFilter = Arrays.asList(dashboardModel.getMoviesByGenre(currentAdminId, genreId));
                    } catch (Exception e) {
                        System.err.println("Error filtering by genre: " + e.getMessage());
                    }
                }
            }

            filterAndDisplayMovies(moviesToFilter);

        } catch (AuthenticationException e) {
            System.err.println("Authentication failed for movie data: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error loading movie data: " + e.getMessage());
        }
    }

    private void handleGenreFilterChange() {
        String selectedGenre = view.getSelectedGenre();
        // Reload all movies when genre changes
        cachedAllMovies = new Movie[0];
        loadAllMovieData(selectedGenre);
    }

    private void filterAndDisplayMovies(List<Movie> moviesToFilter) {
        // For now, show all movies in all tabs
        // TODO: Implement proper status categorization based on schedule dates
        List<Movie> allMoviesFiltered = new java.util.ArrayList<>(moviesToFilter);
        List<Movie> nowShowing = new java.util.ArrayList<>(moviesToFilter);
        List<Movie> upcoming = new java.util.ArrayList<>(moviesToFilter);
        List<Movie> done = new java.util.ArrayList<>(moviesToFilter);

        // Update all table views
        view.setAllMoviesTableData(allMoviesFiltered);
        view.setNowShowingTableData(nowShowing);
        view.setUpcomingTableData(upcoming);
        view.setDoneTableData(done);
    }

    private void handleMovieListings(String category) {
        Movie selectedMovie = null;
        switch (category) {
            case "All":
                selectedMovie = view.allMoviesTableView.getSelectionModel().getSelectedItem();
                break;
            case "Now":
                selectedMovie = view.nowShowingTableView.getSelectionModel().getSelectedItem();
                break;
            case "Upcoming":
                selectedMovie = view.upcomingTableView.getSelectionModel().getSelectedItem();
                break;
            case "Done":
                selectedMovie = view.doneTableView.getSelectionModel().getSelectedItem();
                break;
        }

        if (selectedMovie != null) {
            handleMovieSelect(selectedMovie);
        }
    }

    private void handleMovieSelect(Movie movie) {
        try {
            // Load analytics for the selected movie
            double revenue = dashboardModel.getMovieRevenue(currentAdminId, movie.movieId);

            // For occupancy, we'll use schedule ID 0 as a placeholder or calculate differently
            // You may need to modify this based on your actual implementation
            double avgOccupancy = 0.0;
            try {
                // This is a placeholder - you'll need to implement proper schedule lookup
                avgOccupancy = dashboardModel.getScheduleOccupancy(currentAdminId, 1);
            } catch (Exception e) {
                System.err.println("Could not get occupancy: " + e.getMessage());
            }

            view.updateMovieAnalytics(movie.movieTitle, revenue, avgOccupancy);

        } catch (Exception e) {
            System.err.println("Error loading movie analytics: " + e.getMessage());
            view.updateMovieAnalytics(movie.movieTitle, 0.0, 0.0);
        }
    }

    private void handleDateRangeChange() {
        if (view.getStartDate() == null || view.getEndDate() == null) {
            return;
        }

        try {
            String startDate = view.getStartDate().toString();
            String endDate = view.getEndDate().toString();

            String salesReport = dashboardModel.generateSalesReport(currentAdminId, startDate, endDate);

            // For now, set placeholder values
            // TODO: Parse the sales report string to extract actual values
            view.updateDetailedSalesReport(0, 0);

            System.out.println("Sales Report Generated: " + salesReport);

        } catch (Exception e) {
            System.err.println("Error loading sales report: " + e.getMessage());

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Report Generation Failed");
            alert.setContentText("Could not generate the sales report. Check dates and server connection.");
            alert.showAndWait();
        }
    }
}