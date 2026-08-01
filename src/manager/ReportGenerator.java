package manager;

import model.Book;
import model.BorrowRecord;
import model.Member;
import util.ConsoleUI;

import java.util.*;

public class ReportGenerator {

    public static void displayLibraryStats(List<Book> books, List<Member> members, List<BorrowRecord> borrows, String currentDateStr) {
        System.out.println();
        System.out.println(ConsoleUI.CYAN + ConsoleUI.BOLD + "════════════════════════ LIBRARY ANALYTICS & STATS ════════════════════════" + ConsoleUI.RESET);

        int totalTitles = books.size();
        int totalPhysicalCopies = 0;
        int totalAvailableCopies = 0;
        for (Book b : books) {
            totalPhysicalCopies += b.getTotalCopies();
            totalAvailableCopies += b.getAvailableCopies();
        }

        int activeBorrowsCount = 0;
        int overdueCount = 0;
        double totalFineCollected = 0.0;
        double totalFineOutstanding = 0.0;

        Map<String, Integer> bookBorrowCounts = new HashMap<>();
        Map<String, Integer> memberBorrowCounts = new HashMap<>();

        for (BorrowRecord r : borrows) {
            bookBorrowCounts.put(r.getIsbn(), bookBorrowCounts.getOrDefault(r.getIsbn(), 0) + 1);
            memberBorrowCounts.put(r.getMemberId(), memberBorrowCounts.getOrDefault(r.getMemberId(), 0) + 1);

            if ("ACTIVE".equalsIgnoreCase(r.getStatus())) {
                activeBorrowsCount++;
                double fine = r.calculateFine(currentDateStr);
                if (fine > 0) {
                    overdueCount++;
                    totalFineOutstanding += fine;
                }
            } else if ("RETURNED".equalsIgnoreCase(r.getStatus())) {
                totalFineCollected += r.getFine();
            }
        }

        System.out.printf("  %-32s : %d%n", "Total Unique Titles", totalTitles);
        System.out.printf("  %-32s : %d (Available: %d)%n", "Total Physical Book Copies", totalPhysicalCopies, totalAvailableCopies);
        System.out.printf("  %-32s : %d%n", "Registered Library Members", members.size());
        System.out.printf("  %-32s : %d%n", "Currently Active Borrows", activeBorrowsCount);
        System.out.printf("  %-32s : %d%n", "Overdue Active Borrows", overdueCount);
        System.out.printf("  %-32s : ₹%.2f%n", "Total Outstanding Overdue Fines", totalFineOutstanding);
        System.out.printf("  %-32s : ₹%.2f%n", "Total Fines Collected (History)", totalFineCollected);

        // Top 3 Popular Books
        System.out.println();
        System.out.println(ConsoleUI.YELLOW + ConsoleUI.BOLD + "── MOST POPULAR BOOKS (By Borrow Count) ──" + ConsoleUI.RESET);
        List<Map.Entry<String, Integer>> sortedBooks = new ArrayList<>(bookBorrowCounts.entrySet());
        sortedBooks.sort((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()));

        if (sortedBooks.isEmpty()) {
            System.out.println("  No borrow history recorded yet.");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : sortedBooks) {
                if (rank > 3) break;
                Book b = findBook(entry.getKey(), books);
                String title = (b != null) ? b.getTitle() : entry.getKey();
                String author = (b != null) ? b.getAuthor() : "Unknown";
                System.out.printf("  #%d  %-25s — %-18s (%d borrow(s))%n", rank, title, author, entry.getValue());
                rank++;
            }
        }

        // Top 3 Borrowers
        System.out.println();
        System.out.println(ConsoleUI.PURPLE + ConsoleUI.BOLD + "── TOP BORROWERS ──" + ConsoleUI.RESET);
        List<Map.Entry<String, Integer>> sortedMembers = new ArrayList<>(memberBorrowCounts.entrySet());
        sortedMembers.sort((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()));

