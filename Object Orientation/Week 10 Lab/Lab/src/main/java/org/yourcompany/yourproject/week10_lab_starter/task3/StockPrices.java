package org.yourcompany.yourproject.week10_lab_starter.task3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Task 3: the push model. The subject sends the data to every observer. */
public class StockPrices {

    public static void main(String[] args) {
        StockExchange exchange = new StockExchange();

        // 3.4
       
        exchange.attach(new PriceBoard());
        exchange.attach(new PriceAlert("TSLA", 200.0));

        exchange.setPrice("AAPL", 190.0);
        exchange.setPrice("TSLA", 210.0);
        exchange.setPrice("AAPL", 195.5);
        exchange.setPrice("TSLA", 195.0);
        exchange.setPrice("TSLA", 190.0);
    }
}

// ---------------------------------------------------------------------
// Given: the data that is pushed, and the push observer contract
// ---------------------------------------------------------------------
/** An immutable snapshot of one price change. */
record PriceUpdate(String symbol, double oldPrice, double newPrice) { }

interface PriceObserver {
    void update(PriceUpdate update);
}

// ---------------------------------------------------------------------
// The subject
// ---------------------------------------------------------------------
class StockExchange {

    private final List<PriceObserver> observers = new ArrayList<>();
    private final Map<String, Double> prices = new HashMap<>();

    public void attach(PriceObserver observer) {
        Objects.requireNonNull(observer, "observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public boolean detach(PriceObserver observer) {
        return observers.remove(observer);
    }

    public void setPrice(String symbol, double newPrice) {
        // 3.1
        double oldPrice = prices.getOrDefault(symbol, newPrice);
        prices.put(symbol, newPrice);

        PriceUpdate update = new PriceUpdate(symbol, oldPrice, newPrice);
        for (PriceObserver observer : new ArrayList<>(observers)) {
            observer.update(update);
        }
    }
}

// ---------------------------------------------------------------------
// 3.2
// ---------------------------------------------------------------------

class PriceBoard implements PriceObserver {

    @Override
    public void update(PriceUpdate update) {
        System.out.printf("Board: %s now %.2f (%+.2f)%n",
                update.symbol(), update.newPrice(), update.newPrice() - update.oldPrice());
    }
}

// ---------------------------------------------------------------------
// 3.3
// ---------------------------------------------------------------------

class PriceAlert implements PriceObserver {

    private final String symbol;
    private final double limit;

    PriceAlert(String symbol, double limit) {
        this.symbol = symbol;
        this.limit = limit;
    }

    @Override
    public void update(PriceUpdate update) {
        if (update.symbol().equals(symbol)
                && update.oldPrice() >= limit
                && update.newPrice() < limit) {
            System.out.printf("ALERT: %s fell below %.2f, now %.2f%n", update.symbol(), limit, update.newPrice());
        }
    }
}