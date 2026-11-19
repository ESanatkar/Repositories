package org.yourcompany.yourproject.week10_lab_starter.task4;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Task 4: the pull model. Observers ask the subject for the data they need. */
public class ParcelTracking {

    public static void main(String[] args) {
        Parcel parcel = new Parcel("P-104");

        // 4.4
        parcel.attach(new CustomerApp());
        parcel.attach(new DepotScreen());
        parcel.attach(new DeliveryText());

        parcel.moveTo("Collected", "Leeds depot");
        parcel.moveTo("In transit", "Manchester hub");
        parcel.moveTo("Out for delivery", "Manchester");
        parcel.moveTo("Delivered", "Front door");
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
class Parcel extends Subject {

    private final String trackingId;
    private String status = "Booked";
    private String location = "Sender";

    Parcel(String trackingId) { this.trackingId = trackingId; }

    public String getTrackingId() { return trackingId; }
    public String getStatus()     { return status; }
    public String getLocation()   { return location; }

    public void moveTo(String status, String location) {
        // 4.1
        this.status = status;
        this.location = location;
        notifyObservers();
    }
}

// ---------------------------------------------------------------------
// 4.2
// ---------------------------------------------------------------------

class CustomerApp implements Observer {

    @Override
    public void update(Subject subject) {
        if (subject instanceof Parcel parcel) {
            System.out.println("App: parcel " + parcel.getTrackingId() + " is " + parcel.getStatus());
        }
    }
}

// ---------------------------------------------------------------------
// 4.3
// ---------------------------------------------------------------------

class DepotScreen implements Observer {

    @Override
    public void update(Subject subject) {
        if (subject instanceof Parcel parcel) {
            System.out.println("Depot: " + parcel.getTrackingId() + " scanned at " + parcel.getLocation());
        }
    }
}

class DeliveryText implements Observer {

    @Override
    public void update(Subject subject) {
        if (subject instanceof Parcel parcel && "Delivered".equals(parcel.getStatus())) {
            System.out.println("Text: your parcel " + parcel.getTrackingId() + " was left at " + parcel.getLocation());
        }
    }
}