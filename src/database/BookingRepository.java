package database;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BookingRepository {

    public Set<Integer> getBookedSeats(int tripId) {
        Set<Integer> booked = new HashSet<>();
        String sql = "SELECT seat_number FROM bookings WHERE trip_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, tripId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                booked.add(rs.getInt("seat_number"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return booked;
    }

    public String createBooking(int tripId, int seatNumber, String firstName, String lastName, String phone) {
        String pnr = "PNR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        String insertUserSql = "INSERT INTO users (first_name, last_name, phone) VALUES (?, ?, ?)";
        String insertBookingSql = "INSERT INTO bookings (trip_id, user_id, seat_number, pnr_code) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int userId = -1;
            try (PreparedStatement userStmt = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                userStmt.setString(1, firstName);
                userStmt.setString(2, lastName);
                userStmt.setString(3, phone);
                userStmt.executeUpdate();

                ResultSet keys = userStmt.getGeneratedKeys();
                if (keys.next()) {
                    userId = keys.getInt(1);
                }
            }

            try (PreparedStatement bookStmt = conn.prepareStatement(insertBookingSql)) {
                bookStmt.setInt(1, tripId);
                bookStmt.setInt(2, userId);
                bookStmt.setInt(3, seatNumber);
                bookStmt.setString(4, pnr);
                bookStmt.executeUpdate();
            }

            conn.commit();
            return pnr;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // جلب تفاصيل الحجز بواسطة كود PNR لعرضها قبل الإلغاء
    public String getBookingDetailsByPnr(String pnrCode) {
        String sql = """
            SELECT b.pnr_code, b.seat_number,
                   u.first_name, u.last_name, u.phone,
                   t.origin_port, t.destination_port, t.departure_date, t.departure_time,
                   t.company_name, t.vessel_name, t.ticket_price
            FROM bookings b
            JOIN users u ON b.user_id = u.user_id
            JOIN sea_trips t ON b.trip_id = t.trip_id
            WHERE b.pnr_code = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pnrCode.trim().toUpperCase());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return "PNR Kodu: " + rs.getString("pnr_code") + "\n" +
                       "Yolcu: " + rs.getString("first_name") + " " + rs.getString("last_name") + "\n" +
                       "Telefon: " + rs.getString("phone") + "\n" +
                       "Guzergah: " + rs.getString("origin_port") + " -> " + rs.getString("destination_port") + "\n" +
                       "Firma / Gemi: " + rs.getString("company_name") + " / " + rs.getString("vessel_name") + "\n" +
                       "Tarih / Saat: " + rs.getDate("departure_date") + "  " + rs.getString("departure_time") + "\n" +
                       "Koltuk No: " + rs.getInt("seat_number") + "\n" +
                       "Ucret: " + rs.getDouble("ticket_price") + " TL";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // حذف الحجز من قاعدة البيانات (وحذف المستخدم إذا لم يعد لديه حجوزات أخرى)
    public boolean cancelBookingByPnr(String pnrCode) {
        String findUserSql = "SELECT user_id FROM bookings WHERE pnr_code = ?";
        String deleteBookingSql = "DELETE FROM bookings WHERE pnr_code = ?";
        String countUserBookingsSql = "SELECT COUNT(*) FROM bookings WHERE user_id = ?";
        String deleteUserSql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            int userId = -1;
            try (PreparedStatement findStmt = conn.prepareStatement(findUserSql)) {
                findStmt.setString(1, pnrCode.trim().toUpperCase());
                ResultSet rs = findStmt.executeQuery();
                if (rs.next()) {
                    userId = rs.getInt("user_id");
                } else {
                    return false;
                }
            }

            try (PreparedStatement delBookStmt = conn.prepareStatement(deleteBookingSql)) {
                delBookStmt.setString(1, pnrCode.trim().toUpperCase());
                int affected = delBookStmt.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // تنظيف جدول users إذا لم يبقَ للمستخدم أي حجز آخر
            try (PreparedStatement countStmt = conn.prepareStatement(countUserBookingsSql)) {
                countStmt.setInt(1, userId);
                ResultSet rs = countStmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement delUserStmt = conn.prepareStatement(deleteUserSql)) {
                        delUserStmt.setInt(1, userId);
                        delUserStmt.executeUpdate();
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}