package util;

import model.Book;
import model.BorrowRecord;
import model.Member;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    public static List<Book> loadBooks(String filePath) {
        List<Book> books = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return books;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                Book b = Book.fromFileString(line);
                if (b != null) books.add(b);
            }
        } catch (IOException e) {
            ConsoleUI.printError("Failed to load books file: " + e.getMessage());
        }
        return books;
    }

    public static boolean saveBooks(List<Book> books, String filePath) {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("# isbn,title,author,genre,publishYear,totalCopies,availableCopies");
            writer.newLine();
            for (Book b : books) {
                writer.write(b.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            ConsoleUI.printError("Failed to save books file: " + e.getMessage());
            return false;
        }
    }

    public static List<Member> loadMembers(String filePath) {
        List<Member> members = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return members;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                Member m = Member.fromFileString(line);
                if (m != null) members.add(m);
            }
        } catch (IOException e) {
            ConsoleUI.printError("Failed to load members file: " + e.getMessage());
        }
        return members;
    }

    public static boolean saveMembers(List<Member> members, String filePath) {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("# memberId,name,email,phone,joinDate");
            writer.newLine();
            for (Member m : members) {
                writer.write(m.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            ConsoleUI.printError("Failed to save members file: " + e.getMessage());
            return false;
        }
    }

    public static List<BorrowRecord> loadBorrows(String filePath) {
        List<BorrowRecord> records = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return records;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                BorrowRecord r = BorrowRecord.fromFileString(line);
                if (r != null) records.add(r);
            }
        } catch (IOException e) {
            ConsoleUI.printError("Failed to load borrows file: " + e.getMessage());
        }
        return records;
    }

    public static boolean saveBorrows(List<BorrowRecord> records, String filePath) {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("# recordId,isbn,memberId,borrowDate,dueDate,returnDate,fine,status");
            writer.newLine();
            for (BorrowRecord r : records) {
                writer.write(r.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            ConsoleUI.printError("Failed to save borrows file: " + e.getMessage());
            return false;
        }
    }

    public static boolean exportReport(String content, String filePath) {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(content);
            return true;
        } catch (IOException e) {
            ConsoleUI.printError("Failed to export report: " + e.getMessage());
            return false;
        }
    }

    private static void ensureParentDirectory(String filePath) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
