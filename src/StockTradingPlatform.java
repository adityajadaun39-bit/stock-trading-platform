import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ==========================================
// 1. Transaction Models (Polymorphism & Abstraction)
// ==========================================

enum TransactionType {
    BUY, SELL
}

abstract class Transaction {
    private final String transactionId;
    private final LocalDateTime timestamp;
    private final TransactionType type;
    private final String stockSymbol;
    private final int quantity;
    private final double price;

    public Transaction(TransactionType type, String stockSymbol, int quantity, double price) {
        this.transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.timestamp = LocalDateTime.now();
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public TransactionType getType() {
        return type;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotalAmount() {
        return quantity * price;
    }

    public abstract String getSummary();
}

class BuyTransaction extends Transaction {
    public BuyTransaction(String stockSymbol, int quantity, double price) {
        super(TransactionType.BUY, stockSymbol, quantity, price);
    }

    @Override
    public String getSummary() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] BUY  | ID: %s | Symbol: %-6s | Qty: %-4d | Price: $%-7.2f | Total: $%.2f",
                getTimestamp().format(formatter), getTransactionId(), getStockSymbol(), getQuantity(), getPrice(), getTotalAmount());
    }
}

class SellTransaction extends Transaction {
    public SellTransaction(String stockSymbol, int quantity, double price) {
        super(TransactionType.SELL, stockSymbol, quantity, price);
    }

    @Override
    public String getSummary() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] SELL | ID: %s | Symbol: %-6s | Qty: %-4d | Price: $%-7.2f | Total: $%.2f",
                getTimestamp().format(formatter), getTransactionId(), getStockSymbol(), getQuantity(), getPrice(), getTotalAmount());
    }
}

// ==========================================
// 2. Stock and Market Models (Encapsulation)
// ==========================================

class Stock {
    private final String symbol;
    private final String name;
    private double price;

    public Stock(String symbol, String name, double initialPrice) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.price = initialPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0.01) {
            this.price = 0.01; // Restrict price to a minimum of 1 cent
        } else {
            this.price = price;
        }
    }
}

class Market {
    private final Map<String, Stock> stocks;
    private final Random random;

    public Market() {
        this.stocks = new LinkedHashMap<>();
        this.random = new Random();
        initializeMarket();
    }

    private void initializeMarket() {
        stocks.put("AAPL", new Stock("AAPL", "Apple Inc.", 175.50));
        stocks.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 420.25));
        stocks.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.", 150.80));
        stocks.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 178.40));
        stocks.put("TSLA", new Stock("TSLA", "Tesla Inc.", 171.05));
        stocks.put("NVDA", new Stock("NVDA", "NVIDIA Corp.", 875.12));
        stocks.put("NFLX", new Stock("NFLX", "Netflix Inc.", 610.50));
    }

    public Collection<Stock> getStocks() {
        return stocks.values();
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }

    public void simulateMarketMovement() {
        // Fluctuates prices randomly between -2.5% and +2.5%
        for (Stock stock : stocks.values()) {
            double changePercent = (random.nextDouble() * 5.0 - 2.5) / 100.0;
            double oldPrice = stock.getPrice();
            stock.setPrice(oldPrice * (1.0 + changePercent));
        }
    }
}

// ==========================================
// 3. User and Portfolio Models
// ==========================================

class Portfolio {
    private double cashBalance;
    private final Map<String, Integer> holdings; // Stock Symbol -> Quantity

    public Portfolio(double initialBalance) {
        this.cashBalance = initialBalance;
        this.holdings = new HashMap<>();
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public int getSharesOwned(String symbol) {
        return holdings.getOrDefault(symbol.toUpperCase(), 0);
    }

    public boolean buyStock(String symbol, int quantity, double pricePerShare) {
        double totalCost = quantity * pricePerShare;
        if (totalCost > cashBalance) {
            return false; // Insufficient cash
        }
        cashBalance -= totalCost;
        String normalizedSymbol = symbol.toUpperCase();
        holdings.put(normalizedSymbol, holdings.getOrDefault(normalizedSymbol, 0) + quantity);
        return true;
    }

    public boolean sellStock(String symbol, int quantity, double pricePerShare) {
        String normalizedSymbol = symbol.toUpperCase();
        int currentShares = holdings.getOrDefault(normalizedSymbol, 0);
        if (currentShares < quantity) {
            return false; // Insufficient shares
        }

        cashBalance += (quantity * pricePerShare);
        int remainingShares = currentShares - quantity;
        if (remainingShares == 0) {
            holdings.remove(normalizedSymbol);
        } else {
            holdings.put(normalizedSymbol, remainingShares);
        }
        return true;
    }

    public double getPortfolioValue(Market market) {
        double holdingsValue = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock s = market.getStock(entry.getKey());
            if (s != null) {
                holdingsValue += entry.getValue() * s.getPrice();
            }
        }
        return holdingsValue;
    }
}

