package database;

import model.SeaTrip;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TripRepository {

    public List<SeaTrip> searchTrips(String origin, String destination, String date) {
        List<SeaTrip> trips = new ArrayList<>();
        String sql = "SELECT * FROM sea_trips WHERE origin_port = ? AND destination_port = ? AND departure_date = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, origin);
            stmt.setString(2, destination);
            stmt.setString(3, date);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                SeaTrip trip = new SeaTrip();
                trip.setTripId(rs.getInt("trip_id"));
                trip.setCompanyName(rs.getString("company_name"));
                trip.setVesselName(rs.getString("vessel_name"));
                trip.setOriginPort(rs.getString("origin_port"));
                trip.setDestinationPort(rs.getString("destination_port"));
                trip.setDepartureDate(rs.getString("departure_date"));
                trip.setDepartureTime(rs.getString("departure_time"));
                trip.setTicketPrice(rs.getDouble("ticket_price"));
                trip.setTotalSeats(rs.getInt("total_seats"));
                trips.add(trip);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return trips;
    }
}