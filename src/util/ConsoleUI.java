package util;

import model.Book;
import model.BorrowRecord;
import model.Member;

import java.util.List;

public class ConsoleUI {
    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String RED    = "\u001B[31m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE   = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN   = "\u001B[36m";
    public static final String WHITE  = "\u001B[37m";

    public static void printBanner() {
        System.out.println(CYAN + BOLD + "╔══════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + BOLD + "║             LIBRARY BOOK MANAGEMENT SYSTEM v1.0              ║" + RESET);
        System.out.println(CYAN + BOLD + "║             BoardInfinity Java Training Project              ║" + RESET);
        System.out.println(CYAN + BOLD + "╚══════════════════════════════════════════════════════════════╝" + RESET);
    }

    public static void printMenu() {
        System.out.println();
        System.out.println(YELLOW + BOLD + "────────── MAIN MENU ──────────" + RESET);
        System.out.println(PURPLE + BOLD + "── BOOKS ──" + RESET);
        System.out.println(GREEN  + " 1. " + WHITE + "Add New Book");
        System.out.println(GREEN  + " 2. " + WHITE + "View All Books");
        System.out.println(GREEN  + " 3. " + WHITE + "View Book Performance Card");
        System.out.println(GREEN  + " 4. " + WHITE + "Search Books (by Title/Author/Genre/ISBN)");
        System.out.println(GREEN  + " 5. " + WHITE + "Update Book Details");
        System.out.println(GREEN  + " 6. " + WHITE + "Delete Book Record");

        System.out.println(PURPLE + BOLD + "── MEMBERS ──" + RESET);
        System.out.println(GREEN  + " 7. " + WHITE + "Register New Member");
        System.out.println(GREEN  + " 8. " + WHITE + "View All Members");
        System.out.println(GREEN  + " 9. " + WHITE + "View Member Profile Card");

        System.out.println(PURPLE + BOLD + "── BORROW & RETURN ──" + RESET);
        System.out.println(GREEN  + "10. " + WHITE + "Issue Book to Member");
        System.out.println(GREEN  + "11. " + WHITE + "Return Book");
        System.out.println(GREEN  + "12. " + WHITE + "View All Active Borrows");
        System.out.println(GREEN  + "13. " + WHITE + "View Overdue Borrows & Fines");

        System.out.println(PURPLE + BOLD + "── REPORTS & ANALYTICS ──" + RESET);
        System.out.println(GREEN  + "14. " + WHITE + "View Library Statistics Report");
        System.out.println(GREEN  + "15. " + WHITE + "Export Summary Report to File");
        System.out.println(RED    + "16. " + WHITE + "Exit Application");
        System.out.println(YELLOW + "───────────────────────────────" + RESET);
        System.out.print(BOLD + "Select an option (1-16): " + RESET);
    }

    public static void printSuccess(String message) {
        System.out.println(GREEN + BOLD + "✔ SUCCESS: " + RESET + GREEN + message + RESET);
    }

    public static void printError(String message) {
        System.out.println(RED + BOLD + "✖ ERROR: " + RESET + RED + message + RESET);
    }

    public static void printInfo(String message) {
        System.out.println(CYAN + BOLD + "ℹ INFO: " + RESET + CYAN + message + RESET);
    }

    public static void printWarning(String message) {
        System.out.println(YELLOW + BOLD + "⚠️ WARNING: " + RESET + YELLOW + message + RESET);
    }

    public static void printBookTable(List<Book> books) {
        if (books.isEmpty()) {
            printInfo("No book records found.");
            return;
        }

        System.out.println();
        System.out.println(BOLD + "┌───────────────────┬──────────────────────────┬──────────────────────┬──────────────┬────────────┬─────────┐" + RESET);
        System.out.printf(BOLD + "│ %-17s │ %-24s │ %-20s │ %-12s │ %-10s │ %-7s │%n" + RESET,
                "ISBN", "Title", "Author", "Genre", "Copies", "Status");
        System.out.println(BOLD + "├───────────────────┼──────────────────────────┼──────────────────────┼──────────────┼────────────┼─────────┤" + RESET);

        for (Book b : books) {
            String statusColor = getStatusColor(b.getAvailabilityStatus());
            System.out.printf("│ %-17s │ %-24s │ %-20s │ %-12s │ %2d / %-5d │ %s%-9s%s │%n",
                    b.getIsbn(),
                    truncate(b.getTitle(), 24),
                    truncate(b.getAuthor(), 20),
                    truncate(b.getGenre(), 12),
                    b.getAvailableCopies(), b.getTotalCopies(),
                    statusColor, b.getAvailabilityStatus(), RESET);
        }

        System.out.println(BOLD + "└───────────────────┴──────────────────────────┴──────────────────────┴──────────────┴────────────┴─────────┘" + RESET);
        System.out.println(CYAN + "Total Books: " + books.size() + RESET);
    }

    public static void printBookCard(Book b) {
        if (b == null) {
            printError("Book not found.");
            return;
        }

        String statusColor = getStatusColor(b.getAvailabilityStatus());
        String bar = getProgressBar(b.getAvailableCopies(), b.getTotalCopies(), 10);

        System.out.println();
        System.out.println(PURPLE + BOLD + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(PURPLE + BOLD + "║                        BOOK DETAILS                        ║" + RESET);
        System.out.println(PURPLE + BOLD + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.printf(PURPLE + BOLD + "║ " + RESET + "%-15s : " + BOLD + "%-38s" + PURPLE + BOLD + " ║%n" + RESET, "Title", truncate(b.getTitle(), 38));
        System.out.printf(PURPLE + BOLD + "║ " + RESET + "%-15s : %-38s" + PURPLE + BOLD + " ║%n" + RESET, "ISBN", b.getIsbn());
        System.out.printf(PURPLE + BOLD + "║ " + RESET + "%-15s : %-38s" + PURPLE + BOLD + " ║%n" + RESET, "Author", b.getAuthor());
        System.out.printf(PURPLE + BOLD + "║ " + RESET + "%-15s : %-38s" + PURPLE + BOLD + " ║%n" + RESET, "Genre", b.getGenre());
        System.out.printf(PURPLE + BOLD + "║ " + RESET + "%-15s : %-38d" + PURPLE + BOLD + " ║%n" + RESET, "Published", b.getPublishYear());
        System.out.printf(PURPLE + BOLD + "║ " + RESET + "%-15s : %d / %d copies" + PURPLE + BOLD + "%-23s ║%n" + RESET,
                "Availability", b.getAvailableCopies(), b.getTotalCopies(), "");
        System.out.printf(PURPLE + BOLD + "║ " + RESET + "%-15s : %s %s%-12s%s" + PURPLE + BOLD + "%-10s ║%n" + RESET,
                "Status", bar, statusColor, b.getAvailabilityStatus(), RESET, "");
        System.out.println(PURPLE + BOLD + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    public static void printMemberTable(List<Member> members) {
        if (members.isEmpty()) {
            printInfo("No members registered.");
            return;
        }

        System.out.println();
        System.out.println(BOLD + "┌───────────┬──────────────────────────┬──────────────────────────────┬──────────────┬────────────┐" + RESET);
        System.out.printf(BOLD + "│ %-9s │ %-24s │ %-28s │ %-12s │ %-10s │%n" + RESET,
                "Member ID", "Member Name", "Email Address", "Phone", "Join Date");
        System.out.println(BOLD + "├───────────┼──────────────────────────┼──────────────────────────────┼──────────────┼────────────┤" + RESET);

        for (Member m : members) {
            System.out.printf("│ %-9s │ %-24s │ %-28s │ %-12s │ %-10s │%n",
                    m.getMemberId(),
                    truncate(m.getName(), 24),
                    truncate(m.getEmail(), 28),
                    m.getPhone(),
                    m.getJoinDate());
        }

        System.out.println(BOLD + "└───────────┴──────────────────────────┴──────────────────────────────┴──────────────┴────────────┘" + RESET);
        System.out.println(CYAN + "Total Members: " + members.size() + RESET);
    }

    public static void printMemberCard(Member member, List<BorrowRecord> history) {
        if (member == null) {
            printError("Member not found.");
            return;
        }

        System.out.println();
        System.out.println(BLUE + BOLD + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BLUE + BOLD + "║                       MEMBER PROFILE                       ║" + RESET);
        System.out.println(BLUE + BOLD + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.printf(BLUE + BOLD + "║ " + RESET + "%-15s : " + BOLD + "%-38s" + BLUE + BOLD + " ║%n" + RESET, "Member ID", member.getMemberId());
        System.out.printf(BLUE + BOLD + "║ " + RESET + "%-15s : %-38s" + BLUE + BOLD + " ║%n" + RESET, "Full Name", member.getName());
        System.out.printf(BLUE + BOLD + "║ " + RESET + "%-15s : %-38s" + BLUE + BOLD + " ║%n" + RESET, "Email", member.getEmail());
        System.out.printf(BLUE + BOLD + "║ " + RESET + "%-15s : %-38s" + BLUE + BOLD + " ║%n" + RESET, "Phone", member.getPhone());
        System.out.printf(BLUE + BOLD + "║ " + RESET + "%-15s : %-38s" + BLUE + BOLD + " ║%n" + RESET, "Joined On", member.getJoinDate());
        System.out.printf(BLUE + BOLD + "║ " + RESET + "%-15s : %-38d" + BLUE + BOLD + " ║%n" + RESET, "Total Borrows", history.size());
        System.out.println(BLUE + BOLD + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    public static void printBorrowTable(List<BorrowRecord> records) {
        if (records.isEmpty()) {
            printInfo("No active borrow records found.");
            return;
        }

        System.out.println();
        System.out.println(BOLD + "┌───────────┬───────────────────┬───────────┬────────────┬────────────┬──────────┐" + RESET);
        System.out.printf(BOLD + "│ %-9s │ %-17s │ %-9s │ %-10s │ %-10s │ %-8s │%n" + RESET,
                "Record ID", "ISBN", "Member ID", "Borrow Date", "Due Date", "Status");
        System.out.println(BOLD + "├───────────┼───────────────────┼───────────┼────────────┼────────────┼──────────┤" + RESET);

        for (BorrowRecord r : records) {
            String color = "ACTIVE".equalsIgnoreCase(r.getStatus()) ? GREEN + BOLD : WHITE;
            System.out.printf("│ %-9s │ %-17s │ %-9s │ %-10s │ %-10s │ %s%-8s%s │%n",
                    r.getRecordId(), r.getIsbn(), r.getMemberId(),
                    r.getBorrowDate(), r.getDueDate(), color, r.getStatus(), RESET);
        }

        System.out.println(BOLD + "└───────────┴───────────────────┴───────────┴────────────┴────────────┴──────────┘" + RESET);
    }

    public static String getProgressBar(double current, double max, int totalBlocks) {
        double ratio = (max <= 0) ? 0 : Math.min(1.0, Math.max(0.0, current / max));
        int filled = (int) Math.round(ratio * totalBlocks);
        StringBuilder sb = new StringBuilder();
        String color = GREEN;
        if (ratio <= 0.0) color = RED;
        else if (ratio <= 0.5) color = YELLOW;

        sb.append(color);
        for (int i = 0; i < filled; i++) sb.append("█");
        sb.append(RESET);
        for (int i = filled; i < totalBlocks; i++) sb.append("░");
        return sb.toString();
    }

    private static String getStatusColor(String status) {
        switch (status) {
            case "Available":    return GREEN + BOLD;
            case "Limited":      return YELLOW + BOLD;
            case "Out of Stock": return RED + BOLD;
            default:             return WHITE;
        }
    }

    private static String truncate(String text, int width) {
        if (text == null) return "";
        if (text.length() <= width) return text;
        return text.substring(0, width - 3) + "...";
    }
}
