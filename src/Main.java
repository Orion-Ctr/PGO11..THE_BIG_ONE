import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        //  Sample students
        List<Student> students = new ArrayList<>();
        students.add(new Student("S001", "Anna Kowalska",   "12c", 120));
        students.add(new Student("S002", "Marek Nowak",     "12c",  40));
        students.add(new Student("S003", "Julia Zielinska", "13a",   0));

        //  Sample equipment
        List<Equipment> equipmentList = new ArrayList<>();
        equipmentList.add(new LaptopSet("E001", "Lenovo ThinkPad Lab", 80.0,  32, true));
        equipmentList.add(new LaptopSet("E002", "Dell XPS Demo",       100.0, 16, false));
        equipmentList.add(new CameraKit("E003", "Sony Content Kit",    90.0,   3, true));
        equipmentList.add(new CameraKit("E004", "Canon Interview Kit", 70.0,   1, true));

        //  Service setup
        DiscountPolicy discountPolicy = new LoyaltyDiscountPolicy();
        ReservationService service = new ReservationService(discountPolicy, students, equipmentList);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n========================================");
            System.out.println("  MEDIALAB RESERVATION SYSTEM");
            System.out.println("========================================");
            System.out.println("1. Display students");
            System.out.println("2. Display all equipment");
            System.out.println("3. Display available equipment only");
            System.out.println("4. Search equipment by name");
            System.out.println("5. Display equipment sorted by price");
            System.out.println("6. Create a reservation");
            System.out.println("7. Return equipment");
            System.out.println("8. Display active reservations");
            System.out.println("9. Display report");
            System.out.println("10. Save report to file");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    System.out.println("\n--- STUDENTS ---");
                    for (Student s : service.getStudents()) {
                        System.out.println(s.getDisplayText());
                    }
                    break;

                case "2":
                    System.out.println("\n--- ALL EQUIPMENT ---");
                    for (Equipment e : service.getEquipmentList()) {
                        System.out.println(e.getDisplayText());
                    }
                    break;

                case "3":
                    System.out.println("\n--- AVAILABLE EQUIPMENT ---");
                    List<Equipment> available = service.findAvailableEquipment();
                    if (available.isEmpty()) {
                        System.out.println("No equipment available.");
                    } else {
                        for (Equipment e : available) {
                            System.out.println(e.getDisplayText());
                        }
                    }
                    break;

                case "4":
                    System.out.print("Enter search keyword: ");
                    String keyword = scanner.nextLine().trim();
                    List<Equipment> results = service.searchByName(keyword);
                    if (results.isEmpty()) {
                        System.out.println("No equipment found matching: " + keyword);
                    } else {
                        for (Equipment e : results) {
                            System.out.println(e.getDisplayText());
                        }
                    }
                    break;

                case "5":
                    System.out.println("\n--- EQUIPMENT SORTED BY PRICE ---");
                    for (Equipment e : service.getSortedByPrice()) {
                        System.out.println(e.getDisplayText());
                    }
                    break;

                case "6":
                    System.out.print("Enter student id: ");
                    String studentId = scanner.nextLine().trim();
                    System.out.print("Enter equipment id: ");
                    String equipmentId = scanner.nextLine().trim();
                    System.out.print("Enter number of days (1-14): ");
                    String daysInput = scanner.nextLine().trim();
                    try {
                        int days = Integer.parseInt(daysInput);
                        Reservation reservation = service.createReservation(studentId, equipmentId, days);
                        double cost = reservation.calculateTotalCost(discountPolicy);
                        System.out.println("\nReservation " + reservation.getId() + " created.");
                        System.out.println("Equipment: " + reservation.getEquipment().getName());
                        System.out.println("Cost: " + cost + " PLN");
                        System.out.println("Status: " + reservation.getStatus());
                    } catch (NumberFormatException e) {
                        System.out.println("Error: please enter a valid number of days.");
                    } catch (ReservationException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case "7":
                    System.out.print("Enter reservation id: ");
                    String reservationId = scanner.nextLine().trim();
                    try {
                        service.returnEquipment(reservationId);
                    } catch (ReservationException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case "8":
                    System.out.println("\n--- ACTIVE RESERVATIONS ---");
                    List<Reservation> active = service.getActiveReservations();
                    if (active.isEmpty()) {
                        System.out.println("No active reservations.");
                    } else {
                        for (Reservation r : active) {
                            System.out.println(r.getDisplayText());
                        }
                    }
                    break;

                case "9":
                    service.printReport();
                    break;

                case "10":
                    service.saveReportToFile("medialab_report.txt");
                    break;

                case "0":
                    System.out.println("Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }

        scanner.close();
    }
}
