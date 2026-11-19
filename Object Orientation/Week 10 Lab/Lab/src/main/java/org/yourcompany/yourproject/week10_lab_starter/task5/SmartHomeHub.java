package org.yourcompany.yourproject.week10_lab_starter.task5;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Task 5: the hybrid model. Push a hint, pull the details. */
public class SmartHomeHub {

    public static void main(String[] args) {
        SmartHome home = new SmartHome();

        home.attach(new Heating());
        home.attach(new SecurityAlarm());
        home.attach(new ActivityLog());

        home.setTemperature(17.5);
        home.setDoorOpen(true);
        home.setTemperature(21.0);
        home.setDoorOpen(false);
    }
}

// ---------------------------------------------------------------------
// Given: the hint, and the hybrid observer contract
// ---------------------------------------------------------------------
/** The hint: which part of the home changed. */

enum Change { TEMPERATURE, DOOR }

interface HomeObserver {
    void update(SmartHome home, Change change);
}

// ---------------------------------------------------------------------
// The subject
// ---------------------------------------------------------------------
class SmartHome {

    private final List<HomeObserver> observers = new ArrayList<>();
    private double temperature = 20.0;
    private boolean doorOpen = false;

    public void attach(HomeObserver observer) {
        Objects.requireNonNull(observer, "observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public boolean detach(HomeObserver observer) {
        return observers.remove(observer);
    }

    public double getTemperature() { return temperature; }
    public boolean isDoorOpen()    { return doorOpen; }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
        notifyObservers(Change.TEMPERATURE);
    }

    public void setDoorOpen(boolean doorOpen) {
        this.doorOpen = doorOpen;
        notifyObservers(Change.DOOR);
    }

    private void notifyObservers(Change change) {
        for (HomeObserver observer : new ArrayList<>(observers)) {
            observer.update(this, change);
        }
    }
}

// ---------------------------------------------------------------------
// 5.3
// ---------------------------------------------------------------------

class Heating implements HomeObserver {

    /** Below this the heating comes on; at or above it, it goes off. */
    private static final double SWITCH_ON_BELOW = 19.0;

    @Override
    public void update(SmartHome home, Change change) {
        if (change != Change.TEMPERATURE) {
            return;
        }
        double temperature = home.getTemperature();
        if (temperature < SWITCH_ON_BELOW) {
            System.out.printf("Heating: %.1fC, switching on%n", temperature);
        } else {
            System.out.printf("Heating: %.1fC, switching off%n", temperature);
        }
    }
}

class SecurityAlarm implements HomeObserver {
    @Override
    public void update(SmartHome home, Change change) {
        if (change != Change.DOOR) {
            return;
        }
        if (home.isDoorOpen()) {
            System.out.println("Alarm: front door opened");
        }
    }
}

// ---------------------------------------------------------------------
// 5.4
// ---------------------------------------------------------------------

class ActivityLog implements HomeObserver {
    @Override
    public void update(SmartHome home, Change change) {
        System.out.println("Log: " + change + " changed");
    }
}