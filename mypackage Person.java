package mypackage;

public abstract class Person {
    protected String name, id;
    public Person(String name, String id) { this.name = name; this.id = id; }
    public String getName() { return name; }
    public String getId() { return id; }
    public abstract void displayDetails();
}