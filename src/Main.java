import manager.LibraryManager;
import manager.ReportGenerator;
import model.Book;
import model.BorrowRecord;
import model.Member;
import util.ConsoleUI;
import util.FileHandler;
import util.Validator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String EXPORT_FILE_PATH = "data/report.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LibraryManager manager = new LibraryManager();

        ConsoleUI.printBanner();
        ConsoleUI.printInfo(String.format("Loaded %d books | %d members | %d active borrows",
                manager.getAllBooks().size(),
                manager.getAllMembers().size(),
                manager.getActiveBorrows().size()));

        boolean running = true;

        while (running) {
            ConsoleUI.printMenu();
            String input = scanner.nextLine().trim();

            int choice = -1;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid choice! Please enter a number between 1 and 16.");
                continue;
            }

            String todayStr = LocalDate.now().format(DATE_FORMATTER);

            switch (choice) {
                case 1:  handleAddBook(scanner, manager); break;
                case 2:  ConsoleUI.printBookTable(manager.getAllBooks()); break;
                case 3:  handleViewBookCard(scanner, manager); break;
                case 4:  handleSearchBooks(scanner, manager); break;
                case 5:  handleUpdateBook(scanner, manager); break;
                case 6:  handleDeleteBook(scanner, manager); break;
                case 7:  handleRegisterMember(scanner, manager, todayStr); break;
                case 8:  ConsoleUI.printMemberTable(manager.getAllMembers()); break;
                case 9:  handleViewMemberCard(scanner, manager); break;
                case 10: handleIssueBook(scanner, manager, todayStr); break;
                case 11: handleReturnBook(scanner, manager, todayStr); break;
                case 12: ConsoleUI.printBorrowTable(manager.getActiveBorrows()); break;
                case 13: ReportGenerator.displayOverdueList(manager.getAllBorrows(), manager.getAllBooks(), manager.getAllMembers(), todayStr); break;
                case 14: ReportGenerator.displayLibraryStats(manager.getAllBooks(), manager.getAllMembers(), manager.getAllBorrows(), todayStr); break;
                case 15: handleExportReport(manager, todayStr); break;
                case 16:
                    running = false;
                    ConsoleUI.printSuccess("All library records auto-saved. Thank you for using Library Book Management System!");
                    break;
                default:
                    ConsoleUI.printError("Choice out of range! Please choose between 1 and 16.");
            }
        }

        scanner.close();
    }

    private static void handleAddBook(Scanner scanner, LibraryManager manager) {
        System.out.println();
        System.out.println(ConsoleUI.BOLD + "=== ADD NEW BOOK ===" + ConsoleUI.RESET);

        String isbn = "";
        while (true) {
            System.out.print("Enter ISBN (e.g., 978-0-7432-7356-5): ");
            isbn = scanner.nextLine().trim();
            if (!Validator.isValidISBN(isbn)) {
                ConsoleUI.printError("Invalid ISBN format! Must contain 10-13 digits/characters.");
                continue;
            }
            if (Validator.isDuplicateISBN(isbn, manager.getAllBooks())) {
                ConsoleUI.printError("Book with ISBN '" + isbn + "' already exists in inventory!");
                continue;
            }
            break;
        }

        System.out.print("Enter Book Title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Enter Author Name: ");
        String author = scanner.nextLine().trim();

        System.out.print("Enter Genre (e.g., Fiction, Science, Technology, History): ");
        String genre = scanner.nextLine().trim();

        int year = 2024;
        while (true) {
            System.out.print("Enter Publication Year: ");
            try {
                year = Integer.parseInt(scanner.nextLine().trim());
                if (!Validator.isValidYear(year)) {
                    ConsoleUI.printError("Invalid publication year! Must be between 1000 and 2026.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid input! Please enter a valid 4-digit year.");
            }
        }

        int totalCopies = 1;
        while (true) {
            System.out.print("Enter Total Physical Copies: ");
            try {
                totalCopies = Integer.parseInt(scanner.nextLine().trim());
                if (totalCopies <= 0) {
                    ConsoleUI.printError("Total copies must be a positive number (> 0)!");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid integer entered!");
            }
        }

        Book book = new Book(isbn, title, author, genre, year, totalCopies, totalCopies);
        if (manager.addBook(book)) {
            ConsoleUI.printSuccess("Book '" + title + "' added successfully to inventory!");
        } else {
            ConsoleUI.printError("Failed to save book to database file.");
        }
    }

    private static void handleViewBookCard(Scanner scanner, LibraryManager manager) {
        System.out.println();
        System.out.print("Enter ISBN to view book details: ");
        String isbn = scanner.nextLine().trim();
        Book b = manager.findBookByISBN(isbn);
        if (b != null) {
            ConsoleUI.printBookCard(b);
        } else {
            ConsoleUI.printError("No book found with ISBN '" + isbn + "'.");
        }
    }

    private static void handleSearchBooks(Scanner scanner, LibraryManager manager) {
        System.out.println();
        System.out.print("Enter search keyword (Title / Author / Genre / ISBN): ");
        String query = scanner.nextLine().trim();
        List<Book> results = manager.searchBooks(query);
        if (results.isEmpty()) {
            ConsoleUI.printError("No books found matching query: '" + query + "'");
        } else {
            ConsoleUI.printInfo("Found " + results.size() + " matching book(s):");
            ConsoleUI.printBookTable(results);
        }
    }

    private static void handleUpdateBook(Scanner scanner, LibraryManager manager) {
        System.out.println();
        System.out.println(ConsoleUI.BOLD + "=== UPDATE BOOK DETAILS ===" + ConsoleUI.RESET);
        System.out.print("Enter ISBN of book to update: ");
        String isbn = scanner.nextLine().trim();

        Book b = manager.findBookByISBN(isbn);
        if (b == null) {
            ConsoleUI.printError("Book with ISBN '" + isbn + "' not found!");
            return;
        }

        ConsoleUI.printInfo("Updating book: " + b.getTitle());

        System.out.printf("Current Title: %s | Press Enter to keep, or type new: ", b.getTitle());
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) title = b.getTitle();

        System.out.printf("Current Author: %s | Press Enter to keep, or type new: ", b.getAuthor());
        String author = scanner.nextLine().trim();
        if (author.isEmpty()) author = b.getAuthor();

        System.out.printf("Current Genre: %s | Press Enter to keep, or type new: ", b.getGenre());
        String genre = scanner.nextLine().trim();
        if (genre.isEmpty()) genre = b.getGenre();

        int year = b.getPublishYear();
        System.out.printf("Current Publication Year: %d | Press Enter to keep, or type new: ", b.getPublishYear());
        String yearLine = scanner.nextLine().trim();
        if (!yearLine.isEmpty()) {
            try {
                int y = Integer.parseInt(yearLine);
                if (Validator.isValidYear(y)) year = y;
            } catch (NumberFormatException ignored) {}
        }

        int totalCopies = b.getTotalCopies();
        System.out.printf("Current Total Copies: %d | Press Enter to keep, or type new: ", b.getTotalCopies());
        String copiesLine = scanner.nextLine().trim();
        if (!copiesLine.isEmpty()) {
            try {
                int c = Integer.parseInt(copiesLine);
                if (c > 0) totalCopies = c;
            } catch (NumberFormatException ignored) {}
        }

        if (manager.updateBook(isbn, title, author, genre, year, totalCopies)) {
            ConsoleUI.printSuccess("Book updated successfully!");
            ConsoleUI.printBookCard(manager.findBookByISBN(isbn));
        } else {
            ConsoleUI.printError("Failed to update book (check if total copies is less than currently borrowed copies).");
        }
    }

    private static void handleDeleteBook(Scanner scanner, LibraryManager manager) {
        System.out.println();
        System.out.println(ConsoleUI.BOLD + "=== DELETE BOOK ===" + ConsoleUI.RESET);
        System.out.print("Enter ISBN to delete: ");
        String isbn = scanner.nextLine().trim();

        Book b = manager.findBookByISBN(isbn);
        if (b == null) {
            ConsoleUI.printError("Book with ISBN '" + isbn + "' not found!");
            return;
        }

        System.out.print(ConsoleUI.RED + ConsoleUI.BOLD + "Are you sure you want to delete '"
                + b.getTitle() + "' (ISBN: " + isbn + ")? (y/N): " + ConsoleUI.RESET);
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("yes")) {
            if (manager.deleteBook(isbn)) {
                ConsoleUI.printSuccess("Book deleted successfully from database.");
            } else {
                ConsoleUI.printError("Cannot delete book! Copies are currently borrowed by members.");
            }
        } else {
            ConsoleUI.printInfo("Delete operation cancelled.");
        }
    }

    private static void handleRegisterMember(Scanner scanner, LibraryManager manager, String todayStr) {
        System.out.println();
        System.out.println(ConsoleUI.BOLD + "=== REGISTER NEW MEMBER ===" + ConsoleUI.RESET);

        String memberId = manager.generateNextMemberId();
        ConsoleUI.printInfo("Auto-generated Member ID: " + memberId);

        String name = "";
        while (true) {
            System.out.print("Enter Member Full Name: ");
            name = scanner.nextLine().trim();
            if (!Validator.isValidName(name)) {
                ConsoleUI.printError("Invalid name! Please enter letters and spaces only.");
                continue;
            }
            break;
        }

        String email = "";
        while (true) {
            System.out.print("Enter Email Address: ");
            email = scanner.nextLine().trim();
            if (!Validator.isValidEmail(email)) {
                ConsoleUI.printError("Invalid email format (e.g., user@example.com)!");
                continue;
            }
            break;
        }

        String phone = "";
        while (true) {
            System.out.print("Enter 10-Digit Mobile Phone Number: ");
            phone = scanner.nextLine().trim();
            if (!Validator.isValidPhone(phone)) {
                ConsoleUI.printError("Invalid phone number! Must be a 10-digit number.");
                continue;
            }
            break;
        }

        Member m = new Member(memberId, name, email, phone, todayStr);
        if (manager.registerMember(m)) {
            ConsoleUI.printSuccess("Member '" + name + "' registered successfully with ID: " + memberId);
        } else {
            ConsoleUI.printError("Failed to save member to database.");
        }
    }

    private static void handleViewMemberCard(Scanner scanner, LibraryManager manager) {
        System.out.println();
        System.out.print("Enter Member ID (e.g., M-001): ");
        String mId = scanner.nextLine().trim();
        Member m = manager.findMemberById(mId);
        if (m != null) {
            List<BorrowRecord> history = manager.getMemberBorrowHistory(mId);
            ConsoleUI.printMemberCard(m, history);
            if (!history.isEmpty()) {
                System.out.println(ConsoleUI.BOLD + "\n── BORROW HISTORY ──" + ConsoleUI.RESET);
                ConsoleUI.printBorrowTable(history);
            }
        } else {
            ConsoleUI.printError("Member with ID '" + mId + "' not found.");
        }
    }

    private static void handleIssueBook(Scanner scanner, LibraryManager manager, String todayStr) {
        System.out.println();
        System.out.println(ConsoleUI.BOLD + "=== ISSUE BOOK TO MEMBER ===" + ConsoleUI.RESET);

        System.out.print("Enter Book ISBN: ");
        String isbn = scanner.nextLine().trim();
        Book b = manager.findBookByISBN(isbn);
        if (b == null) {
            ConsoleUI.printError("Book with ISBN '" + isbn + "' not found!");
            return;
        }
        if (b.getAvailableCopies() <= 0) {
            ConsoleUI.printError("Sorry! '" + b.getTitle() + "' is currently OUT OF STOCK (0 copies available).");
            return;
        }

        System.out.print("Enter Member ID: ");
        String mId = scanner.nextLine().trim();
        Member m = manager.findMemberById(mId);
        if (m == null) {
            ConsoleUI.printError("Member with ID '" + mId + "' not found!");
            return;
        }

        if (manager.issueBook(isbn, mId, todayStr)) {
            String dueDate = BorrowRecord.calculateDueDate(todayStr);
            ConsoleUI.printSuccess(String.format("Issued '%s' to member %s (%s). Due Date: %s (14 days)",
                    b.getTitle(), m.getName(), m.getMemberId(), dueDate));
        } else {
            ConsoleUI.printError("Failed to issue book.");
        }
    }

    private static void handleReturnBook(Scanner scanner, LibraryManager manager, String todayStr) {
        System.out.println();
        System.out.println(ConsoleUI.BOLD + "=== RETURN BOOK ===" + ConsoleUI.RESET);

        System.out.print("Enter Borrow Record ID (e.g., BR-00001): ");
        String rId = scanner.nextLine().trim();

        BorrowRecord record = manager.findBorrowRecordById(rId);
        if (record == null) {
            ConsoleUI.printError("Borrow Record '" + rId + "' not found!");
            return;
        }
        if (!"ACTIVE".equalsIgnoreCase(record.getStatus())) {
            ConsoleUI.printError("Borrow Record '" + rId + "' has ALREADY been returned!");
            return;
        }

        double fine = record.calculateFine(todayStr);
        if (fine > 0) {
            ConsoleUI.printWarning(String.format("This book is OVERDUE by %d day(s)! Outstanding Fine: ₹%.2f (₹2/day)",
                    record.getDaysLate(todayStr), fine));
        }

        if (manager.returnBook(rId, todayStr)) {
            ConsoleUI.printSuccess("Book returned successfully!");
            if (fine > 0) {
                ConsoleUI.printInfo(String.format("Collected fine of ₹%.2f from Member ID %s.", fine, record.getMemberId()));
            }
        } else {
            ConsoleUI.printError("Failed to process return.");
        }
    }

    private static void handleExportReport(LibraryManager manager, String todayStr) {
        String reportText = ReportGenerator.generateExportableReport(
                manager.getAllBooks(), manager.getAllMembers(), manager.getAllBorrows(), todayStr
        );
        if (FileHandler.exportReport(reportText, EXPORT_FILE_PATH)) {
            ConsoleUI.printSuccess("Summary report exported successfully to: " + EXPORT_FILE_PATH);
        } else {
            ConsoleUI.printError("Failed to export summary report.");
        }
    }
}
