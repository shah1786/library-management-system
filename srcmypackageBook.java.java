package mypackage;

public class Book {
    private String id, title, author, genre;
    private boolean available = true;

    public Book(String id, String title, String author, String genre) {
        this.id = id; this.title = title; this.author = author; this.genre = genre;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public boolean isAvailable() { return available; }

    public void borrow() { available = false; }
    public void returnBook() { available = true; }

    @Override
    public String toString() { return id + " - " + title; }
}