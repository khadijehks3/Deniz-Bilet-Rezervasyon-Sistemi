package ui;

import model.SeaTrip;
import service.BookingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Set;

public class MainFrame extends JFrame {
    private final BookingService bookingService = new BookingService();
    private final JPanel tripsPanel = new JPanel();
    private final JComboBox<String> originBox;
    private final JComboBox<String> destBox;
    private final JTextField dateField;

    public MainFrame() {
        setTitle("Deniz Bilet Rezervasyon Sistemi");
        setSize(950, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- الشريط العلوي ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(18, 78, 120));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel titleLabel = new JLabel("Deniz Bilet Rezervasyon Sistemi");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // --- مربع البحث + زر الإلغاء ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        searchPanel.setBackground(new Color(240, 246, 252));
        searchPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        String[] cities = {"Istanbul", "Bursa", "Izmir", "Bodrum"};
        originBox = new JComboBox<>(cities);
        destBox = new JComboBox<>(cities);
        destBox.setSelectedItem("Bursa");
        dateField = new JTextField("2026-12-20", 10);

        JButton okBtn = new JButton("Seferleri Goster (OK)");
        okBtn.setBackground(new Color(24, 119, 175));
        okBtn.setForeground(Color.WHITE);
        okBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        okBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Rezervasyon Iptal (PNR)");
        cancelBtn.setBackground(new Color(200, 55, 55));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);

        searchPanel.add(new JLabel("Nereden:"));
        searchPanel.add(originBox);
        searchPanel.add(new JLabel("Nereye:"));
        searchPanel.add(destBox);
        searchPanel.add(new JLabel("Tarih (YYYY-MM-DD):"));
        searchPanel.add(dateField);
        searchPanel.add(okBtn);
        searchPanel.add(cancelBtn);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(headerPanel, BorderLayout.NORTH);
        topContainer.add(searchPanel, BorderLayout.SOUTH);

        // --- منطقة عرض الرحلات ---
        tripsPanel.setLayout(new BoxLayout(tripsPanel, BoxLayout.Y_AXIS));
        tripsPanel.setBackground(Color.WHITE);
        tripsPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel welcomeLabel = new JLabel("Sehirleri ve tarihi secip 'Seferleri Goster (OK)' butonuna basin.");
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        welcomeLabel.setForeground(Color.GRAY);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        tripsPanel.add(Box.createVerticalStrut(40));
        tripsPanel.add(welcomeLabel);

        JScrollPane scrollPane = new JScrollPane(tripsPanel);
        scrollPane.setBorder(null);

        okBtn.addActionListener(e -> loadTrips());
        cancelBtn.addActionListener(e -> openCancelBookingDialog());

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadTrips() {
        String origin = originBox.getSelectedItem().toString();
        String dest = destBox.getSelectedItem().toString();
        String date = dateField.getText().trim();

        if (origin.equals(dest)) {
            JOptionPane.showMessageDialog(this, "Kalkis ve varis sehri ayni olamaz!");
            return;
        }

        tripsPanel.removeAll();
        List<SeaTrip> trips = bookingService.findTrips(origin, dest, date);

        if (trips.isEmpty()) {
            JLabel emptyLabel = new JLabel("Bu tarih ve guzergahta uygun sefer bulunamadi.");
            emptyLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            emptyLabel.setForeground(Color.RED);
            tripsPanel.add(emptyLabel);
        } else {
            for (SeaTrip trip : trips) {
                tripsPanel.add(createTripCard(trip));
                tripsPanel.add(Box.createVerticalStrut(10));
            }
        }

        tripsPanel.revalidate();
        tripsPanel.repaint();
    }

