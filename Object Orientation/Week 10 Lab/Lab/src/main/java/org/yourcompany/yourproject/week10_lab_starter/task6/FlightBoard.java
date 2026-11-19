package org.yourcompany.yourproject.week10_lab_starter.task6;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Task 6: keep the subject's state consistent before notifying. */
public class FlightBoard {

    public static void main(String[] args) {
        Flight flight = new Flight("BA123", "A2", "18:00");
        flight.attach(new PassengerApp());
        flight.attach(new GateScreen());

        // The airline moves the flight to gate B7 and a later departure, 18:40.
        flight.reschedule("B7", "18:40");

        // Then it moves again: gate C3, 19:15.
        flight.reschedule("C3", "19:15");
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
        for (Observer observer : new ArrayList<>(observers)) {
            observer.update(this);
        }
    }
}

// ---------------------------------------------------------------------
// The concrete subject
// ---------------------------------------------------------------------

class Flight extends Subject {

    private final String number;
    private String gate;
    private String departure;

    Flight(String number, String gate, String departure) {
        this.number = number;
        this.gate = gate;
        this.departure = departure;
    }

    public String getNumber()    { return number; }
    public String getGate()      { return gate; }
    public String getDeparture() { return departure; }

    // 6.1
    
    public void reschedule(String gate, String departure) {
        this.gate = gate;
        this.departure = departure;
        notifyObservers();
    }
}

// ---------------------------------------------------------------------
// Given: two concrete observers
// ---------------------------------------------------------------------

class PassengerApp implements Observer {
    @Override
    public void update(Subject subject) {
        if (subject instanceof Flight f) {
            System.out.println("App: " + f.getNumber() + " departs " + f.getDeparture()
                    + " from gate " + f.getGate());
        }
    }
}

class GateScreen implements Observer {
    @Override
    public void update(Subject subject) {
        if (subject instanceof Flight f) {
            LocalTime boarding = LocalTime.parse(f.getDeparture()).minusMinutes(30);
            System.out.println("Gate " + f.getGate() + ": " + f.getNumber()
                    + " boards at " + boarding);
        }
    }
}