package org.yourcompany.yourproject.week10_lab_starter.task1;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Task 1: build the four components of the Observer pattern. */
public class FootballScores {

    public static void main(String[] args) {
        FootballMatch match = new FootballMatch("City", "United");
        System.out.println("Kick-off: " + match.getHomeTeam() + " vs " + match.getAwayTeam());

        // 1.5
        Scoreboard scoreboard = new Scoreboard();
        GoalCommentary commentary = new GoalCommentary();
        match.attach(scoreboard);
        match.attach(commentary);

        match.scoreGoal("City");
        match.scoreGoal("United");
        match.scoreGoal("City");
    }
}

// ---------------------------------------------------------------------
// Component 2: the Observer interface
// ---------------------------------------------------------------------

interface Observer {
    // 1.1
    void update(Subject subject);
}

// ---------------------------------------------------------------------
// Component 1: the subject
// ---------------------------------------------------------------------

abstract class Subject {

    private final List<Observer> observers = new ArrayList<>();

    public void attach(Observer observer) {
        // 1.2
        Objects.requireNonNull(observer, "observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public boolean detach(Observer observer) {
        // 1.2
        return observers.remove(observer);
    }

    protected void notifyObservers() {
        // 1.2
        for (Observer observer : new ArrayList<>(observers)) {
            observer.update(this);
        }
    }
}

// ---------------------------------------------------------------------
// Component 3: the concrete subject
// ---------------------------------------------------------------------

class FootballMatch extends Subject { // 1.3

    private final String homeTeam;
    private final String awayTeam;
    private int homeGoals;
    private int awayGoals;
    private String lastScorer = "";

    FootballMatch(String homeTeam, String awayTeam) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
    }

    public String getHomeTeam()   { return homeTeam; }
    public String getAwayTeam()   { return awayTeam; }
    public int getHomeGoals()     { return homeGoals; }
    public int getAwayGoals()     { return awayGoals; }
    public String getLastScorer() { return lastScorer; }

    public void scoreGoal(String team) {
        // 1.3
        if (team.equals(homeTeam)) {
            homeGoals++;
        } else {
            awayGoals++;
        }
        lastScorer = team;
        notifyObservers();
    }
}

// ---------------------------------------------------------------------
// Component 4: concrete observers
// ---------------------------------------------------------------------

class Scoreboard implements Observer { // 1.4
    @Override
    public void update(Subject subject) {
        if (subject instanceof FootballMatch match) {
            System.out.println("Scoreboard: " + match.getHomeTeam() + " "
                    + match.getHomeGoals() + "-" + match.getAwayGoals() + " "
                    + match.getAwayTeam()
                );
        }
    }
}

class GoalCommentary implements Observer { // 1.4
    @Override
    public void update(Subject subject) {
        if (subject instanceof FootballMatch match) {
            System.out.println("Commentary: Goal for " + match.getLastScorer() + "!");
        }
    }
}