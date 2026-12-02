class ItemUnavailableException extends RuntimeException {
    public ItemUnavailableException(String item) {
        super(item + " is not on the menu.");
    }
}

final class Menu {
    private Menu() {
    }

    public static int price(String item) {
        if (item == null) {
            throw new ItemUnavailableException("null");
        }

        switch (item) {
            case "Pizza":
                return 300;
            case "Pasta":
                return 250;
            case "Soup":
                return 150;
            default:
                throw new ItemUnavailableException(item);
        }
    }
}

final class DaySales {
    private int billCount;
    private int total;

    public synchronized int issueBill(int amount) {
        billCount++;
        total += amount;
        return billCount;
    }

    public synchronized int getBillCount() {
        return billCount;
    }

    public synchronized int getTotal() {
        return total;
    }
}

abstract class Counter implements Runnable {
    private final String name;
    private final String[] items;
    private final DaySales daySales;
    private int bills;
    private int rejected;
    private int amount;

    protected Counter(String name, String[] items, DaySales daySales) {
        this.name = name;
        this.items = items;
        this.daySales = daySales;
    }

    protected abstract int extraCharge();

    @Override
    public void run() {
        for (String item : items) {
            final int price;
            try {
                price = Menu.price(item) + extraCharge();
            } catch (ItemUnavailableException e) {
                rejected++;
                System.out.println(name + " rejected: " + e.getMessage());
                continue;
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            int billNumber = daySales.issueBill(price);
            bills++;
            amount += price;
            System.out.println(String.format("B%02d", billNumber) + " " + name
                    + " " + item + " Rs. " + price);
        }
    }

    public String getName() {
        return name;
    }

    public int getBills() {
        return bills;
    }

    public int getRejected() {
        return rejected;
    }

    public int getAmount() {
        return amount;
    }
}

final class DineInCounter extends Counter {
    public DineInCounter(String[] items, DaySales daySales) {
        super("Dine-in", items, daySales);
    }

    @Override
    protected int extraCharge() {
        return 20;
    }
}

final class OnlineCounter extends Counter {
    public OnlineCounter(String[] items, DaySales daySales) {
        super("Online", items, daySales);
    }

    @Override
    protected int extraCharge() {
        return 40;
    }
}

class Main {
    public static void main(String[] args) throws InterruptedException {
        DaySales daySales = new DaySales();
        Counter[] counters = {
                new DineInCounter(
                        new String[] {"Pizza", "Soup", "Sushi", "Pasta"}, daySales),
                new OnlineCounter(
                        new String[] {"Soup", "Pasta", "Burger", "Pizza"}, daySales)
        };
        Thread[] threads = new Thread[counters.length];

        for (int i = 0; i < counters.length; i++) {
            threads[i] = new Thread(counters[i], counters[i].getName());
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        int totalRejected = 0;
        for (Counter counter : counters) {
            System.out.println(counter.getName() + ": bills=" + counter.getBills()
                    + ", rejected=" + counter.getRejected()
                    + ", amount=Rs. " + counter.getAmount());
            totalRejected += counter.getRejected();
        }
        System.out.println("--------------------------------------------------------------");
        System.out.println("----------------------day summary-----------------------------");
        System.out.println("--------------------------------------------------------------");
        System.out.println("Total bills: " + daySales.getBillCount());
        System.out.println("Total rejected: " + totalRejected);
        System.out.println("Day total: Rs. " + daySales.getTotal());
    }
}

