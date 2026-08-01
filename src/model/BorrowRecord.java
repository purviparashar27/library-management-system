package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class BorrowRecord {
    public static final int LENDING_PERIOD_DAYS = 14;
    public static final double DAILY_FINE_RATE = 2.0; // ₹2/day
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private String recordId;
    private String isbn;
    private String memberId;
    private String borrowDate;
    private String dueDate;
    private String returnDate; // null or "" if ACTIVE
    private double fine;
    private String status; // "ACTIVE", "RETURNED"

    public BorrowRecord(String recordId, String isbn, String memberId, String borrowDate, String dueDate, String returnDate, double fine, String status) {
        this.recordId = recordId;
        this.isbn = isbn;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = (returnDate == null) ? "" : returnDate;
        this.fine = fine;
        this.status = status;
    }

    public static String calculateDueDate(String borrowDateStr) {
        try {
            LocalDate bDate = LocalDate.parse(borrowDateStr, DATE_FORMATTER);
            LocalDate dDate = bDate.plusDays(LENDING_PERIOD_DAYS);
            return dDate.format(DATE_FORMATTER);
        } catch (Exception e) {
            return borrowDateStr;
        }
    }

    public double calculateFine(String checkDateStr) {
        if ("RETURNED".equalsIgnoreCase(status) && fine > 0) {
            return fine;
        }
        try {
            LocalDate dDate = LocalDate.parse(dueDate, DATE_FORMATTER);
            LocalDate cDate = LocalDate.parse(checkDateStr, DATE_FORMATTER);
            if (cDate.isAfter(dDate)) {
                long daysLate = ChronoUnit.DAYS.between(dDate, cDate);
                return daysLate * DAILY_FINE_RATE;
            }
        } catch (Exception ignored) {}
        return 0.0;
    }

    public long getDaysLate(String checkDateStr) {
        try {
            LocalDate dDate = LocalDate.parse(dueDate, DATE_FORMATTER);
            LocalDate cDate = LocalDate.parse(checkDateStr, DATE_FORMATTER);
            if (cDate.isAfter(dDate)) {
                return ChronoUnit.DAYS.between(dDate, cDate);
            }
        } catch (Exception ignored) {}
        return 0;
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public String getBorrowDate() { return borrowDate; }
    public void setBorrowDate(String borrowDate) { this.borrowDate = borrowDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }

    public double getFine() { return fine; }
    public void setFine(double fine) { this.fine = fine; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toFileString() {
        return String.format("%s,%s,%s,%s,%s,%s,%.2f,%s",
                recordId, isbn, memberId, borrowDate, dueDate, returnDate, fine, status);
    }

    public static BorrowRecord fromFileString(String line) {
        String[] parts = line.split(",");
        if (parts.length < 8) return null;
        try {
            String rId = parts[0].trim();
            String isbn = parts[1].trim();
            String mId = parts[2].trim();
            String bDate = parts[3].trim();
            String dDate = parts[4].trim();
            String retDate = parts[5].trim();
            double fine = Double.parseDouble(parts[6].trim());
            String status = parts[7].trim();
            return new BorrowRecord(rId, isbn, mId, bDate, dDate, retDate, fine, status);
        } catch (Exception e) {
            return null;
        }
    }
}
