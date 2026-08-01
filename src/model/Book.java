package model;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private int publishYear;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, String genre, int publishYear, int totalCopies, int availableCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.publishYear = publishYear;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getPublishYear() { return publishYear; }
    public void setPublishYear(int publishYear) { this.publishYear = publishYear; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public String getAvailabilityStatus() {
        if (availableCopies <= 0) return "Out of Stock";
        if (availableCopies <= totalCopies / 2) return "Limited";
        return "Available";
    }

    public String toFileString() {
        return String.format("%s,%s,%s,%s,%d,%d,%d",
                isbn, title, author, genre, publishYear, totalCopies, availableCopies);
    }

    public static Book fromFileString(String line) {
        String[] parts = line.split(",");
        if (parts.length < 7) return null;
        try {
            String isbn = parts[0].trim();
            String title = parts[1].trim();
            String author = parts[2].trim();
            String genre = parts[3].trim();
            int year = Integer.parseInt(parts[4].trim());
            int total = Integer.parseInt(parts[5].trim());
            int avail = Integer.parseInt(parts[6].trim());
            return new Book(isbn, title, author, genre, year, total, avail);
        } catch (Exception e) {
            return null;
        }
    }
}