        if (sortedMembers.isEmpty()) {
            System.out.println("  No member borrow history recorded yet.");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : sortedMembers) {
                if (rank > 3) break;
                Member m = findMember(entry.getKey(), members);
                String name = (m != null) ? m.getName() : entry.getKey();
                System.out.printf("  #%d  %-25s (ID: %s) — %d book(s) borrowed%n", rank, name, entry.getKey(), entry.getValue());
                rank++;
            }
        }

        System.out.println(ConsoleUI.CYAN + ConsoleUI.BOLD + "═══════════════════════════════════════════════════════════════════════════" + ConsoleUI.RESET);
    }

    public static void displayOverdueList(List<BorrowRecord> borrows, List<Book> books, List<Member> members, String currentDateStr) {
        System.out.println();
        System.out.println(ConsoleUI.RED + ConsoleUI.BOLD + "⚠️  OVERDUE BORROWS REPORT (As of " + currentDateStr + ")" + ConsoleUI.RESET);

        List<BorrowRecord> overdueRecords = new ArrayList<>();
        double totalFine = 0.0;

        for (BorrowRecord r : borrows) {
            if ("ACTIVE".equalsIgnoreCase(r.getStatus())) {
                double fine = r.calculateFine(currentDateStr);
                if (fine > 0) {
                    overdueRecords.add(r);
                    totalFine += fine;
                }
            }
        }

        if (overdueRecords.isEmpty()) {
            ConsoleUI.printSuccess("Great news! There are currently no overdue books.");
            return;
        }

        System.out.println(ConsoleUI.BOLD + "┌───────────┬──────────────────────────┬──────────────────────┬────────────┬───────────┬──────────┐" + RESET);
        System.out.printf(ConsoleUI.BOLD + "│ %-9s │ %-24s │ %-20s │ %-10s │ %-9s │ %-8s │%n" + RESET,
                "Record ID", "Book Title", "Member Name", "Due Date", "Days Late", "Fine");
        System.out.println(ConsoleUI.BOLD + "├───────────┼──────────────────────────┼──────────────────────┼────────────┼───────────┼──────────┤" + RESET);

        for (BorrowRecord r : overdueRecords) {
            Book b = findBook(r.getIsbn(), books);
            Member m = findMember(r.getMemberId(), members);
            String title = (b != null) ? b.getTitle() : r.getIsbn();
            String name = (m != null) ? m.getName() : r.getMemberId();
            long daysLate = r.getDaysLate(currentDateStr);
            double fine = r.calculateFine(currentDateStr);

            System.out.printf("│ %-9s │ %-24s │ %-20s │ %-10s │ %-9d │ " + ConsoleUI.RED + ConsoleUI.BOLD + "₹%-7.2f" + RESET + " │%n",
                    r.getRecordId(), truncate(title, 24), truncate(name, 20),
                    r.getDueDate(), daysLate, fine);
        }

        System.out.println(ConsoleUI.BOLD + "└───────────┴──────────────────────────┴──────────────────────┴────────────┴───────────┴──────────┘" + RESET);
        System.out.printf(ConsoleUI.RED + ConsoleUI.BOLD + "Total Outstanding Overdue Fines: ₹%.2f%n" + RESET, totalFine);
    }

    public static String generateExportableReport(List<Book> books, List<Member> members, List<BorrowRecord> borrows, String currentDateStr) {
        StringBuilder sb = new StringBuilder();
        sb.append("===============================================================\n");
        sb.append("         LIBRARY BOOK MANAGEMENT SYSTEM - SUMMARY REPORT       \n");
        sb.append("===============================================================\n\n");
        sb.append("Report Date: ").append(currentDateStr).append("\n\n");

        int totalPhysicalCopies = 0;
        int totalAvailableCopies = 0;
        for (Book b : books) {
            totalPhysicalCopies += b.getTotalCopies();
            totalAvailableCopies += b.getAvailableCopies();
        }

        int activeBorrows = 0;
        int overdueBorrows = 0;
        double outstandingFine = 0.0;
        double collectedFine = 0.0;

        for (BorrowRecord r : borrows) {
            if ("ACTIVE".equalsIgnoreCase(r.getStatus())) {
                activeBorrows++;
                double fine = r.calculateFine(currentDateStr);
                if (fine > 0) {
                    overdueBorrows++;
                    outstandingFine += fine;
                }
            } else if ("RETURNED".equalsIgnoreCase(r.getStatus())) {
                collectedFine += r.getFine();
            }
        }

        sb.append(String.format("Total Unique Book Titles    : %d\n", books.size()));
        sb.append(String.format("Total Physical Book Copies  : %d (Available: %d)\n", totalPhysicalCopies, totalAvailableCopies));
        sb.append(String.format("Registered Library Members : %d\n", members.size()));
        sb.append(String.format("Currently Active Borrows    : %d\n", activeBorrows));
        sb.append(String.format("Overdue Active Borrows      : %d\n", overdueBorrows));
        sb.append(String.format("Total Outstanding Fines    : ₹%.2f\n", outstandingFine));
        sb.append(String.format("Total Collected Fines      : ₹%.2f\n\n", collectedFine));

        sb.append("---------------------------------------------------------------\n");
        sb.append("BOOK INVENTORY ROSTER:\n");
        sb.append("---------------------------------------------------------------\n");
        sb.append(String.format("%-17s | %-24s | %-20s | %-7s\n", "ISBN", "Title", "Author", "Copies"));
        sb.append("---------------------------------------------------------------\n");
        for (Book b : books) {
            sb.append(String.format("%-17s | %-24s | %-20s | %2d/%-4d\n",
                    b.getIsbn(), truncate(b.getTitle(), 24), truncate(b.getAuthor(), 20),
                    b.getAvailableCopies(), b.getTotalCopies()));
        }

        sb.append("\n===============================================================\n");
        return sb.toString();
    }

    private static Book findBook(String isbn, List<Book> books) {
        for (Book b : books) {
            if (b.getIsbn().equalsIgnoreCase(isbn)) return b;
        }
        return null;
    }

    private static Member findMember(String memberId, List<Member> members) {
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(memberId)) return m;
        }
        return null;
    }

    private static String truncate(String text, int width) {
        if (text == null) return "";
        if (text.length() <= width) return text;
        return text.substring(0, width - 3) + "...";
    }

    private static final String RESET = "\u001B[0m";
}