class User {
    private final String username;
    private final Portfolio portfolio;
    private final List<Transaction> transactionHistory;

    public User(String username, double initialBalance) {
        this.username = username;
        this.portfolio = new Portfolio(initialBalance);
        this.transactionHistory = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public void addTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }
}

// ==========================================
// 4. Main Controller & CLI Application
// ==========================================

public class StockTradingPlatform {
    private static final double STARTING_CASH = 10000.00;
    private final Market market;
    private final Map<String, User> users;
    private User currentUser;
    private final Scanner scanner;

    public StockTradingPlatform() {
        this.market = new Market();
        this.users = new HashMap<>();
        this.scanner = new Scanner(System.in);
        
        // Add a default user to make startup quick
        User defaultUser = new User("Trader1", STARTING_CASH);
        users.put(defaultUser.getUsername().toLowerCase(), defaultUser);
        currentUser = defaultUser;
    }

    public static void main(String[] args) {
        StockTradingPlatform app = new StockTradingPlatform();
        app.run();
    }

    public void run() {
        System.out.println("=================================================");
        System.out.println("   WELCOME TO THE SIMULATED STOCK TRADING SYSTEM ");
        System.out.println("=================================================");
        System.out.println("Initialized market with 7 major stocks.");
        System.out.println("Default user 'Trader1' created with $" + String.format("%.2f", STARTING_CASH) + " cash.");
        
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            System.out.println();
            
            switch (choice) {
                case "1":
                    viewMarketData();
                    break;
                case "2":
                    executeBuyOrder();
                    break;
                case "3":
                    executeSellOrder();
                    break;
                case "4":
                    viewPortfolio();
                    break;
                case "5":
                    viewTransactionHistory();
                    break;
                case "6":
                    switchOrRegisterUser();
                    break;
                case "7":
                    System.out.println("Thank you for using the Stock Trading System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please enter a number from 1 to 7.");
            }
            if (running) {
                // Fluctuate the market prices on menu loops to simulate progression of time
                market.simulateMarketMovement();
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("-------------------------------------------------");
        System.out.printf(" ACTIVE USER: %s | Cash Balance: $%.2f%n", 
                currentUser.getUsername(), currentUser.getPortfolio().getCashBalance());
        System.out.println("-------------------------------------------------");
        System.out.println("1. View Market Data (Real-time Prices)");
        System.out.println("2. Buy Stock");
        System.out.println("3. Sell Stock");
        System.out.println("4. View Portfolio & Net Worth");
        System.out.println("5. View Transaction History");
        System.out.println("6. Switch or Register User");
        System.out.println("7. Exit Application");
        System.out.print("Select an option (1-7): ");
    }

    private void viewMarketData() {
        System.out.println("================== MARKET PRICES ==================");
        System.out.printf("%-10s | %-20s | %-12s%n", "Symbol", "Company Name", "Current Price");
        System.out.println("---------------------------------------------------");
        for (Stock stock : market.getStocks()) {
            System.out.printf("%-10s | %-20s | $%-12.2f%n", 
                    stock.getSymbol(), stock.getName(), stock.getPrice());
        }
        System.out.println("===================================================");
    }

    private void executeBuyOrder() {
        System.out.println("================ BUY STOCK ORDER ==================");
        System.out.print("Enter Stock Symbol to Buy: ");
        String symbol = scanner.nextLine().trim().toUpperCase();
        Stock stock = market.getStock(symbol);

        if (stock == null) {
            System.out.println("Error: Stock symbol '" + symbol + "' not found in the market.");
            return;
        }

        System.out.printf("Current Price of %s: $%.2f%n", stock.getSymbol(), stock.getPrice());
        System.out.printf("Your Available Cash: $%.2f%n", currentUser.getPortfolio().getCashBalance());
        System.out.print("Enter Quantity to Buy: ");
        
        int quantity;
        try {
            quantity = Integer.parseInt(scanner.nextLine().trim());
            if (quantity <= 0) {
                System.out.println("Error: Quantity must be a positive integer.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format for quantity.");
            return;
        }

        double totalCost = quantity * stock.getPrice();
        System.out.printf("Total Cost: $%.2f%n", totalCost);
        System.out.print("Confirm purchase? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {
            boolean success = currentUser.getPortfolio().buyStock(symbol, quantity, stock.getPrice());
            if (success) {
                Transaction txn = new BuyTransaction(symbol, quantity, stock.getPrice());
                currentUser.addTransaction(txn);
                System.out.println("Success: Bought " + quantity + " shares of " + symbol + "!");
            } else {
                System.out.println("Failure: Insufficient funds to complete this transaction.");
            }
        } else {
            System.out.println("Order cancelled.");
        }
    }

    private void executeSellOrder() {
        System.out.println("================ SELL STOCK ORDER =================");
        System.out.print("Enter Stock Symbol to Sell: ");
        String symbol = scanner.nextLine().trim().toUpperCase();
        Stock stock = market.getStock(symbol);

        if (stock == null) {
            System.out.println("Error: Stock symbol '" + symbol + "' not found in the market.");
            return;
        }

        int sharesOwned = currentUser.getPortfolio().getSharesOwned(symbol);
        if (sharesOwned == 0) {
            System.out.println("Error: You do not own any shares of " + symbol + ".");
            return;
        }

        System.out.printf("Current Price of %s: $%.2f%n", stock.getSymbol(), stock.getPrice());
        System.out.printf("Shares Owned: %d%n", sharesOwned);
        System.out.print("Enter Quantity to Sell: ");

        int quantity;
        try {
            quantity = Integer.parseInt(scanner.nextLine().trim());
            if (quantity <= 0) {
                System.out.println("Error: Quantity must be a positive integer.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format for quantity.");
            return;
        }

        if (quantity > sharesOwned) {
            System.out.println("Error: You cannot sell more shares than you own (" + sharesOwned + " owned).");
            return;
        }

        double totalEarnings = quantity * stock.getPrice();
        System.out.printf("Estimated Earnings: $%.2f%n", totalEarnings);
        System.out.print("Confirm sale? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {
            boolean success = currentUser.getPortfolio().sellStock(symbol, quantity, stock.getPrice());
            if (success) {
                Transaction txn = new SellTransaction(symbol, quantity, stock.getPrice());
                currentUser.addTransaction(txn);
                System.out.println("Success: Sold " + quantity + " shares of " + symbol + "!");
            } else {
                System.out.println("Failure: Unable to execute sell order.");
            }
        } else {
            System.out.println("Order cancelled.");
        }
    }

    private void viewPortfolio() {
        Portfolio portfolio = currentUser.getPortfolio();
        double holdingsValue = portfolio.getPortfolioValue(market);
        double netWorth = portfolio.getCashBalance() + holdingsValue;

        System.out.println("=================== USER PORTFOLIO ===================");
        System.out.printf("User: %s%n", currentUser.getUsername());
        System.out.printf("Cash Balance:   $%.2f%n", portfolio.getCashBalance());
        System.out.printf("Holdings Value: $%.2f%n", holdingsValue);
        System.out.printf("Total Net Worth:$%.2f%n", netWorth);
        System.out.println("------------------------- HOLDINGS -------------------------");
        
        Map<String, Integer> holdings = portfolio.getHoldings();
        if (holdings.isEmpty()) {
            System.out.println(" (No active stock holdings) ");
        } else {
            System.out.printf("%-10s | %-12s | %-15s | %-15s%n", "Symbol", "Shares Owned", "Current Price", "Market Value");
            System.out.println("------------------------------------------------------------");
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                String symbol = entry.getKey();
                int shares = entry.getValue();
                Stock stock = market.getStock(symbol);
                double currentPrice = (stock != null) ? stock.getPrice() : 0.0;
                double val = shares * currentPrice;
                System.out.printf("%-10s | %-12d | $%-14.2f | $%-14.2f%n", symbol, shares, currentPrice, val);
            }
        }
        System.out.println("=============================================================");
    }

    private void viewTransactionHistory() {
        System.out.println("================== TRANSACTION HISTORY ==================");
        List<Transaction> transactions = currentUser.getTransactionHistory();
        if (transactions.isEmpty()) {
            System.out.println("No transactions found for user: " + currentUser.getUsername());
        } else {
            for (Transaction txn : transactions) {
                System.out.println(txn.getSummary());
            }
        }
        System.out.println("=========================================================");
    }

    private void switchOrRegisterUser() {
        System.out.println("================ SWITCH OR REGISTER USER ================");
        System.out.print("Enter username to login or create: ");
        String nameInput = scanner.nextLine().trim();
        
        if (nameInput.isEmpty()) {
            System.out.println("Error: Username cannot be empty.");
            return;
        }

        String key = nameInput.toLowerCase();
        if (users.containsKey(key)) {
            currentUser = users.get(key);
            System.out.println("Switched to existing user: " + currentUser.getUsername());
        } else {
            User newUser = new User(nameInput, STARTING_CASH);
            users.put(key, newUser);
            currentUser = newUser;
            System.out.println("Created and switched to new user: " + currentUser.getUsername());
        }
    }
}
