package service;

import database.BookingRepository;
import database.TripRepository;
import model.SeaTrip;
import java.util.List;
import java.util.Set;

public class BookingService {
    private final TripRepository tripRepository = new TripRepository();
    private final BookingRepository bookingRepository = new BookingRepository();

    public List<SeaTrip> findTrips(String origin, String destination, String date) {
        return tripRepository.searchTrips(origin, destination, date);
    }

    public Set<Integer> getBookedSeats(int tripId) {
        return bookingRepository.getBookedSeats(tripId);
    }

    public String bookSeat(int tripId, int seatNumber, String firstName, String lastName, String phone) {
        return bookingRepository.createBooking(tripId, seatNumber, firstName, lastName, phone);
    }

    public String getBookingDetails(String pnrCode) {
        return bookingRepository.getBookingDetailsByPnr(pnrCode);
    }

    public boolean cancelBooking(String pnrCode) {
        return bookingRepository.cancelBookingByPnr(pnrCode);
    }
}