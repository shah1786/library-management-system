package mypackage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String memberId, bookId, type;
    private LocalDate date = LocalDate.now();

    public Transaction(String memberId, String bookId, String type) {
        this.memberId = memberId; this.bookId = bookId; this.type = type;
    }

    @Override
    public String toString() { 
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + 
               " | " + memberId + " | " + bookId + " | " + type; 
    }
}