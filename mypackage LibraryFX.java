package mypackage;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.*;
import java.util.Scanner;

public class LibraryFX extends Application {

    private ObservableList<Book> books = FXCollections.observableArrayList();
    private ObservableList<Member> members = FXCollections.observableArrayList();
    private Stage primaryStage;
    private final String DATA_FILE = "library_data.txt";
    private Member currentLoggedMember = null;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        loadDataFromFile(); 
        seedMembers();
        showLoginScreen();
    }

    private void seedMembers() {
        if (members.isEmpty()) {
            members.add(new Member("Alice Smith", "M001", "alice@email.com"));
            members.add(new Member("Karim Ahmed", "M002", "karim@email.com"));
            members.add(new Member("Moiz Khan", "M003", "moiz@email.com"));
            members.add(new Member("Shahzaib Ali", "M004", "shahzaib@email.com"));
            members.add(new Member("Rohail Malik", "M005", "rohail@email.com"));
        }
    }

    private void showLoginScreen() {
        Label title = new Label("📚 LIBRARY MANAGEMENT SYSTEM 2025");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Button libBtn = new Button("👨‍💼 Login as Librarian");
        Button memBtn = new Button("👤 Login as Member");
        libBtn.setMinWidth(220); 
        memBtn.setMinWidth(220);
        libBtn.getStyleClass().add("login-btn");
        memBtn.getStyleClass().add("login-btn");

        libBtn.setOnAction(e -> showMainView(true));
        
        memBtn.setOnAction(e -> {
            if (members.isEmpty()) {
                showAlert("Error", "No members available!");
                return;
            }
            ChoiceDialog<Member> dialog = new ChoiceDialog<>(members.get(0), members);
            dialog.setTitle("Member Login");
            dialog.setHeaderText("Select your profile:");
            dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm());
            dialog.showAndWait().ifPresent(member -> {
                this.currentLoggedMember = member;
                showMainView(false);
            });
        });

        VBox layout = new VBox(30, title, libBtn, memBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        
        Scene scene = new Scene(layout, 500, 400);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Library Management System");
        primaryStage.show();
    }

    private void showMainView(boolean isLibrarian) {
        TableView<Book> table = new TableView<>(books);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Book, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));

        TableColumn<Book, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> 
            new javafx.beans.property.SimpleStringProperty(
                c.getValue().isAvailable() ? "✅ Available" : "🔴 Borrowed"));

        table.getColumns().addAll(idCol, titleCol, authorCol, statusCol);

        Button addBtn = new Button("➕ Add Book");
        Button borrowBtn = new Button("📖 Borrow");
        Button returnBtn = new Button("📚 Return");
        Button logoutBtn = new Button("🚪 Logout");

        addBtn.setVisible(isLibrarian);
        addBtn.setManaged(isLibrarian);
        returnBtn.setVisible(!isLibrarian);
        returnBtn.setManaged(!isLibrarian);

        addBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog("New Book Title");
            dialog.setTitle("Add New Book");
            dialog.setHeaderText("Enter book details:");
            dialog.showAndWait().ifPresent(title -> {
                books.add(new Book("B" + (books.size() + 1), title, "Unknown", "General"));
                saveDataToFile();
                table.refresh();
            });
        });

        borrowBtn.setOnAction(e -> handleBorrow(table, isLibrarian));
        returnBtn.setOnAction(e -> handleReturn(table));
        
        logoutBtn.setOnAction(e -> {
            saveDataToFile();
            currentLoggedMember = null;
            showLoginScreen();
        });

        HBox controls = new HBox(15, addBtn, borrowBtn, returnBtn, logoutBtn);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(20));

        String welcomeText = isLibrarian ? 
            "👨‍💼 Librarian Dashboard" : 
            "👤 Welcome, " + currentLoggedMember.getName() + 
            " | 📚 Borrowed: " + currentLoggedMember.borrowedBooks.size() + "/5";

        Label welcomeLabel = new Label(welcomeText);
        welcomeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox root = new VBox(20, welcomeLabel, table, controls);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        primaryStage.setScene(new Scene(root, 900, 600));
    }

    private void handleBorrow(TableView<Book> table, boolean isLibrarian) {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null || !selected.isAvailable()) {
            showAlert("Error", "Please select an available book!");
            return;
        }

        if (!isLibrarian && currentLoggedMember != null) {
            if (currentLoggedMember.canBorrow()) {
                currentLoggedMember.borrowBook(selected);
                table.refresh();
                saveDataToFile();
                showAlert("✅ Success", "Book borrowed successfully!");
            } else {
                showAlert("❌ Limit Reached", "Maximum 5 books allowed!");
            }
        } else {
            selected.borrow();
            table.refresh();
            saveDataToFile();
            showAlert("✅ Success", "Book marked as borrowed!");
        }
    }

    private void handleReturn(TableView<Book> table) {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null || selected.isAvailable()) {
            showAlert("Error", "Please select a borrowed book!");
            return;
        }

        if (currentLoggedMember.borrowedBooks.contains(selected)) {
            selected.returnBook();
            currentLoggedMember.borrowedBooks.remove(selected);
            currentLoggedMember.history.add(new Transaction(
                currentLoggedMember.getId(), selected.getId(), "RETURN"));
            table.refresh();
            saveDataToFile();
            showAlert("✅ Success", "Book returned successfully!");
        } else {
            showAlert("❌ Error", "You didn't borrow this book!");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void saveDataToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            writer.println("# Library Data - Books");
            for (Book b : books) {
                writer.println(b.getId() + "|" + b.getTitle() + "|" + 
                    b.getAuthor() + "|" + b.getGenre() + "|" + b.isAvailable());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadDataFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) { 
            seedData(); 
            return; 
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.startsWith("#") || line.isEmpty()) continue;
                String[] data = line.split("\\|");
                if (data.length < 5) continue;
                Book book = new Book(data[0], data[1], data[2], data[3]);
                if (Boolean.parseBoolean(data[4])) {
                    book.returnBook(); // Make available
                } else {
                    book.borrow();
                }
                books.add(book);
            }
        } catch (Exception e) { 
            seedData(); 
        }
    }

    private void seedData() {
        books.clear();
        // 30 Complete Books
        String[][] bookData = {
            {"101", "Java Programming", "John Doe", "CS"},
            {"102", "The Code Book", "Simon Singh", "CS"},
            {"103", "Clean Code", "Robert Martin", "CS"},
            {"104", "Design Patterns", "Gang of Four", "CS"},
            {"105", "Head First Java", "Kathy Sierra", "CS"},
            {"106", "Effective Java", "Joshua Bloch", "CS"},
            {"107", "The Pragmatic Programmer", "Andy Hunt", "CS"},
            {"108", "Refactoring", "Martin Fowler", "CS"},
            {"109", "Introduction to Algorithms", "CLRS", "CS"},
            {"110", "Operating Systems", "Galvin", "CS"},
            {"201", "To Kill a Mockingbird", "Harper Lee", "Fiction"},
            {"202", "1984", "George Orwell", "Fiction"},
            {"203", "The Great Gatsby", "F. Scott Fitzgerald", "Fiction"},
            {"204", "Pride and Prejudice", "Jane Austen", "Fiction"},
            {"205", "The Catcher in the Rye", "J.D. Salinger", "Fiction"},
            {"301", "Sapiens", "Yuval Noah Harari", "History"},
            {"302", "Guns, Germs, and Steel", "Jared Diamond", "History"},
            {"303", "The Diary of Anne Frank", "Anne Frank", "History"},
            {"401", "The Alchemist", "Paulo Coelho", "Self-Help"},
            {"402", "Atomic Habits", "James Clear", "Self-Help"},
            {"403", "How to Win Friends", "Dale Carnegie", "Self-Help"},
            {"501", "The Hobbit", "J.R.R. Tolkien", "Fantasy"},
            {"502", "Harry Potter", "J.K. Rowling", "Fantasy"},
            {"503", "The Lord of the Rings", "J.R.R. Tolkien", "Fantasy"},
            {"601", "Rich Dad Poor Dad", "Robert Kiyosaki", "Business"},
            {"602", "The Lean Startup", "Eric Ries", "Business"},
            {"603", "Zero to One", "Peter Thiel", "Business"},
            {"701", "The Martian", "Andy Weir", "Sci-Fi"},
            {"702", "Dune", "Frank Herbert", "Sci-Fi"},
            {"703", "Neuromancer", "William Gibson", "Sci-Fi"}
        };

        for (String[] book : bookData) {
            books.add(new Book(book[0], book[1], book[2], book[3]));
        }
        saveDataToFile();
    }

    public static void main(String[] args) { launch(args); }
}