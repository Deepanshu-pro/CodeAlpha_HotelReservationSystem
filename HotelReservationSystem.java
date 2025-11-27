import java.io.*;
import java.time.LocalDate;
import java.util.*;

/*
 HotelReservationSystem.java
 Console app for booking/cancelling rooms with file persistence.
*/

public class HotelReservationSystem {
    private static final String BOOKINGS_FILE = "bookings.csv";
    private Map<Integer, Room> rooms = new LinkedHashMap<>(); // roomNumber -> Room
    private List<Booking> bookings = new ArrayList<>();
    private Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        new HotelReservationSystem().start();
    }

    void start() {
        seedRooms();
        loadBookings();
        menu();
        saveBookings();
        System.out.println("Goodbye. Bookings saved.");
    }

    void seedRooms() {
        // Create some rooms: numbers 101-110
        for (int i = 101; i <= 104; i++) rooms.put(i, new Room(i, "Standard", 2000));
        for (int i = 201; i <= 203; i++) rooms.put(i, new Room(i, "Deluxe", 3500));
        for (int i = 301; i <= 301; i++) rooms.put(i, new Room(i, "Suite", 6000));
    }

    void menu() {
        while (true) {
            System.out.println("\n--- Hotel Reservation ---");
            System.out.println("1. Show rooms");
            System.out.println("2. Search available by type");
            System.out.println("3. Book a room");
            System.out.println("4. Cancel booking");
            System.out.println("5. List bookings");
            System.out.println("6. Exit");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": showRooms(); break;
                case "2": searchByType(); break;
                case "3": bookRoom(); break;
                case "4": cancelBooking(); break;
                case "5": listBookings(); break;
                case "6": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    void showRooms() {
        System.out.println("Room#\tType\tPrice");
        for (Room r : rooms.values()) {
            System.out.printf("%d\t%s\t₹%.2f\n", r.number, r.type, r.price);
        }
    }

    void searchByType() {
        System.out.print("Enter type (Standard/Deluxe/Suite): ");
        String t = sc.nextLine().trim();
        System.out.print("Enter check-in date (YYYY-MM-DD): ");
        String d = sc.nextLine().trim();
        LocalDate date;
        try { date = LocalDate.parse(d); } catch (Exception e) { System.out.println("Bad date."); return; }
        System.out.println("Available rooms:");
        for (Room r : rooms.values()) {
            if (r.type.equalsIgnoreCase(t) && isAvailable(r.number, date)) {
                System.out.printf("%d\t%s\t₹%.2f\n", r.number, r.type, r.price);
            }
        }
    }

    void bookRoom() {
        try {
            System.out.print("Room number: ");
            int rn = Integer.parseInt(sc.nextLine().trim());
            if (!rooms.containsKey(rn)) { System.out.println("Unknown room."); return; }
            System.out.print("Check-in date (YYYY-MM-DD): ");
            LocalDate d = LocalDate.parse(sc.nextLine().trim());
            if (!isAvailable(rn, d)) { System.out.println("Room not available on that date."); return; }
            System.out.print("Customer name: ");
            String name = sc.nextLine().trim();
            bookings.add(new Booking(UUID.randomUUID().toString(), rn, name, d));
            System.out.println("Booked! Booking ID will be shown in list.");
        } catch (Exception e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    void cancelBooking() {
        listBookings();
        System.out.print("Enter booking id to cancel: ");
        String id = sc.nextLine().trim();
        boolean removed = bookings.removeIf(b -> b.id.equals(id));
        System.out.println(removed ? "Cancelled." : "Booking ID not found.");
    }

    void listBookings() {
        System.out.println("ID\tRoom\tName\tCheck-in");
        for (Booking b : bookings) {
            System.out.printf("%s\t%d\t%s\t%s\n", b.id, b.roomNumber, b.customerName, b.checkIn);
        }
    }

    boolean isAvailable(int roomNumber, LocalDate date) {
        for (Booking b : bookings) {
            if (b.roomNumber == roomNumber && b.checkIn.equals(date)) return false;
        }
        return true;
    }

    void saveBookings() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Booking b : bookings) {
                pw.printf("%s,%d,%s,%s\n", b.id, b.roomNumber, b.customerName.replace(",", " "), b.checkIn.toString());
            }
        } catch (IOException e) { System.err.println("Save failed: " + e.getMessage()); }
    }

    void loadBookings() {
        File f = new File(BOOKINGS_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String l;
            while ((l = br.readLine()) != null) {
                String[] p = l.split(",", 4);
                if (p.length == 4) {
                    bookings.add(new Booking(p[0], Integer.parseInt(p[1]), p[2], LocalDate.parse(p[3])));
                }
            }
        } catch (Exception e) { System.err.println("Load failed: " + e.getMessage()); }
    }

    static class Room {
        int number;
        String type;
        double price;
        Room(int number, String type, double price) { this.number = number; this.type = type; this.price = price; }
    }

    static class Booking {
        String id;
        int roomNumber;
        String customerName;
        LocalDate checkIn;
        Booking(String id, int roomNumber, String customerName, LocalDate checkIn) {
            this.id = id; this.roomNumber = roomNumber; this.customerName = customerName; this.checkIn = checkIn;
        }
    }
}
