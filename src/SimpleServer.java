import com.sun.net.httpserver.*;
import model.*;
import service.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;

public class SimpleServer {
    private static AuthService authService = new AuthService();
    private static BookService bookService = new BookService();
    private static BorrowService borrowService = new BorrowService();
    private static UserService userService = new UserService();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        System.out.println("🚀 Starting Zacarisha Library Server...");
        

        
        // Authentication  
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/signup", new SignupHandler());
        server.createContext("/api/admin-login", new AdminLoginHandler());
        
        // Books
        server.createContext("/api/books", new BooksHandler());
        server.createContext("/api/books/genre", new BooksByGenreHandler());
        server.createContext("/api/books/most-borrowed", new MostBorrowedHandler());
        server.createContext("/api/add-book", new AddBookHandler());
        server.createContext("/api/delete-book", new DeleteBookHandler());
        
        // Borrowing
        server.createContext("/api/borrow", new BorrowHandler());
        server.createContext("/api/return", new ReturnHandler());
        server.createContext("/api/my-borrows", new MyBorrowsHandler());
        server.createContext("/api/rate", new RateHandler());
        server.createContext("/api/unrated", new UnratedHandler());
        
        // Users & Admin
        server.createContext("/api/users", new UsersHandler());
        server.createContext("/api/user-history", new UserHistoryHandler());
        server.createContext("/api/all-borrows", new AllBorrowsHandler());
        server.createContext("/api/fees", new FeesHandler());
        server.createContext("/api/change-password", new ChangePasswordHandler());
        
         // Serve static files
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();
        
