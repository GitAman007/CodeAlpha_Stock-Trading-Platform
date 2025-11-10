import java.io.*;
import java.util.*;

// Represents a Stock with symbol, name, and price
class Stock {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    // Randomly update stock price
    public void updatePrice() {
        double changePercent = (Math.random() - 0.5) * 0.1; // +/-5%
        price += price * changePercent;
        if (price < 1) price = 1; // Prevent negative or zero price
    }

    @Override
    public String toString() {
        return String.format("%s (%s): $%.2f", name, symbol, price);
    }
}

// Represents a user's portfolio and manages cash and holdings
class Portfolio {
    private double cashBalance;
    private Map<String, Integer> holdings;

    public Portfolio(double startingBalance) {
        this.cashBalance = startingBalance;
        this.holdings = new HashMap<>();
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public void buyStock(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (cost > cashBalance) {
            System.out.println("❌ Not enough balance to buy " + quantity + " shares of " + stock.getSymbol());
            return;
        }
        cashBalance -= cost;
        holdings.put(stock.getSymbol(), holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
        System.out.println("✅ Bought " + quantity + " shares of " + stock.getSymbol());
    }

    public void sellStock(Stock stock, int quantity) {
        if (!holdings.containsKey(stock.getSymbol()) || holdings.get(stock.getSymbol()) < quantity) {
            System.out.println("❌ Not enough shares to sell.");
            return;
        }
        double revenue = stock.getPrice() * quantity;
        holdings.put(stock.getSymbol(), holdings.get(stock.getSymbol()) - quantity);
        if (holdings.get(stock.getSymbol()) == 0) {
            holdings.remove(stock.getSymbol());
        }
        cashBalance += revenue;
        System.out.println("✅ Sold " + quantity + " shares of " + stock.getSymbol());
    }

    public double getTotalValue(Map<String, Stock> market) {
        double total = cashBalance;
        for (String symbol : holdings.keySet()) {
            Stock stock = market.get(symbol);
            if (stock != null)
                total += stock.getPrice() * holdings.get(symbol);
        }
        return total;
    }

    public void displayPortfolio(Map<String, Stock> market) {
        System.out.println("\n📊 --- Portfolio Summary ---");
        System.out.printf("💵 Cash Balance: $%.2f%n", cashBalance);
        System.out.println("📈 Holdings:");
        if (holdings.isEmpty()) {
            System.out.println("  (No stocks owned)");
        } else {
            for (String symbol : holdings.keySet()) {
                Stock stock = market.get(symbol);
                System.out.printf("  %s: %d shares @ $%.2f%n", symbol, holdings.get(symbol), stock.getPrice());
            }
        }
        System.out.printf("💰 Total Portfolio Value: $%.2f%n", getTotalValue(market));
    }

    // --- File I/O ---
    public void saveToFile(String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println(cashBalance);
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                pw.println(entry.getKey() + "," + entry.getValue());
            }
            System.out.println("💾 Portfolio saved successfully!");
        } catch (IOException e) {
            System.out.println("❌ Error saving portfolio: " + e.getMessage());
        }
    }

    public void loadFromFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            holdings.clear();
            cashBalance = Double.parseDouble(br.readLine());
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                holdings.put(parts[0], Integer.parseInt(parts[1]));
            }
            System.out.println("📂 Portfolio loaded successfully!");
        } catch (IOException e) {
            System.out.println("⚠️ No saved portfolio found. Starting fresh.");
        }
    }
}

// Represents a user
class User {
    private String username;
    private Portfolio portfolio;

    public User(String username) {
        this.username = username;
        this.portfolio = new Portfolio(10000.0); // Starting balance
    }

    public String getUsername() { return username; }
    public Portfolio getPortfolio() { return portfolio; }
}

// Main trading platform
public class TradingPlatform {
    private static Map<String, Stock> market = new HashMap<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Initialize some sample stocks
        market.put("AAPL", new Stock("AAPL", "Apple Inc.", 170.0));
        market.put("GOOG", new Stock("GOOG", "Alphabet Inc.", 135.0));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.", 250.0));
        market.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 140.0));

        System.out.print("Enter your username: ");
        String username = scanner.nextLine();
        User user = new User(username);

        user.getPortfolio().loadFromFile(username + "_portfolio.txt");

        int choice;
        do {
            System.out.println("\n=== Stock Trading Platform ===");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Save & Exit");
            System.out.print("Choose an option: ");
            choice = scanner.nextInt();

            switch (choice) {
                case 1 -> viewMarket();
                case 2 -> buyStock(user);
                case 3 -> sellStock(user);
                case 4 -> user.getPortfolio().displayPortfolio(market);
                case 5 -> {
                    user.getPortfolio().saveToFile(username + "_portfolio.txt");
                    System.out.println("👋 Goodbye!");
                }
                default -> System.out.println("❌ Invalid choice!");
            }

            // Simulate price change after each operation
            updateMarketPrices();

        } while (choice != 5);
    }

    private static void viewMarket() {
        System.out.println("\n📊 --- Market Data ---");
        for (Stock stock : market.values()) {
            System.out.println(stock);
        }
    }

    private static void buyStock(User user) {
        System.out.print("Enter stock symbol to buy: ");
        String symbol = scanner.next().toUpperCase();
        Stock stock = market.get(symbol);
        if (stock == null) {
            System.out.println("❌ Stock not found!");
            return;
        }
        System.out.print("Enter quantity: ");
        int qty = scanner.nextInt();
        user.getPortfolio().buyStock(stock, qty);
    }

    private static void sellStock(User user) {
        System.out.print("Enter stock symbol to sell: ");
        String symbol = scanner.next().toUpperCase();
        Stock stock = market.get(symbol);
        if (stock == null) {
            System.out.println("❌ Stock not found!");
            return;
        }
        System.out.print("Enter quantity: ");
        int qty = scanner.nextInt();
        user.getPortfolio().sellStock(stock, qty);
    }

    private static void updateMarketPrices() {
        for (Stock stock : market.values()) {
            stock.updatePrice();
        }
    }
}
