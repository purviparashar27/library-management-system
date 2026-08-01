package manager;

import model.Book;
import model.BorrowRecord;
import model.Member;
import util.FileHandler;

import java.util.*;

public class LibraryManager {
    public static final String DEFAULT_BOOKS_FILE   = "data/books.txt";
    public static final String DEFAULT_MEMBERS_FILE = "data/members.txt";
    public static final String DEFAULT_BORROWS_FILE = "data/borrows.txt";

    private final List<Book> books;
    private final List<Member> members;
    private final List<BorrowRecord> borrows;

    private final String booksFilePath;
    private final String membersFilePath;
    private final String borrowsFilePath;

    public LibraryManager() {
        this(DEFAULT_BOOKS_FILE, DEFAULT_MEMBERS_FILE, DEFAULT_BORROWS_FILE);
    }

    public LibraryManager(String booksFilePath, String membersFilePath, String borrowsFilePath) {
        this.booksFilePath = booksFilePath;
        this.membersFilePath = membersFilePath;
        this.borrowsFilePath = borrowsFilePath;

        this.books = FileHandler.loadBooks(booksFilePath);
        this.members = FileHandler.loadMembers(membersFilePath);
        this.borrows = FileHandler.loadBorrows(borrowsFilePath);
    }

    // ── BOOK OPERATIONS ──

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public Book findBookByISBN(String isbn) {
        if (isbn == null) return null;
        for (Book b : books) {
            if (b.getIsbn().equalsIgnoreCase(isbn.trim())) {
                return b;
            }
        }
        return null;
    }

    public List<Book> searchBooks(String query) {
        List<Book> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) return results;
        String q = query.toLowerCase().trim();

        for (Book b : books) {
            if (b.getIsbn().toLowerCase().contains(q) ||
                b.getTitle().toLowerCase().contains(q) ||
                b.getAuthor().toLowerCase().contains(q) ||
                b.getGenre().toLowerCase().contains(q)) {
                results.add(b);
            }
        }
        return results;
    }

    public boolean addBook(Book book) {
        books.add(book);
        return saveBooks();
    }

    public boolean updateBook(String isbn, String newTitle, String newAuthor, String newGenre, int newYear, int newTotalCopies) {
        Book b = findBookByISBN(isbn);
        if (b == null) return false;

        int borrowedCopies = b.getTotalCopies() - b.getAvailableCopies();
        if (newTotalCopies < borrowedCopies) {
            return false; // Cannot set total copies lower than currently borrowed copies
        }

        b.setTitle(newTitle);
        b.setAuthor(newAuthor);
        b.setGenre(newGenre);
        b.setPublishYear(newYear);
        b.setTotalCopies(newTotalCopies);
        b.setAvailableCopies(newTotalCopies - borrowedCopies);

        return saveBooks();
    }

    public boolean deleteBook(String isbn) {
        Book b = findBookByISBN(isbn);
        if (b == null) return false;

        // Prevent deletion if book is currently borrowed
        for (BorrowRecord r : borrows) {
            if (r.getIsbn().equalsIgnoreCase(isbn) && "ACTIVE".equalsIgnoreCase(r.getStatus())) {
                return false;
            }
        }

        books.remove(b);
        return saveBooks();
    }

    // ── MEMBER OPERATIONS ──

    public List<Member> getAllMembers() {
        return new ArrayList<>(members);
    }

    public Member findMemberById(String memberId) {
        if (memberId == null) return null;
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(memberId.trim())) {
                return m;
            }
        }
        return null;
    }

    public String generateNextMemberId() {
        int maxId = 0;
        for (Member m : members) {
            String id = m.getMemberId();
            if (id.startsWith("M-")) {
                try {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > maxId) maxId = num;
                } catch (Exception ignored) {}
            }
        }
        return String.format("M-%03d", maxId + 1);
    }

    public boolean registerMember(Member member) {
        members.add(member);
        return saveMembers();
    }

    // ── BORROW / RETURN WORKFLOWS ──

    public String generateNextRecordId() {
        int maxId = 0;
        for (BorrowRecord r : borrows) {
            String id = r.getRecordId();
            if (id.startsWith("BR-")) {
                try {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > maxId) maxId = num;
                } catch (Exception ignored) {}
            }
        }
        return String.format("BR-%05d", maxId + 1);
    }

    public boolean issueBook(String isbn, String memberId, String issueDateStr) {
        Book book = findBookByISBN(isbn);
        Member member = findMemberById(memberId);

        if (book == null || member == null || book.getAvailableCopies() <= 0) {
            return false;
        }

        String recordId = generateNextRecordId();
        String dueDateStr = BorrowRecord.calculateDueDate(issueDateStr);

        BorrowRecord record = new BorrowRecord(
                recordId, book.getIsbn(), member.getMemberId(),
                issueDateStr, dueDateStr, "", 0.0, "ACTIVE"
        );

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        borrows.add(record);

        return saveBooks() && saveBorrows();
    }

    public boolean returnBook(String recordId, String returnDateStr) {
        BorrowRecord record = findBorrowRecordById(recordId);
        if (record == null || !"ACTIVE".equalsIgnoreCase(record.getStatus())) {
            return false;
        }

        Book book = findBookByISBN(record.getIsbn());
        double fine = record.calculateFine(returnDateStr);

        record.setReturnDate(returnDateStr);
        record.setFine(fine);
        record.setStatus("RETURNED");

        if (book != null) {
            book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
        }

        return saveBooks() && saveBorrows();
    }

    public BorrowRecord findBorrowRecordById(String recordId) {
        if (recordId == null) return null;
        for (BorrowRecord r : borrows) {
            if (r.getRecordId().equalsIgnoreCase(recordId.trim())) {
                return r;
            }
        }
        return null;
    }

    public List<BorrowRecord> getAllBorrows() {
        return new ArrayList<>(borrows);
    }

    public List<BorrowRecord> getActiveBorrows() {
        List<BorrowRecord> active = new ArrayList<>();
        for (BorrowRecord r : borrows) {
            if ("ACTIVE".equalsIgnoreCase(r.getStatus())) {
                active.add(r);
            }
        }
        return active;
    }

    public List<BorrowRecord> getMemberBorrowHistory(String memberId) {
        List<BorrowRecord> history = new ArrayList<>();
        for (BorrowRecord r : borrows) {
            if (r.getMemberId().equalsIgnoreCase(memberId)) {
                history.add(r);
            }
        }
        return history;
    }

    // ── SAVE HELPERS ──

    public boolean saveBooks() {
        return FileHandler.saveBooks(books, booksFilePath);
    }

    public boolean saveMembers() {
        return FileHandler.saveMembers(members, membersFilePath);
    }

    public boolean saveBorrows() {
        return FileHandler.saveBorrows(borrows, borrowsFilePath);
    }
}
