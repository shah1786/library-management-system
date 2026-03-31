package mypackage;
import java.util.ArrayList;

public class Member extends Person {
    private String contact;
    public ArrayList<Transaction> history = new ArrayList<>();
    public ArrayList<Book> borrowedBooks = new ArrayList<>();
    private final int MAX_BOOKS = 5;

    public Member(String name, String id, String contact) {
        super(name, id);
        this.contact = contact;
    }

    public boolean canBorrow() { return borrowedBooks.size() < MAX_BOOKS; }

    public void borrowBook(Book b) {
        if (!canBorrow() || !b.isAvailable()) return;
        b.borrow();
        borrowedBooks.add(b);
        history.add(new Transaction(id, b.getId(), "BORROW"));
    }

    @Override
    public void displayDetails() { 
        System.out.println("Member: " + name + " (ID: " + id + ")"); 
    }
    
    public String getContact() { return contact; }
}