    private JPanel createTripCard(SeaTrip trip) {
        JPanel card = new JPanel(new BorderLayout(15, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 215, 230), 1, true),
            new EmptyBorder(12, 18, 12, 18)
        ));
        card.setBackground(new Color(250, 252, 255));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel routeLabel = new JLabel(
            trip.getOriginPort() + "  --->  " + trip.getDestinationPort() +
            "   |   Saat: " + trip.getDepartureTime()
        );
        routeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        routeLabel.setForeground(new Color(18, 78, 120));

        JLabel infoLabel = new JLabel(
            "Firma: " + trip.getCompanyName() + "   |   Gemi: " + trip.getVesselName() +
            "   |   Tarih: " + trip.getDepartureDate()
        );
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        infoLabel.setForeground(Color.DARK_GRAY);

        JPanel leftPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        leftPanel.setOpaque(false);
        leftPanel.add(routeLabel);
        leftPanel.add(infoLabel);

        JLabel priceLabel = new JLabel(trip.getTicketPrice() + " TL");
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        priceLabel.setForeground(new Color(0, 128, 70));

        JButton selectBtn = new JButton("Koltuk Sec");
        selectBtn.setBackground(new Color(0, 140, 80));
        selectBtn.setForeground(Color.WHITE);
        selectBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        selectBtn.setFocusPainted(false);
        selectBtn.addActionListener(e -> openSeatSelectionDialog(trip));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        rightPanel.setOpaque(false);
        rightPanel.add(priceLabel);
        rightPanel.add(selectBtn);

        card.add(leftPanel, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);
        return card;
    }

    private void openSeatSelectionDialog(SeaTrip trip) {
        JDialog dialog = new JDialog(this, "Koltuk Secimi - " + trip.getVesselName() + " (" + trip.getDepartureTime() + ")", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel info = new JLabel("  Yesil: Bos   |   Kirmizi: DOLU (Rezerve)", SwingConstants.CENTER);
        info.setFont(new Font("SansSerif", Font.BOLD, 14));
        info.setBorder(new EmptyBorder(10, 10, 5, 10));

        Set<Integer> bookedSeats = bookingService.getBookedSeats(trip.getTripId());
        JPanel grid = new JPanel(new GridLayout(4, 5, 10, 10));
        grid.setBorder(new EmptyBorder(15, 20, 20, 20));

        for (int i = 1; i <= trip.getTotalSeats(); i++) {
            int seatNo = i;
            boolean isBooked = bookedSeats.contains(seatNo);
            JButton seatBtn = new JButton(isBooked ? seatNo + " (DOLU)" : "Koltuk " + seatNo);
            seatBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            seatBtn.setFocusPainted(false);

            if (isBooked) {
                seatBtn.setBackground(new Color(220, 60, 60));
                seatBtn.setForeground(Color.WHITE);
                seatBtn.addActionListener(e ->
                    JOptionPane.showMessageDialog(dialog, "Koltuk " + seatNo + " zaten rezerve edilmis!")
                );
            } else {
                seatBtn.setBackground(new Color(46, 170, 90));
                seatBtn.setForeground(Color.WHITE);
                seatBtn.addActionListener(e -> openPassengerForm(dialog, trip, seatNo));
            }
            grid.add(seatBtn);
        }

        dialog.add(info, BorderLayout.NORTH);
        dialog.add(grid, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void openPassengerForm(JDialog seatDialog, SeaTrip trip, int seatNo) {
        JTextField firstNameField = new JTextField(15);
        JTextField lastNameField = new JTextField(15);
        JTextField phoneField = new JTextField(15);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Ad (First Name):"));
        form.add(firstNameField);
        form.add(new JLabel("Soyad (Last Name):"));
        form.add(lastNameField);
        form.add(new JLabel("Telefon:"));
        form.add(phoneField);

        int res = JOptionPane.showConfirmDialog(
            seatDialog, form,
            "Yolcu Bilgileri (Koltuk " + seatNo + ")",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (res == JOptionPane.OK_OPTION) {
            String first = firstNameField.getText().trim();
            String last = lastNameField.getText().trim();
            String phone = phoneField.getText().trim();

            if (first.isEmpty() || last.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(seatDialog, "Lutfen tum alanlari doldurun!");
                return;
            }

            String pnr = bookingService.bookSeat(trip.getTripId(), seatNo, first, last, phone);
            if (pnr != null) {
                seatDialog.dispose();
                String ticketMsg =
                    "=== REZERVASYON TAMAMLANDI ===\n\n" +
                    "PNR Kodu: " + pnr + "\n" +
                    "Yolcu: " + first + " " + last + "\n" +
                    "Telefon: " + phone + "\n" +
                    "Guzergah: " + trip.getOriginPort() + " -> " + trip.getDestinationPort() + "\n" +
                    "Firma / Gemi: " + trip.getCompanyName() + " / " + trip.getVesselName() + "\n" +
                    "Tarih / Saat: " + trip.getDepartureDate() + "  " + trip.getDepartureTime() + "\n" +
                    "Koltuk No: " + seatNo + "\n" +
                    "Ucret: " + trip.getTicketPrice() + " TL\n\n" +
                    "NOT: Odeme varista (limanda) yapilacaktir.";

                JOptionPane.showMessageDialog(this, ticketMsg, "Bilet Detaylari", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(seatDialog, "Kayit sirasinda hata olustu. Console'u kontrol edin.");
            }
        }
    }

    private void openCancelBookingDialog() {
        String pnr = JOptionPane.showInputDialog(
            this,
            "Iptal etmek istediginiz rezervasyonun PNR kodunu girin (ornek: PNR-A1B2C3):",
            "Rezervasyon Iptal",
            JOptionPane.QUESTION_MESSAGE
        );

        if (pnr == null || pnr.trim().isEmpty()) {
            return;
        }

        pnr = pnr.trim().toUpperCase();
        String details = bookingService.getBookingDetails(pnr);

        if (details == null) {
            JOptionPane.showMessageDialog(
                this,
                "Bu PNR koduna ait rezervasyon bulunamadi: " + pnr,
                "Bulunamadi",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            details + "\n\nBu rezervasyonu iptal etmek istediginize emin misiniz?",
            "Iptal Onayi",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean cancelled = bookingService.cancelBooking(pnr);
            if (cancelled) {
                JOptionPane.showMessageDialog(
                    this,
                    "Rezervasyon basariyla iptal edildi! Koltuk tekrar musait duruma getirildi.",
                    "Iptal Tamamlandi",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Iptal sirasinda bir hata olustu. Console'u kontrol edin.",
                    "Hata",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}