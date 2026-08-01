package util;

import model.Book;
import model.Member;
import java.util.List;

public class Validator {

    public static boolean isValidISBN(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) return false;
        String clean = isbn.trim().replaceAll("-", "");
        return clean.matches("^[0-9X]{10,13}$");
    }

    public static boolean isDuplicateISBN(String isbn, List<Book> books) {
        for (Book b : books) {
            if (b.getIsbn().equalsIgnoreCase(isbn.trim())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        return phone.trim().matches("^[0-9]{10}$");
    }

    public static boolean isValidYear(int year) {
        return year >= 1000 && year <= 2026;
    }

    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        return name.trim().matches("^[a-zA-Z\\s.-]+$");
    }

    public static boolean isDuplicateMemberId(String id, List<Member> members) {
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(id.trim())) {
                return true;
            }
        }
        return false;
    }
}
