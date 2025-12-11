package org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.Client_Java.Admin_Side.AddtlFeaturesMVCs;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.CORBA_IDLs.MovieBookingCommon.Admin;
import org.moviebooking_9598team02_finproject.moviebooking_9598team02_finproject.Client_Java.Admin_Side.MovieMVCs.MovieModel;
import java.io.IOException;

public class AdminDashboardNavManager {
    private final int currentAdminId;
    private Pane dashboardPane;

    private DashboardController dashboardController;
    private DashboardModel dashboardModel;
    private DashboardView dashboardView;
    private MovieModel movieModel;

    public AdminDashboardNavManager(Admin admin) {
        this.currentAdminId = admin.adminId;
    }

    private void initializeDashboardView() throws IOException {
        // Initialize models
        dashboardModel = new DashboardModel(currentAdminId);
        movieModel = new MovieModel(currentAdminId);

        // Load FXML
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/moviebooking_9598team02_finproject/moviebooking_9598team02_finproject/AdminDashboard.fxml")
        );
        dashboardPane = loader.load();
        dashboardView = loader.getController();

        // Initialize controller with both models
        dashboardController = new DashboardController(
                currentAdminId,
                dashboardModel,
                movieModel,
                dashboardView,
                this
        );

        // Initialize the dashboard
        dashboardController.initializeDashboard();
    }

    public Pane getDashboardView() {
        if (dashboardPane == null) {
            try {
                initializeDashboardView();
            } catch (IOException e) {
                e.printStackTrace();
                dashboardPane = new Pane(new Label("Error loading Dashboard View: " + e.getMessage()));
            }
        }
        return dashboardPane;
    }
}