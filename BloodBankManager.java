import java.io.*;
import java.time.LocalDate;
import java.util.*;

/*
 * Blood Bank Manager
 * Concepts: Hash Table, Linked List, Binary Search, Sorting, File Handling
 * Compile: javac BloodBankManager.java
 * Run:     java BloodBankManager
 */
public class BloodBankManager {

    private static final String FILE_NAME = "blood_bank.txt";
    private static final String[] BLOOD_GROUPS =
            {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    // -------------------- Data Classes --------------------

    static class Donor {
        String id, name, bloodGroup, contact;

        Donor(String id, String name, String bloodGroup, String contact) {
            this.id = id;
            this.name = name;
            this.bloodGroup = bloodGroup;
            this.contact = contact;
        }
    }

    static class Donation {
        String id, donorId, date;
        double quantity;

        Donation(String id, String donorId, String date, double quantity) {
            this.id = id;
            this.donorId = donorId;
            this.date = date;
            this.quantity = quantity;
        }
    }

    static class DonationNode {
        Donation data;
        DonationNode next;

        DonationNode(Donation data) {
            this.data = data;
        }
    }

    static class BloodUnit {
        String id, bloodGroup, collectionDate, expiryDate, status;

        BloodUnit(String id, String bloodGroup, String collectionDate,
                  String expiryDate, String status) {
            this.id = id;
            this.bloodGroup = bloodGroup;
            this.collectionDate = collectionDate;
            this.expiryDate = expiryDate;
            this.status = status;
        }
    }

    // -------------------- Hash Table for Donors --------------------

    static class DonorHashTable {
        static class Entry {
            Donor donor;
            Entry next;

            Entry(Donor donor) {
                this.donor = donor;
            }
        }

        private final Entry[] buckets = new Entry[101];

        private int hash(String key) {
            return Math.floorMod(key.toUpperCase().hashCode(), buckets.length);
        }

        void put(Donor donor) {
            int index = hash(donor.id);
            Entry current = buckets[index];

            while (current != null) {
                if (current.donor.id.equalsIgnoreCase(donor.id)) {
                    current.donor = donor;
                    return;
                }
                current = current.next;
            }

            Entry newEntry = new Entry(donor);
            newEntry.next = buckets[index]; // separate chaining
            buckets[index] = newEntry;
        }

        Donor get(String id) {
            Entry current = buckets[hash(id)];
            while (current != null) {
                if (current.donor.id.equalsIgnoreCase(id)) {
                    return current.donor;
                }
                current = current.next;
            }
            return null;
        }

        List<Donor> getAll() {
            List<Donor> result = new ArrayList<>();
            for (Entry bucket : buckets) {
                Entry current = bucket;
                while (current != null) {
                    result.add(current.donor);
                    current = current.next;
                }
            }
            return result;
        }
    }

    // -------------------- Main Storage --------------------

    private static final DonorHashTable donors = new DonorHashTable();
    private static DonationNode donationHead = null;
    private static DonationNode donationTail = null;
    private static final List<BloodUnit> bloodUnits = new ArrayList<>();

    private static int nextDonorNumber = 101;
    private static int nextDonationNumber = 101;
    private static int nextUnitNumber = 101;

    // -------------------- Validation --------------------

    private static boolean isValidBloodGroup(String group) {
        for (String valid : BLOOD_GROUPS) {
            if (valid.equalsIgnoreCase(group)) {
                return true;
            }
        }
        return false;
    }

    private static String readNonEmpty(Scanner sc, String message) {
        while (true) {
            System.out.print(message);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static LocalDate readDate(Scanner sc, String message) {
        while (true) {
            System.out.print(message);
            try {
                return LocalDate.parse(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    // -------------------- Donor Operations --------------------

    private static void registerDonor(Scanner sc) {
        String name = readNonEmpty(sc, "Enter donor name: ");
        String group = readNonEmpty(sc, "Enter blood group: ").toUpperCase();

        if (!isValidBloodGroup(group)) {
            System.out.println("Invalid blood group. Use A+, A-, B+, B-, AB+, AB-, O+ or O-.");
            return;
        }

        System.out.print("Enter contact number: ");
        String contact = sc.nextLine().trim();

        String id = "D" + nextDonorNumber++;
        donors.put(new Donor(id, name, group, contact));

        System.out.println("Donor registered: " + id + " | " + name + " | " + group);
    }

    private static void searchDonor(Scanner sc) {
        String id = readNonEmpty(sc, "Enter donor ID: ").toUpperCase();
        Donor donor = donors.get(id);

        if (donor == null) {
            System.out.println("Donor " + id + " not found.");
        } else {
            System.out.println("Donor found: " + donor.id + " | " + donor.name
                    + " | " + donor.bloodGroup + " | " + donor.contact);
        }
    }

    // -------------------- Donation Linked List --------------------

    private static void addDonation(Scanner sc) {
        String donorId = readNonEmpty(sc, "Enter donor ID: ").toUpperCase();

        if (donors.get(donorId) == null) {
            System.out.println("Donor " + donorId + " not found.");
            return;
        }

        LocalDate date = readDate(sc, "Enter donation date (YYYY-MM-DD): ");
        double quantity;

        try {
            System.out.print("Enter quantity in units: ");
            quantity = Double.parseDouble(sc.nextLine().trim());
            if (quantity <= 0) {
                System.out.println("Quantity must be greater than zero.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity.");
            return;
        }

        String id = "DN" + nextDonationNumber++;
        Donation donation = new Donation(id, donorId, date.toString(), quantity);
        DonationNode node = new DonationNode(donation);

        if (donationHead == null) {
            donationHead = donationTail = node;
        } else {
            donationTail.next = node;
            donationTail = node;
        }

        System.out.println("Donation recorded successfully. Donation ID: " + id);
    }

    private static void displayDonations() {
        if (donationHead == null) {
            System.out.println("No donation records found.");
            return;
        }

        DonationNode current = donationHead;
        while (current != null) {
            Donation d = current.data;
            System.out.println(d.id + " | Donor: " + d.donorId
                    + " | Date: " + d.date + " | Quantity: " + d.quantity);
            current = current.next;
        }
    }

    // -------------------- Blood Unit Operations --------------------

    private static void addBloodUnit(Scanner sc) {
        String group = readNonEmpty(sc, "Enter blood group: ").toUpperCase();

        if (!isValidBloodGroup(group)) {
            System.out.println("Invalid blood group.");
            return;
        }

        LocalDate collectionDate = readDate(sc, "Enter collection date (YYYY-MM-DD): ");
        LocalDate expiryDate = readDate(sc, "Enter expiry date (YYYY-MM-DD): ");

        if (!expiryDate.isAfter(collectionDate)) {
            System.out.println("Expiry date must be after collection date.");
            return;
        }

        String id = "BU" + nextUnitNumber++;
        bloodUnits.add(new BloodUnit(id, group, collectionDate.toString(),
                expiryDate.toString(), "Available"));

        sortBloodUnits();
        System.out.println("Blood unit added successfully. Unit ID: " + id);
    }

    // Sort first by blood group, then by expiry date.
    private static void sortBloodUnits() {
        bloodUnits.sort(Comparator
                .comparing((BloodUnit unit) -> unit.bloodGroup)
                .thenComparing(unit -> unit.expiryDate));
    }

    // Manual binary search on the sorted blood-group field.
    private static int binarySearchBloodGroup(String group) {
        int low = 0;
        int high = bloodUnits.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int comparison = bloodUnits.get(mid).bloodGroup.compareTo(group);

            if (comparison == 0) {
                return mid;
            } else if (comparison < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    private static boolean isEligible(BloodUnit unit) {
        return unit.status.equalsIgnoreCase("Available")
                && LocalDate.parse(unit.expiryDate).isAfter(LocalDate.now());
    }

    private static void searchBloodUnits(Scanner sc) {
        String group = readNonEmpty(sc, "Enter required blood group: ").toUpperCase();

        if (!isValidBloodGroup(group)) {
            System.out.println("Invalid blood group.");
            return;
        }

        int index = binarySearchBloodGroup(group);
        int count = 0;

        if (index != -1) {
            // Move to the first matching group.
            int start = index;
            while (start > 0
                    && bloodUnits.get(start - 1).bloodGroup.equals(group)) {
                start--;
            }

            // Print all eligible units of the requested group.
            for (int i = start; i < bloodUnits.size()
                    && bloodUnits.get(i).bloodGroup.equals(group); i++) {
                BloodUnit unit = bloodUnits.get(i);
                if (isEligible(unit)) {
                    count++;
                    System.out.println(unit.id + " | " + unit.bloodGroup
                            + " | Expiry: " + unit.expiryDate
                            + " | " + unit.status);
                }
            }
        }

        System.out.println("Available " + group + " units: " + count);
    }

    private static void issueBloodUnit(Scanner sc) {
        String group = readNonEmpty(sc, "Enter required blood group: ").toUpperCase();

        if (!isValidBloodGroup(group)) {
            System.out.println("Invalid blood group.");
            return;
        }

        // Sorting by expiry date ensures the earliest valid unit is considered first.
        bloodUnits.sort(Comparator.comparing(unit -> unit.expiryDate));

        for (BloodUnit unit : bloodUnits) {
            if (unit.bloodGroup.equals(group) && isEligible(unit)) {
                unit.status = "Issued";
                System.out.println("Issued the earliest-expiring valid "
                        + group + " unit: " + unit.id);
                sortBloodUnits();
                return;
            }
        }

        sortBloodUnits();
        System.out.println("No valid available " + group + " unit found.");
    }

    private static void displayUnitsSortedByExpiry() {
        bloodUnits.sort(Comparator.comparing(unit -> unit.expiryDate));

        if (bloodUnits.isEmpty()) {
            System.out.println("No blood-unit records found.");
        } else {
            System.out.println("Blood units sorted by expiry date:");
            for (BloodUnit unit : bloodUnits) {
                String actualStatus = unit.status;
                if (actualStatus.equals("Available")
                        && !LocalDate.parse(unit.expiryDate).isAfter(LocalDate.now())) {
                    actualStatus = "Expired";
                }

                System.out.println(unit.id + " | " + unit.bloodGroup
                        + " | Expiry: " + unit.expiryDate + " | " + actualStatus);
            }
        }

        sortBloodUnits();
    }

    // -------------------- File Handling --------------------

    private static void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Donor donor : donors.getAll()) {
                writer.println("DONOR|" + donor.id + "|" + donor.name + "|"
                        + donor.bloodGroup + "|" + donor.contact);
            }

            DonationNode current = donationHead;
            while (current != null) {
                Donation d = current.data;
                writer.println("DONATION|" + d.id + "|" + d.donorId + "|"
                        + d.date + "|" + d.quantity);
                current = current.next;
            }

            for (BloodUnit unit : bloodUnits) {
                writer.println("UNIT|" + unit.id + "|" + unit.bloodGroup + "|"
                        + unit.collectionDate + "|" + unit.expiryDate + "|"
                        + unit.status);
            }

            System.out.println("All records saved in " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);

                try {
                    if (parts[0].equals("DONOR") && parts.length == 5) {
                        Donor donor = new Donor(parts[1], parts[2], parts[3], parts[4]);
                        donors.put(donor);
                        nextDonorNumber = Math.max(nextDonorNumber,
                                Integer.parseInt(parts[1].substring(1)) + 1);

                    } else if (parts[0].equals("DONATION") && parts.length == 5) {
                        Donation donation = new Donation(parts[1], parts[2],
                                parts[3], Double.parseDouble(parts[4]));
                        DonationNode node = new DonationNode(donation);

                        if (donationHead == null) {
                            donationHead = donationTail = node;
                        } else {
                            donationTail.next = node;
                            donationTail = node;
                        }

                        nextDonationNumber = Math.max(nextDonationNumber,
                                Integer.parseInt(parts[1].substring(2)) + 1);

                    } else if (parts[0].equals("UNIT") && parts.length == 6) {
                        bloodUnits.add(new BloodUnit(parts[1], parts[2], parts[3],
                                parts[4], parts[5]));
                        nextUnitNumber = Math.max(nextUnitNumber,
                                Integer.parseInt(parts[1].substring(2)) + 1);
                    }
                } catch (Exception badRecord) {
                    System.out.println("Skipping invalid record in data file: " + line);
                }
            }

            sortBloodUnits();
            System.out.println("Saved records loaded successfully.");
        } catch (IOException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    // -------------------- Main Menu --------------------

    private static void showMenu() {
        System.out.println("\n========== BLOOD BANK MANAGER ==========");
        System.out.println("1. Register Donor");
        System.out.println("2. Record Donation");
        System.out.println("3. Add Blood Unit");
        System.out.println("4. Search Blood Units");
        System.out.println("5. Issue Blood Unit");
        System.out.println("6. Sort Blood Units by Expiry Date");
        System.out.println("7. Search Donor");
        System.out.println("8. Display Donation Records");
        System.out.println("9. Save and Exit");
        System.out.println("========================================");
        System.out.print("Enter your choice: ");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        loadData();

        while (true) {
            showMenu();
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    registerDonor(sc);
                    break;
                case "2":
                    addDonation(sc);
                    break;
                case "3":
                    addBloodUnit(sc);
                    break;
                case "4":
                    searchBloodUnits(sc);
                    break;
                case "5":
                    issueBloodUnit(sc);
                    break;
                case "6":
                    displayUnitsSortedByExpiry();
                    break;
                case "7":
                    searchDonor(sc);
                    break;
                case "8":
                    displayDonations();
                    break;
                case "9":
                    saveData();
                    sc.close();
                    System.out.println("Thank you for using Blood Bank Manager.");
                    return;
                default:
                    System.out.println("Invalid choice. Please select 1 to 9.");
            }
        }
    }
}