        System.out.println("✅ Server started successfully!");
        System.out.println("📚 Zacarisha Library: http://localhost:8080");
        System.out.println("Press Ctrl+C to stop");
    }

    // Static File Handler
    static class StaticFileHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

    // 🔥 ADD THIS (CORS for ALL static + fallback responses)
    setCORS(exchange);

    // 🔥 HANDLE OPTIONS (very important for browser preflight)
    if ("OPTIONS".equals(exchange.getRequestMethod())) {
        exchange.sendResponseHeaders(204, -1);
        return;
    }

    String path = exchange.getRequestURI().getPath();
    if (path.equals("/")) path = "/user-dashboard.html";

    File file = new File("frontend" + path);

    if (file.exists() && file.isFile()) {
        String contentType = getContentType(path);

        exchange.getResponseHeaders().set("Content-Type", contentType);

        // 🔥 CORS already set BEFORE this line
        exchange.sendResponseHeaders(200, file.length());

        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = exchange.getResponseBody()) {

            byte[] buffer = new byte[4096];
            int count;
            while ((count = fis.read(buffer)) != -1) {
                os.write(buffer, 0, count);
            }
        }

    } else {
        String response = "404 Not Found";

        // 🔥 IMPORTANT: even 404 must include CORS
        exchange.sendResponseHeaders(404, response.length());

        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
        
        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            return "text/plain";
        }
    }

    // LOGIN
    static class LoginHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            
            setCORS(exchange);
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> data = parseJSON(body);
                
                User user = authService.login(data.get("email"), data.get("password"));
                
                if (user != null) {
                    String json = String.format(
                        "{\"success\":true,\"user\":{\"userId\":%d,\"name\":\"%s\",\"email\":\"%s\",\"age\":%d,\"activeBorrows\":%d,\"isBanned\":%s,\"banUntil\":\"%s\"}}",
                        user.getUserId(), user.getName(), user.getEmail(), user.getAge(),
                        user.getActiveBorrows(), user.isBanned(),
                        user.getBanUntil() != null ? user.getBanUntil().toString() : "null"
                    );
                    sendJSON(exchange, json);
                } else {
                    sendJSON(exchange, "{\"success\":false,\"message\":\"Invalid credentials\"}");
                }
            }
        }
    }

    // SIGNUP
    static class SignupHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        setCORS(exchange);

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}

        if ("POST".equals(exchange.getRequestMethod())) {
            String body = readBody(exchange);
            Map<String, String> data = parseJSON(body);

            boolean success = authService.signup(
                data.get("name"),
                Integer.parseInt(data.get("age")),
                data.get("email"),
                data.get("password")
            );

            String response = success ?
                "{\"success\":true}" :
                "{\"success\":false,\"message\":\"Signup failed\"}";

            sendJSON(exchange, response);
        }
    }
}

    // ADMIN LOGIN
    static class AdminLoginHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
        
            setCORS(exchange);
        
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> data = parseJSON(body);
                
                User admin = authService.adminLogin(data.get("email"), data.get("password"));
                
                if (admin != null) {
                    sendJSON(exchange, "{\"success\":true,\"user\":{\"userId\":0,\"name\":\"Administrator\",\"email\":\"admin.mode\"}}");
                } else {
                    sendJSON(exchange, "{\"success\":false}");
                }
            }
        }
    }

    // GET ALL BOOKS
    static class BooksHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            
            setCORS(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Book> books = bookService.getAvailableBooks();
                StringBuilder json = new StringBuilder("{\"books\":[");
                
                for (int i = 0; i < books.size(); i++) {
                    Book b = books.get(i);
                    json.append(String.format(
                        "{\"bookId\":%d,\"title\":\"%s\",\"author\":\"%s\",\"genrePrimary\":\"%s\",\"genreSecondary\":\"%s\",\"genreThirdary\":\"%s\",\"available\":%s,\"isFree\":%s,\"rentalFee\":%.2f,\"totalBorrows\":%d,\"averageRating\":%.2f}",
                        b.getBookId(), escapeJson(b.getTitle()), escapeJson(b.getAuthor()),
                        b.getGenrePrimary() != null ? b.getGenrePrimary() : "",
                        b.getGenreSecondary() != null ? b.getGenreSecondary() : "",
                        b.getGenreThirdary() != null ? b.getGenreThirdary() : "",
                        b.isAvailable(), b.isFree(), b.getRentalFee(),
                        b.getTotalBorrows(), b.getAverageRating()
                    ));
                    if (i < books.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // BOOKS BY GENRE
    static class BooksByGenreHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                String genre = query.split("=")[1];
                
                List<Book> books = bookService.getBooksByGenre(genre);
                StringBuilder json = new StringBuilder("{\"books\":[");
                
                for (int i = 0; i < books.size(); i++) {
                    Book b = books.get(i);
                    json.append(String.format(
                        "{\"bookId\":%d,\"title\":\"%s\",\"author\":\"%s\",\"genrePrimary\":\"%s\",\"isFree\":%s,\"rentalFee\":%.2f,\"averageRating\":%.2f}",
                        b.getBookId(), escapeJson(b.getTitle()), escapeJson(b.getAuthor()),
                        b.getGenrePrimary(), b.isFree(), b.getRentalFee(), b.getAverageRating()
                    ));
                    if (i < books.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // MOST BORROWED
    static class MostBorrowedHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Book> books = bookService.getMostBorrowedLast30Days();
                StringBuilder json = new StringBuilder("{\"books\":[");
                
                for (int i = 0; i < books.size(); i++) {
                    Book b = books.get(i);
                    json.append(String.format(
                        "{\"bookId\":%d,\"title\":\"%s\",\"author\":\"%s\",\"genrePrimary\":\"%s\",\"isFree\":%s,\"rentalFee\":%.2f,\"averageRating\":%.2f}",
                        b.getBookId(), escapeJson(b.getTitle()), escapeJson(b.getAuthor()),
                        b.getGenrePrimary(), b.isFree(), b.getRentalFee(), b.getAverageRating()
                    ));
                    if (i < books.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // ADD BOOK
    static class AddBookHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> data = parseJSON(body);
                
                boolean success = bookService.addBook(
                    data.get("title"),
                    data.get("author"),
                    data.get("genrePrimary"),
                    data.get("genreSecondary"),
                    data.get("genreThirdary"),
                    data.get("datePublished"),
                    Boolean.parseBoolean(data.get("isFree")),
                    data.get("rentalFee") != null ? Double.parseDouble(data.get("rentalFee")) : 0.0
                );
                
                String response = success ? "{\"success\":true}" : "{\"success\":false}";
                sendJSON(exchange, response);
            }
        }
    }

    // DELETE BOOK
    static class DeleteBookHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("DELETE".equals(exchange.getRequestMethod()) || "POST".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                int bookId = Integer.parseInt(query.split("=")[1]);
                
                boolean success = bookService.deleteBook(bookId);
                sendJSON(exchange, success ? "{\"success\":true}" : "{\"success\":false}");
            }
        }
    }

    // BORROW BOOK
    static class BorrowHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> data = parseJSON(body);
                
                boolean success = borrowService.borrowBook(
                    Integer.parseInt(data.get("userId")),
                    Integer.parseInt(data.get("bookId")),
                    Integer.parseInt(data.get("days"))
                );
                
                sendJSON(exchange, success ? "{\"success\":true}" : "{\"success\":false}");
            }
        }
    }

    // RETURN BOOK
    static class ReturnHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

            
           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> data = parseJSON(body);
                
                boolean success = borrowService.returnBook(Integer.parseInt(data.get("borrowId")));
                sendJSON(exchange, success ? "{\"success\":true}" : "{\"success\":false}");
            }
        }
    }

    // MY BORROWS
    static class MyBorrowsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                int userId = Integer.parseInt(query.split("=")[1]);
                
                List<BorrowRecord> records = borrowService.getUserBorrows(userId);
                StringBuilder json = new StringBuilder("{\"borrows\":[");
                
                for (int i = 0; i < records.size(); i++) {
                    BorrowRecord r = records.get(i);
                    json.append(String.format(
                        "{\"borrowId\":%d,\"bookId\":%d,\"bookTitle\":\"%s\",\"borrowDate\":\"%s\",\"returnDate\":\"%s\",\"feeAmount\":%.2f}",
                        r.getBorrowId(), r.getBookId(), escapeJson(r.getBookTitle()),
                        r.getBorrowDate(), r.getReturnDate(), r.getFeeAmount()
                    ));
                    if (i < records.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // RATE BOOK
    static class RateHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

    
           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> data = parseJSON(body);
                
                boolean success = borrowService.rateBook(
                    Integer.parseInt(data.get("borrowId")),
                    Integer.parseInt(data.get("rating"))
                );
                
                sendJSON(exchange, success ? "{\"success\":true}" : "{\"success\":false}");
            }
        }
    }

    // UNRATED BOOKS
    static class UnratedHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                int userId = Integer.parseInt(query.split("=")[1]);
                
                List<BorrowRecord> records = borrowService.getUnratedReturned(userId);
                StringBuilder json = new StringBuilder("{\"borrows\":[");
                
                for (int i = 0; i < records.size(); i++) {
                    BorrowRecord r = records.get(i);
                    json.append(String.format(
                        "{\"borrowId\":%d,\"bookId\":%d,\"bookTitle\":\"%s\"}",
                        r.getBorrowId(), r.getBookId(), escapeJson(r.getBookTitle())
                    ));
                    if (i < records.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // ALL USERS
    static class UsersHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                List<User> users = userService.getAllUsers();
                StringBuilder json = new StringBuilder("{\"users\":[");
                
                for (int i = 0; i < users.size(); i++) {
                    User u = users.get(i);
                    json.append(String.format(
                        "{\"userId\":%d,\"name\":\"%s\",\"email\":\"%s\",\"age\":%d,\"activeBorrows\":%d,\"isBanned\":%s}",
                        u.getUserId(), escapeJson(u.getName()), escapeJson(u.getEmail()),
                        u.getAge(), u.getActiveBorrows(), u.isBanned()
                    ));
                    if (i < users.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // USER HISTORY
    static class UserHistoryHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                int userId = Integer.parseInt(query.split("=")[1]);
                
                List<BorrowRecord> records = borrowService.getUserHistory(userId);
                StringBuilder json = new StringBuilder("{\"history\":[");
                
                for (int i = 0; i < records.size(); i++) {
                    BorrowRecord r = records.get(i);
                    json.append(String.format(
                        "{\"bookTitle\":\"%s\",\"borrowDate\":\"%s\",\"returnDate\":\"%s\",\"status\":\"%s\",\"rating\":%d,\"totalFee\":%.2f}",
                        escapeJson(r.getBookTitle()), r.getBorrowDate(),
                        r.getReturnDate(), r.getStatus(), r.getUserRating(), r.getTotalFee()
                    ));
                    if (i < records.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // ALL BORROWS
    static class AllBorrowsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                List<BorrowRecord> records = borrowService.getAllBorrows();
                StringBuilder json = new StringBuilder("{\"borrows\":[");
                
                for (int i = 0; i < records.size(); i++) {
                    BorrowRecord r = records.get(i);
                    json.append(String.format(
                        "{\"borrowId\":%d,\"userId\":%d,\"userName\":\"%s\",\"bookTitle\":\"%s\",\"borrowDate\":\"%s\",\"returnDate\":\"%s\",\"status\":\"%s\"}",
                        r.getBorrowId(), r.getUserId(), escapeJson(r.getUserName()),
                        escapeJson(r.getBookTitle()), r.getBorrowDate(), r.getReturnDate(), r.getStatus()
                    ));
                    if (i < records.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // FEES
    static class FeesHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);

           if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                int userId = Integer.parseInt(query.split("=")[1]);
                
                double total = borrowService.calculateUserTotalFees(userId);
                List<BorrowRecord> history = borrowService.getUserHistory(userId);
                
                StringBuilder json = new StringBuilder(String.format("{\"totalFees\":%.2f,\"records\":[", total));
                
                for (int i = 0; i < history.size(); i++) {
                    BorrowRecord r = history.get(i);
                    json.append(String.format(
                        "{\"bookTitle\":\"%s\",\"borrowDate\":\"%s\",\"returnDate\":\"%s\",\"totalFee\":%.2f,\"isFree\":%s}",
                        escapeJson(r.getBookTitle()), r.getBorrowDate(), r.getReturnDate(),
                        r.getTotalFee(), r.getFeeAmount() == 0
                    ));
                    if (i < history.size() - 1) json.append(",");
                }
                
                json.append("]}");
                sendJSON(exchange, json.toString());
            }
        }
    }

    // CHANGE PASSWORD
    static class ChangePasswordHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {

            setCORS(exchange);
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
    setCORS(exchange);
    exchange.sendResponseHeaders(204, -1);
    return;
}
            
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> data = parseJSON(body);
                
                boolean success = authService.changePassword(
                    Integer.parseInt(data.get("userId")),
                    data.get("oldPassword"),
                    data.get("newPassword")
                );
                
                sendJSON(exchange, success ? "{\"success\":true}" : "{\"success\":false}");
            }
        }
    }

    // Helper Methods
    private static void setCORS(HttpExchange exchange) {
    Headers h = exchange.getResponseHeaders();

    h.set("Access-Control-Allow-Origin", "*");
    h.set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
    h.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
}

    private static String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes());
    }

    private static void sendJSON(HttpExchange exchange, String json) throws IOException {
    setCORS(exchange);

    exchange.getResponseHeaders().set("Content-Type", "application/json");

    byte[] bytes = json.getBytes("UTF-8");
    exchange.sendResponseHeaders(200, bytes.length);

    OutputStream os = exchange.getResponseBody();
    os.write(bytes);
    os.close();
}

    private static Map<String, String> parseJSON(String json) {
    Map<String, String> map = new HashMap<>();

    json = json.trim();
    json = json.substring(1, json.length() - 1);

    String[] pairs = json.split("\",\"");

    for (String pair : pairs) {
        String[] kv = pair.split(":", 2);
        if (kv.length == 2) {
            String key = kv[0].replace("\"", "").trim();
            String value = kv[1].replace("\"", "").trim().replace("\"", "");
            map.put(key, value);
        }
    }

    return map;
}

    private static String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"").replace("\n", "\\n");
    }
}
