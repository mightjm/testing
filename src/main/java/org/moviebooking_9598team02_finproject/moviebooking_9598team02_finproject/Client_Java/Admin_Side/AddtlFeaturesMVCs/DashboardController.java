package org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.Client_Java.Admin_Side.AddtlFeaturesMVCs;

import javafx.scene.control.Alert;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.AuthenticationException;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Movie;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Genre;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Schedule;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.Client_Java.Admin_Side.MovieMVCs.MovieModel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardController {

    private final DashboardModel dashboardModel;
    private final MovieModel movieModel;
    private final DashboardView view;
    private final int currentAdminId;

    private Movie[] cachedAllMovies = new Movie[0];
    private Genre[] cachedGenres = new Genre[0];

    public DashboardController(int adminId, DashboardModel dashboardModel, MovieModel movieModel,
                               DashboardView view, AdminDashboardNavManager navManager) {
        this.currentAdminId = adminId;
        this.dashboardModel = dashboardModel;
        this.movieModel = movieModel;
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
            cachedGenres = movieModel.getAllGenres();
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
            if (cachedAllMovies.length == 0) {
                cachedAllMovies = movieModel.getAllMovies();
            }

            List<Movie> moviesToFilter = Arrays.asList(cachedAllMovies);

            // Filter by genre if selected (note: getMoviesByGenre is not implemented in servant)
            if (genreName != null && !genreName.isEmpty() && !"All Genres".equals(genreName)) {
                int genreId = Arrays.stream(cachedGenres)
                        .filter(g -> g.genreName.equals(genreName))
                        .map(g -> g.genreId)
                        .findFirst()
                        .orElse(0);

                if (genreId > 0) {
                    // Since getMoviesByGenre is not implemented, filter manually
                    // This would require getting genre info for each movie from movie_genres table
                    // For now, we'll show all movies
                    System.out.println("Genre filtering not fully implemented yet");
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
        loadAllMovieData(selectedGenre);
    }

    private void filterAndDisplayMovies(List<Movie> moviesToFilter) {
        LocalDate today = LocalDate.now();
        List<Movie> nowShowing = new java.util.ArrayList<>();
        List<Movie> upcoming = new java.util.ArrayList<>();
        List<Movie> done = new java.util.ArrayList<>();
        List<Movie> allMoviesFiltered = new java.util.ArrayList<>();

        for (Movie movie : moviesToFilter) {
            allMoviesFiltered.add(movie);

            try {
                // Get schedules for this movie to determine its status
                Schedule[] schedules = movieModel.getSchedulesByMovie(currentAdminId, movie.movieId);

                if (schedules == null || schedules.length == 0) {
                    // No schedules - consider as upcoming or unknown
                    upcoming.add(movie);
                    continue;
                }

                // Parse schedule dates to determine movie status
                LocalDate earliestDate = null;
                LocalDate latestDate = null;

                for (Schedule schedule : schedules) {
                    try {
                        // Parse the schedule date (format: YYYY-MM-DD)
                        LocalDate scheduleDate = LocalDate.parse(schedule.screeningDate);

                        if (earliestDate == null || scheduleDate.isBefore(earliestDate)) {
                            earliestDate = scheduleDate;
                        }
                        if (latestDate == null || scheduleDate.isAfter(latestDate)) {
                            latestDate = scheduleDate;
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing date for schedule: " + schedule.scheduleId);
                    }
                }

                // Categorize based on dates
                if (earliestDate != null && latestDate != null) {
                    if (latestDate.isBefore(today)) {
                        // All schedules have passed
                        done.add(movie);
                    } else if (earliestDate.isAfter(today)) {
                        // All schedules are in the future
                        upcoming.add(movie);
                    } else {
                        // At least one schedule is today or ongoing
                        nowShowing.add(movie);
                    }
                } else {
                    // Could not determine - default to upcoming
                    upcoming.add(movie);
                }

            } catch (Exception e) {
                System.err.println("Error determining movie status for: " + movie.movieTitle);
                // Default to upcoming if error
                upcoming.add(movie);
            }
        }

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

            // Calculate average occupancy across all schedules for this movie
            Schedule[] schedules = movieModel.getSchedulesByMovie(currentAdminId, movie.movieId);
            double totalOccupancy = 0.0;
            int validSchedules = 0;

            if (schedules != null && schedules.length > 0) {
                for (Schedule schedule : schedules) {
                    try {
                        double occupancy = dashboardModel.getScheduleOccupancy(currentAdminId, schedule.scheduleId);
                        totalOccupancy += occupancy;
                        validSchedules++;
                    } catch (Exception e) {
                        System.err.println("Error getting occupancy for schedule " + schedule.scheduleId);
                    }
                }
            }

            double avgOccupancy = validSchedules > 0 ? totalOccupancy / validSchedules : 0.0;

            view.updateMovieAnalytics(movie.movieTitle, revenue, avgOccupancy);

        } catch (Exception e) {
            System.err.println("Error loading movie analytics: " + e.getMessage());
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

            // Parse the sales report to extract standard and VIP ticket counts
            // Format expected: "Standard: X, VIP: Y" or similar
            // This depends on how generateSalesReport is implemented
            // For now, we'll set dummy values - you'll need to parse the actual report
            view.updateDetailedSalesReport(0, 0);

            System.out.println("Sales Report: " + salesReport);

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