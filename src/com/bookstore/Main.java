package com.bookstore;

import com.bookstore.auth.AuthService;
import com.bookstore.exception.AuthenticationException;
import com.bookstore.model.*;
import com.bookstore.repository.*;
import com.bookstore.service.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    static final String RESET  = "\u001B[0m";
    static final String BOLD   = "\u001B[1m";
    static final String RED    = "\u001B[31m";
    static final String GREEN  = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";
    static final String CYAN   = "\u001B[36m";
    static final String PURPLE = "\u001B[35m";
    static final String BLUE   = "\u001B[34m";

    static Scanner      scanner;
    static AuthService  authService;
    static BookService  bookService;
    static UserService  userService;
    static OrderService orderService;

    public static void main(String[] args) {

        scanner = new Scanner(System.in);

        BookRepository  bookRepo  = new BookRepository();
        UserRepository  userRepo  = new UserRepository();
        OrderRepository orderRepo = new OrderRepository();

        authService  = new AuthService(userRepo);
        bookService  = new BookService(bookRepo, authService);
        userService  = new UserService(userRepo, authService);
        orderService = new OrderService(orderRepo, bookRepo, authService);

        // Seed Admin
        User admin = new User("USR-ADMIN", "Admin", "admin@bookstore.com",
                AuthService.hashPassword("admin123"), User.Role.ADMIN);
        userRepo.save(admin);

        // Seed Books
        authService.login("admin@bookstore.com", "admin123");
        bookService.addBook("Clean Code",               "Robert C. Martin", "Technology", 39.99, 20, "978-0132350884");
        bookService.addBook("The Pragmatic Programmer", "Andy Hunt",        "Technology", 44.99, 15, "978-0135957059");
        bookService.addBook("Dune",                     "Frank Herbert",    "Sci-Fi",     29.99, 10, "978-0441013593");
        bookService.addBook("1984",                     "George Orwell",    "Fiction",    19.99,  8, "978-0451524935");
        bookService.addBook("Atomic Habits",            "James Clear",      "Self-Help",  24.99, 25, "978-0735211292");
        bookService.addBook("Harry Potter",             "J.K. Rowling",     "Fantasy",    34.99, 12, "978-0439708180");
        bookService.addBook("The Alchemist",            "Paulo Coelho",     "Fiction",    22.99, 18, "978-0062315007");
        authService.logout();

        // Main Loop
        while (true) {
            if (!authService.isLoggedIn()) guestMenu();
            else if (authService.getCurrentUser().isAdmin()) adminMenu();
            else customerMenu();
        }
    }

    // ═══════════════════════════════════════════
    //  HEADER
    // ═══════════════════════════════════════════
    static void header(String title) {
        System.out.println("\n" + CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║       📚  ONLINE BOOKSTORE MANAGEMENT SYSTEM        ║");
        System.out.println("  ╠══════════════════════════════════════════════════════╣");
        System.out.printf ("  ║   %-52s║%n", "  " + title);
        System.out.println("  ╚══════════════════════════════════════════════════════╝" + RESET);
    }

    // ═══════════════════════════════════════════
    //  BOOK DISPLAY - PROPERLY
    // ═══════════════════════════════════════════
    static void displayBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println(RED + "\n  Koi book available nahi hai!" + RESET);
            return;
        }

        System.out.println("\n" + CYAN + BOLD);
        System.out.println("  ┌────┬──────────────────────────────┬──────────────────────┬────────────┬──────────┬───────────┐");
        System.out.println("  │ #  │ Book Title                   │ Author               │ Genre      │ Price    │ Stock     │");
        System.out.println("  ├────┼──────────────────────────────┼──────────────────────┼────────────┼──────────┼───────────┤" + RESET);

        int i = 1;
        for (Book b : books) {
            String stockColor = b.getQuantity() < 5 ? RED : GREEN;
            System.out.printf(
                    CYAN + "  │" + RESET +
                            YELLOW + BOLD + " %-2d " + RESET +
                            CYAN + "│" + RESET +
                            " %-29s" +
                            CYAN + "│" + RESET +
                            " %-21s" +
                            CYAN + "│" + RESET +
                            " %-11s" +
                            CYAN + "│" + RESET +
                            GREEN + BOLD + " $%-8.2f" + RESET +
                            CYAN + "│" + RESET +
                            stockColor + BOLD + "  %-8d " + RESET +
                            CYAN + "│" + RESET + "%n",
                    i++,
                    truncate(b.getTitle(), 28),
                    truncate(b.getAuthor(), 20),
                    truncate(b.getGenre(), 10),
                    b.getPrice(),
                    b.getQuantity()
            );
        }

        System.out.println(CYAN + "  └────┴──────────────────────────────┴──────────────────────┴────────────┴──────────┴───────────┘" + RESET);
    }

    // ═══════════════════════════════════════════
    //  GUEST MENU
    // ═══════════════════════════════════════════
    static void guestMenu() {
        header("Welcome! Please login or register");
        System.out.println(PURPLE + BOLD);
        System.out.println("  ┌─────────────────────────────┐");
        System.out.println("  │        MAIN MENU            │");
        System.out.println("  ├─────────────────────────────┤");
        System.out.println("  │  [1]  Login                 │");
        System.out.println("  │  [2]  Register              │");
        System.out.println("  │  [3]  Browse Books          │");
        System.out.println("  │  [4]  Exit                  │");
        System.out.println("  └─────────────────────────────┘" + RESET);
        System.out.print("  " + YELLOW + BOLD + "➤  Choice: " + RESET);

        switch (scanner.nextLine().trim()) {
            case "1" -> doLogin();
            case "2" -> doRegister();
            case "3" -> { header("📚 All Available Books"); displayBooks(bookService.getAllBooks()); pause(); }
            case "4" -> { System.out.println(GREEN + "\n  Khuda Hafiz! 👋" + RESET); System.exit(0); }
            default  -> System.out.println(RED + "\n  ✘ Galat choice!" + RESET);
        }
    }

    // ═══════════════════════════════════════════
    //  CUSTOMER MENU
    // ═══════════════════════════════════════════
    static void customerMenu() {
        String name = authService.getCurrentUser().getName();
        header("👤 Welcome, " + name + "!");
        System.out.println(PURPLE + BOLD);
        System.out.println("  ┌─────────────────────────────┐");
        System.out.println("  │       CUSTOMER MENU         │");
        System.out.println("  ├─────────────────────────────┤");
        System.out.println("  │  [1]  Browse All Books      │");
        System.out.println("  │  [2]  Search Books          │");
        System.out.println("  │  [3]  Place Order           │");
        System.out.println("  │  [4]  My Orders             │");
        System.out.println("  │  [5]  Cancel Order          │");
        System.out.println("  │  [6]  Logout                │");
        System.out.println("  └─────────────────────────────┘" + RESET);
        System.out.print("  " + YELLOW + BOLD + "➤  Choice: " + RESET);

        switch (scanner.nextLine().trim()) {
            case "1" -> { header("📚 All Books"); displayBooks(bookService.getAllBooks()); pause(); }
            case "2" -> searchBooks();
            case "3" -> placeOrder();
            case "4" -> myOrders();
            case "5" -> cancelOrder();
            case "6" -> authService.logout();
            default  -> System.out.println(RED + "\n  ✘ Galat choice!" + RESET);
        }
    }

    // ═══════════════════════════════════════════
    //  ADMIN MENU
    // ═══════════════════════════════════════════
    static void adminMenu() {
        header("🔑 Admin Panel");
        System.out.println(PURPLE + BOLD);
        System.out.println("  ┌─────────────────────────────┐");
        System.out.println("  │         ADMIN MENU          │");
        System.out.println("  ├─────────────────────────────┤");
        System.out.println("  │  [1]  View All Books        │");
        System.out.println("  │  [2]  Add New Book          │");
        System.out.println("  │  [3]  Restock Book          │");
        System.out.println("  │  [4]  Remove Book           │");
        System.out.println("  │  [5]  View All Orders       │");
        System.out.println("  │  [6]  Update Order Status   │");
        System.out.println("  │  [7]  Inventory Report      │");
        System.out.println("  │  [8]  Sales Report          │");
        System.out.println("  │  [9]  User Report           │");
        System.out.println("  │  [10] Logout                │");
        System.out.println("  └─────────────────────────────┘" + RESET);
        System.out.print("  " + YELLOW + BOLD + "➤  Choice: " + RESET);

        switch (scanner.nextLine().trim()) {
            case "1"  -> { header("📚 All Books"); displayBooks(bookService.getAllBooks()); pause(); }
            case "2"  -> adminAddBook();
            case "3"  -> adminRestock();
            case "4"  -> adminRemoveBook();
            case "5"  -> viewAllOrders();
            case "6"  -> adminUpdateOrderStatus();
            case "7"  -> bookService.printInventoryReport();
            case "8"  -> orderService.printSalesReport();
            case "9"  -> userService.printUserReport();
            case "10" -> authService.logout();
            default   -> System.out.println(RED + "\n  ✘ Galat choice!" + RESET);
        }
    }

    // ═══════════════════════════════════════════
    //  LOGIN / REGISTER
    // ═══════════════════════════════════════════
    static void doLogin() {
        header("🔐 Login");
        System.out.print("  " + YELLOW + "  Email    : " + RESET); String email = scanner.nextLine().trim();
        System.out.print("  " + YELLOW + "  Password : " + RESET); String pass  = scanner.nextLine().trim();
        try {
            authService.login(email, pass);
            System.out.println(GREEN + BOLD + "\n  ✔ Login successful! Welcome back." + RESET);
        } catch (AuthenticationException e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
            pause();
        }
    }

    static void doRegister() {
        header("📝 Register");
        System.out.print("  " + YELLOW + "  Name     : " + RESET); String name  = scanner.nextLine().trim();
        System.out.print("  " + YELLOW + "  Email    : " + RESET); String email = scanner.nextLine().trim();
        System.out.print("  " + YELLOW + "  Password : " + RESET); String pass  = scanner.nextLine().trim();
        try {
            userService.register(name, email, pass);
            System.out.println(GREEN + BOLD + "\n  ✔ Registration successful! Ab login karein." + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
        }
        pause();
    }

    // ═══════════════════════════════════════════
    //  SEARCH
    // ═══════════════════════════════════════════
    static void searchBooks() {
        header("🔍 Search Books");
        System.out.println(PURPLE + "  [1] Title se search   [2] Author se search   [3] Genre se search" + RESET);
        System.out.print("  " + YELLOW + "  Choice: " + RESET);
        String ch = scanner.nextLine().trim();
        System.out.print("  " + YELLOW + "  Keyword: " + RESET);
        String kw = scanner.nextLine().trim();

        List<Book> results = switch (ch) {
            case "1" -> bookService.searchByTitle(kw);
            case "2" -> bookService.searchByAuthor(kw);
            case "3" -> bookService.getByGenre(kw);
            default  -> bookService.getAllBooks();
        };

        displayBooks(results);
        pause();
    }

    // ═══════════════════════════════════════════
    //  PLACE ORDER
    // ═══════════════════════════════════════════
    static void placeOrder() {
        header("🛒 Place Order");

        List<Book> books = bookService.getAllBooks();
        displayBooks(books);

        System.out.println("\n  " + CYAN + "Books ko number se select karein (upar # column dekhein)" + RESET);

        Map<String, Integer> cart = new LinkedHashMap<>();

        while (true) {
            System.out.print("  " + YELLOW + "  Book # (ya 0 = done): " + RESET);
            String input = scanner.nextLine().trim();
            if (input.equals("0")) break;

            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx < 0 || idx >= books.size()) {
                    System.out.println(RED + "  ✘ Galat number!" + RESET);
                    continue;
                }
                Book selected = books.get(idx);
                System.out.println("  " + GREEN + "  Selected: " + BOLD + selected.getTitle() +
                        " ($" + selected.getPrice() + ")" + RESET);
                System.out.print("  " + YELLOW + "  Quantity : " + RESET);
                int qty = Integer.parseInt(scanner.nextLine().trim());

                if (qty <= 0) { System.out.println(RED + "  ✘ Quantity positive honi chahiye!" + RESET); continue; }
                if (qty > selected.getQuantity()) {
                    System.out.println(RED + "  ✘ Itna stock nahi! Available: " + selected.getQuantity() + RESET);
                    continue;
                }

                cart.put(selected.getBookId(), qty);
                System.out.println(GREEN + "  ✔ Cart mein add: " + selected.getTitle() + " x" + qty + RESET);

            } catch (NumberFormatException e) {
                System.out.println(RED + "  ✘ Sirf number darain!" + RESET);
            }
        }

        if (cart.isEmpty()) {
            System.out.println(RED + "\n  ✘ Cart khali hai — order cancel." + RESET);
            pause();
            return;
        }

        // Show cart summary
        System.out.println("\n" + CYAN + BOLD + "  ── ORDER SUMMARY ──────────────────────────" + RESET);
        double total = 0;
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            Book b = bookService.getBookById(entry.getKey());
            double sub = b.getPrice() * entry.getValue();
            total += sub;
            System.out.printf("  " + GREEN + "  %-30s x%-3d  $%.2f%n" + RESET,
                    b.getTitle(), entry.getValue(), sub);
        }
        System.out.println(CYAN + "  ───────────────────────────────────────────");
        System.out.printf( "  " + BOLD + "  TOTAL:                              $%.2f%n" + RESET, total);

        System.out.print("\n  " + YELLOW + BOLD + "  Confirm order? (y/n): " + RESET);
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println(RED + "  ✘ Order cancel kiya gaya." + RESET);
            pause();
            return;
        }

        try {
            orderService.placeOrder(cart);
            System.out.println(GREEN + BOLD + "\n  ✔ Order successfully place ho gaya!" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
        }
        pause();
    }

    // ═══════════════════════════════════════════
    //  MY ORDERS
    // ═══════════════════════════════════════════
    static void myOrders() {
        header("📦 My Orders");
        List<Order> orders = orderService.getMyOrders();
        if (orders.isEmpty()) {
            System.out.println(YELLOW + "\n  Abhi tak koi order nahi kiya." + RESET);
        } else {
            for (Order o : orders) {
                System.out.println("\n  " + CYAN + BOLD +
                        "Order #" + o.getOrderId() + RESET +
                        "  Status: " + statusBadge(o.getStatus().toString()));
                System.out.println("  " + BLUE + "  Customer : " + RESET + o.getCustomer().getName());
                System.out.println("  " + BLUE + "  Date     : " + RESET + o.getOrderDate());
                for (Order.OrderItem item : o.getItems()) {
                    System.out.printf("  " + GREEN + "    %-30s x%-3d  $%.2f%n" + RESET,
                            item.getBook().getTitle(), item.getQuantity(), item.getSubtotal());
                }
                System.out.printf("  " + BOLD + CYAN + "  Total    : $%.2f%n" + RESET, o.getTotalAmount());
                System.out.println("  " + BLUE + "  ─────────────────────────────────────────" + RESET);
            }
        }
        pause();
    }

    // ═══════════════════════════════════════════
    //  CANCEL ORDER
    // ═══════════════════════════════════════════
    static void cancelOrder() {
        header("❌ Cancel Order");
        myOrders();
        System.out.print("  " + YELLOW + "  Order ID darain: " + RESET);
        String orderId = scanner.nextLine().trim();
        try {
            boolean cancelled = orderService.cancelOrder(orderId);
            if (cancelled) System.out.println(GREEN + BOLD + "\n  ✔ Order cancel ho gaya!" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
        }
        pause();
    }

    // ═══════════════════════════════════════════
    //  VIEW ALL ORDERS (ADMIN)
    // ═══════════════════════════════════════════
    static void viewAllOrders() {
        header("📋 All Orders");
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println(YELLOW + "\n  Koi order nahi hai abhi tak." + RESET);
        } else {
            for (Order o : orders) {
                System.out.println("\n  " + CYAN + BOLD +
                        "Order #" + o.getOrderId() + RESET +
                        "  Status: " + statusBadge(o.getStatus().toString()));
                System.out.println("  " + BLUE + "  Customer : " + RESET + o.getCustomer().getName());
                for (Order.OrderItem item : o.getItems()) {
                    System.out.printf("  " + GREEN + "    %-30s x%-3d  $%.2f%n" + RESET,
                            item.getBook().getTitle(), item.getQuantity(), item.getSubtotal());
                }
                System.out.printf("  " + BOLD + "  Total    : $%.2f%n" + RESET, o.getTotalAmount());
            }
        }
        pause();
    }

    // ═══════════════════════════════════════════
    //  ADMIN ACTIONS
    // ═══════════════════════════════════════════
    static void adminAddBook() {
        header("➕ Add New Book");
        try {
            System.out.print("  " + YELLOW + "  Title    : " + RESET); String title  = scanner.nextLine().trim();
            System.out.print("  " + YELLOW + "  Author   : " + RESET); String author = scanner.nextLine().trim();
            System.out.print("  " + YELLOW + "  Genre    : " + RESET); String genre  = scanner.nextLine().trim();
            System.out.print("  " + YELLOW + "  Price    : " + RESET); double price  = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("  " + YELLOW + "  Quantity : " + RESET); int    qty    = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("  " + YELLOW + "  ISBN     : " + RESET); String isbn   = scanner.nextLine().trim();
            bookService.addBook(title, author, genre, price, qty, isbn);
            System.out.println(GREEN + BOLD + "\n  ✔ Book successfully add ho gayi!" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
        }
        pause();
    }

    static void adminRestock() {
        header("📦 Restock Book");
        displayBooks(bookService.getAllBooks());
        System.out.print("  " + YELLOW + "  Book # : " + RESET);
        try {
            List<Book> books = bookService.getAllBooks();
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx < 0 || idx >= books.size()) { System.out.println(RED + "  ✘ Galat number!" + RESET); pause(); return; }
            Book book = books.get(idx);
            System.out.println("  " + GREEN + "  Selected: " + BOLD + book.getTitle() + RESET);
            System.out.print("  " + YELLOW + "  Amount  : " + RESET);
            int amount = Integer.parseInt(scanner.nextLine().trim());
            bookService.restockBook(book.getBookId(), amount);
            System.out.println(GREEN + BOLD + "\n  ✔ Restock successful!" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
        }
        pause();
    }

    static void adminRemoveBook() {
        header("🗑 Remove Book");
        List<Book> books = bookService.getAllBooks();
        displayBooks(books);
        System.out.print("  " + YELLOW + "  Book # : " + RESET);
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx < 0 || idx >= books.size()) { System.out.println(RED + "  ✘ Galat number!" + RESET); pause(); return; }
            Book book = books.get(idx);
            System.out.println("  " + GREEN + "  Selected: " + BOLD + book.getTitle() + RESET);
            System.out.print("  " + YELLOW + BOLD + "  Confirm delete? (y/n): " + RESET);
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                bookService.removeBook(book.getBookId());
                System.out.println(GREEN + BOLD + "\n  ✔ Book remove ho gayi!" + RESET);
            }
        } catch (Exception e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
        }
        pause();
    }

    static void adminUpdateOrderStatus() {
        header("🔄 Update Order Status");
        viewAllOrders();
        System.out.print("  " + YELLOW + "  Order ID : " + RESET);
        String orderId = scanner.nextLine().trim();
        System.out.println("\n  " + CYAN + "  [1] CONFIRMED  [2] SHIPPED  [3] DELIVERED  [4] CANCELLED" + RESET);
        System.out.print("  " + YELLOW + "  Choice   : " + RESET);
        Order.Status status = switch (scanner.nextLine().trim()) {
            case "1" -> Order.Status.CONFIRMED;
            case "2" -> Order.Status.SHIPPED;
            case "3" -> Order.Status.DELIVERED;
            case "4" -> Order.Status.CANCELLED;
            default  -> null;
        };
        if (status == null) { System.out.println(RED + "  ✘ Galat choice!" + RESET); pause(); return; }
        try {
            orderService.updateOrderStatus(orderId.toUpperCase(), status);
            System.out.println(GREEN + BOLD + "\n  ✔ Status update ho gaya!" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n  ✘ " + e.getMessage() + RESET);
        }
        pause();
    }

    // ═══════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════
    static String statusBadge(String status) {
        return switch (status.toUpperCase()) {
            case "CONFIRMED"  -> GREEN  + BOLD + "✔ CONFIRMED"  + RESET;
            case "SHIPPED"    -> CYAN   + BOLD + "🚚 SHIPPED"   + RESET;
            case "DELIVERED"  -> BLUE   + BOLD + "✅ DELIVERED" + RESET;
            case "CANCELLED"  -> RED    + BOLD + "✘ CANCELLED"  + RESET;
            case "PENDING"    -> YELLOW + BOLD + "⏳ PENDING"   + RESET;
            default           -> BOLD   + status + RESET;
        };
    }

    static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 2) + ".." : s;
    }

    static void pause() {
        System.out.print("\n  " + PURPLE + "  Press Enter For Continue:" + RESET);
        scanner.nextLine();
    }
}