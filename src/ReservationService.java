import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.io.FileWriter;
import java.io.IOException;

public class ReservationService implements Reportable {

    private final DiscountPolicy discountPolicy;
    private final List<Student> students;
    private final List<Equipment> equipmentList;
    private final List<Reservation> reservations;
    private int reservationCounter = 1;

    public ReservationService(DiscountPolicy discountPolicy,
                               List<Student> students,
                               List<Equipment> equipmentList) {
        this.discountPolicy = discountPolicy;
        this.students = students;
        this.equipmentList = equipmentList;
        this.reservations = new ArrayList<>();
    }

    //  Create a reservation
    public Reservation createReservation(String studentId, String equipmentId, int days) {
        Student student = findStudentById(studentId);
        if (student == null) {
            throw new ReservationException("Error: student " + studentId + " not found.");
        }

        Equipment equipment = findEquipmentById(equipmentId);
        if (equipment == null) {
            throw new ReservationException("Error: equipment " + equipmentId + " not found.");
        }

        if (!equipment.isAvailable()) {
            throw new ReservationException("Error: equipment " + equipmentId + " is not available.");
        }

        if (days < 1 || days > 14) {
            throw new ReservationException("Error: number of days must be between 1 and 14.");
        }

        String reservationId = "R" + String.format("%03d", reservationCounter++);
        Reservation reservation = new Reservation(reservationId, student, equipment, days);
        equipment.setAvailable(false);
        reservations.add(reservation);
        return reservation;
    }

    //  Return equipment
    public void returnEquipment(String reservationId) {
        Reservation reservation = findReservationById(reservationId);
        if (reservation == null) {
            throw new ReservationException("Error: reservation " + reservationId + " not found.");
        }

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new ReservationException("Error: reservation " + reservationId + " is not active.");
        }

        reservation.setStatus(ReservationStatus.RETURNED);
        reservation.getEquipment().setAvailable(true);

        // Award loyalty points: 1 point per 10 PLN
        double cost = reservation.calculateTotalCost(discountPolicy);
        int pointsEarned = (int) (cost / 10);
        reservation.getStudent().addLoyaltyPoints(pointsEarned);

        System.out.println("Equipment returned. The student received " + pointsEarned + " loyalty points.");
    }

    //  Find available equipment
    public List<Equipment> findAvailableEquipment() {
        List<Equipment> available = new ArrayList<>();
        for (Equipment e : equipmentList) {
            if (e.isAvailable()) {
                available.add(e);
            }
        }
        return available;
    }

    //  Search equipment by name
    public List<Equipment> searchByName(String keyword) {
        List<Equipment> results = new ArrayList<>();
        for (Equipment e : equipmentList) {
            if (e.getName().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(e);
            }
        }
        return results;
    }

    // Sort equipment by daily price
    public List<Equipment> getSortedByPrice() {
        return equipmentList.stream()
                .sorted(Comparator.comparingDouble(Equipment::calculateDailyPrice))
                .collect(Collectors.toList());
    }

    //  Active reservations
    public List<Reservation> getActiveReservations() {
        List<Reservation> active = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.ACTIVE) {
                active.add(r);
            }
        }
        return active;
    }

    //  Completed reservations
    public List<Reservation> getReturnedReservations() {
        List<Reservation> returned = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.RETURNED) {
                returned.add(r);
            }
        }
        return returned;
    }

    //  Total revenue from completed reservations
    public double calculateTotalRevenue() {
        double total = 0;
        for (Reservation r : getReturnedReservations()) {
            total += r.calculateTotalCost(discountPolicy);
        }
        return total;
    }

    //  Student with highest loyalty points
    public Student getTopStudent() {
        Student top = null;
        for (Student s : students) {
            if (top == null || s.getLoyaltyPoints() > top.getLoyaltyPoints()) {
                top = s;
            }
        }
        return top;
    }

    //  Print report to console (from Reportable interface)
    @Override
    public void printReport() {
        System.out.println("========================================");
        System.out.println("  COMPLETED RESERVATIONS REPORT");
        System.out.println("========================================");
        List<Reservation> returned = getReturnedReservations();
        if (returned.isEmpty()) {
            System.out.println("No completed reservations yet.");
        } else {
            for (Reservation r : returned) {
                System.out.println(r.getDisplayText());
                System.out.println("  Total cost: " + r.calculateTotalCost(discountPolicy) + " PLN");
            }
        }
        System.out.println("Total revenue: " + calculateTotalRevenue() + " PLN");
        Student top = getTopStudent();
        if (top != null) {
            System.out.println("Top student: " + top.getDisplayText());
        }
    }

    //  Extended: save report to file
    public void saveReportToFile(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("=== MEDIALAB RESERVATION REPORT ===\n\n");
            writer.write("COMPLETED RESERVATIONS:\n");
            for (Reservation r : getReturnedReservations()) {
                writer.write(r.getDisplayText() + "\n");
                writer.write("  Total cost: " + r.calculateTotalCost(discountPolicy) + " PLN\n");
            }
            writer.write("\nTotal revenue: " + calculateTotalRevenue() + " PLN\n");
            Student top = getTopStudent();
            if (top != null) {
                writer.write("Top student: " + top.getDisplayText() + "\n");
            }
            System.out.println("Report saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving report: " + e.getMessage());
        }
    }

    //  Getters for lists
    public List<Student> getStudents()         { return students; }
    public List<Equipment> getEquipmentList()  { return equipmentList; }

    //  Helpers
    private Student findStudentById(String id) {
        for (Student s : students) {
            if (s.getId().equals(id)) return s;
        }
        return null;
    }

    private Equipment findEquipmentById(String id) {
        for (Equipment e : equipmentList) {
            if (e.getId().equals(id)) return e;
        }
        return null;
    }

    private Reservation findReservationById(String id) {
        for (Reservation r : reservations) {
            if (r.getId().equals(id)) return r;
        }
        return null;
    }
}
