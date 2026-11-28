package library;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {

    private Map<String, Book> books = new HashMap<>();
    private Map<String, Copy> copies = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();
    private List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        copies.put(inventoryNumber,
                new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        members.put(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Copy not found");
        }

        return copy;
    }

    public Loan lend(String memberNumber,
                     String inventoryNumber,
                     LocalDate today) {

        Member member = members.get(memberNumber);
        Copy copy = copies.get(inventoryNumber);

        if (member == null || copy == null) {
            throw new IllegalArgumentException("Unknown member or copy");
        }

        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy is not available");
        }

        long count = loans.stream()
                .filter(loan -> loan.getMember().getNumber()
                        .equals(memberNumber))
                .filter(Loan::isOpen)
                .count();

        if (count >= 5) {
            throw new IllegalStateException("Maximum loans reached");
        }

        Loan loan = new Loan(member, copy, today);
        copy.setAvailable(false);
        loans.add(loan);

        return loan;
    }

    public void returnCopy(String inventoryNumber, LocalDate today) {

        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Copy not found");
        }

        for (Loan loan : loans) {
            if (loan.getCopy() == copy && loan.isOpen()) {
                loan.returnLoan(today);
                return;
            }
        }

        throw new IllegalStateException("No active loan found");
    }
    public List<Book> searchByTitle(String keyword) {
        List<Book> result = new ArrayList<>();

        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase()
                    .contains(keyword.toLowerCase())) {
                result.add(book);
            }
        }

        return result;
    }  
}



