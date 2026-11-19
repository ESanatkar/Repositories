package org.yourcompany.yourproject.week10_lab_starter.task2;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Task 2: attach and detach observers while the program runs. */
public class LibraryHolds {

    public static void main(String[] args) {
        Book dune = new Book("Dune");
        CatalogueScreen catalogue = new CatalogueScreen();
        Member aisha = new Member("Aisha");
        Member ben = new Member("Ben");

        // 2.1
        dune.attach(catalogue);
        dune.attach(aisha);
        dune.attach(ben);

        dune.borrow();
        dune.giveBack();

        // 2.2
        System.out.println("Ben removed: " + dune.detach(ben));
        System.out.println("Ben removed again: " + dune.detach(ben));

        dune.borrow();

        // 2.4
        dune.attach(new OneTimeHold("Chen"));

        dune.giveBack();
        dune.borrow();
        dune.giveBack();

        System.out.println("Observers attached: " + dune.observerCount());
    }
}

// ---------------------------------------------------------------------
// Given: Observer and Subject, as in the lecture
// ---------------------------------------------------------------------

interface Observer {
    void update(Subject subject);
}

abstract class Subject {

    private final List<Observer> observers = new ArrayList<>();

    public void attach(Observer observer) {
        Objects.requireNonNull(observer, "observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public boolean detach(Observer observer) {
        return observers.remove(observer);
    }

    protected void notifyObservers() {
        for (Observer observer : new ArrayList<>(observers)) {   // iterate over a copy
            observer.update(this);
        }
    }

    public int observerCount() {
        return observers.size();
    }
}

// ---------------------------------------------------------------------
// Given: the concrete subject
// ---------------------------------------------------------------------
class Book extends Subject {

    private final String title;
    private boolean available = true;

    Book(String title) { this.title = title; }

    public String getTitle()     { return title; }
    public boolean isAvailable() { return available; }

    public void borrow() {
        available = false;
        notifyObservers();
    }

    public void giveBack() {
        available = true;
        notifyObservers();
    }
}

// ---------------------------------------------------------------------
// Given: two concrete observers
// ---------------------------------------------------------------------
class CatalogueScreen implements Observer {
    @Override
    public void update(Subject subject) {
        if (subject instanceof Book book) {
            String state = book.isAvailable() ? "available" : "on loan";
            System.out.println("Catalogue: " + book.getTitle() + " is " + state);
        }
    }
}

class Member implements Observer {

    private final String name;

    Member(String name) { this.name = name; }

    @Override
    public void update(Subject subject) {
        if (subject instanceof Book book && book.isAvailable()) {
            System.out.println("Email to " + name + ": " + book.getTitle() + " is available");
        }
    }
}

// ---------------------------------------------------------------------
// 2.3
// ---------------------------------------------------------------------

class OneTimeHold implements Observer {

    private final String name;

    OneTimeHold(String name) { this.name = name; }

    @Override
    public void update(Subject subject) {
        if (subject instanceof Book book && book.isAvailable()) {
            System.out.println("Hold for " + name + ":");
            System.out.println(book.getTitle() + " is ready to collect");
            subject.detach(this);
        }
    }
}