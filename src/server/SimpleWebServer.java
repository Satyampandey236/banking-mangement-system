package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import service.BankService;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SimpleWebServer {
    private static BankService bankService = new BankService();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // Static file handler
        server.createContext("/", new StaticFileHandler());
        
        // API Endpoints
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/accounts", new AccountsHandler());
        server.createContext("/api/transactions", new TransactionsHandler());
        
        server.setExecutor(null);
        server.start();
        System.out.println("Web server started at http://localhost:8080");
    }

    // Helper to send JSON responses
    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = response.getBytes("UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    // Helper to read request body
    private static String getRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    // Extract basic JSON values manually to avoid external libraries using Regex
    private static String extractJsonValue(String json, String key) {
        // Try to match string: "key":"value" - handling possible whitespaces
        Pattern stringPattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"(.*?)\"");
        Matcher stringMatcher = stringPattern.matcher(json);
        if (stringMatcher.find()) {
            return stringMatcher.group(1);
        }
        
        // Try to match non-string: "key":value
        Pattern numPattern = Pattern.compile("\"" + key + "\"\\s*:\\s*([^,}]+)");
        Matcher numMatcher = numPattern.matcher(json);
        if (numMatcher.find()) {
            return numMatcher.group(1).trim().replaceAll("\"", "");
        }
        return null;
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            Path filePath = Paths.get("static", path);
            if (Files.exists(filePath)) {
                String contentType = "text/html";
                if(path.endsWith(".css")) contentType = "text/css";
                else if(path.endsWith(".js")) contentType = "application/javascript";
                
                exchange.getResponseHeaders().set("Content-Type", contentType);
                byte[] bytes = Files.readAllBytes(filePath);
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            } else {
                String response = "404 (Not Found)\n";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getRequestBody(exchange);
                String username = extractJsonValue(body, "username");
                String password = extractJsonValue(body, "password");
                
                if ("admin".equals(username) && "admin123".equals(password)) {
                    sendResponse(exchange, 200, "{\"success\":true, \"status\":\"success\", \"token\":\"admin_token\", \"role\":\"admin\"}");
                } else {
                    String authResponse = bankService.authenticateUser(username, password);
                    if (authResponse.contains("\"success\":true")) {
                         authResponse = authResponse.replace("}", ", \"status\":\"success\", \"role\":\"user\"}");
                         sendResponse(exchange, 200, authResponse);
                    } else {
                         sendResponse(exchange, 401, "{\"status\":\"error\", \"message\":\"Invalid credentials\"}");
                    }
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    static class AccountsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             String method = exchange.getRequestMethod();
             
             if ("GET".equals(method)) {
                 String query = exchange.getRequestURI().getQuery();
                 if (query != null && query.contains("token=admin_token") && query.contains("type=logs")) {
                     String response = bankService.getAdminLogs();
                     sendResponse(exchange, 200, response);
                 } else if (query != null && query.contains("token=admin_token")) {
                     String response = bankService.getAllAccounts();
                     sendResponse(exchange, 200, response);
                 } else if (query != null && query.contains("token=user_")) {
                     int start = query.indexOf("token=user_") + 11;
                     int end = query.indexOf("&", start);
                     if (end == -1) end = query.length();
                     String accNum = query.substring(start, end);
                     
                     String jsonDetails = bankService.getAccountDetails(accNum);
                     if (jsonDetails.contains("\"success\":true")) {
                         sendResponse(exchange, 200, "[" + jsonDetails + "]");
                     } else {
                         sendResponse(exchange, 404, "[]");
                     }
                 } else {
                     sendResponse(exchange, 401, "{\"error\":\"Unauthorized or missing token\"}");
                 }
             } else if ("POST".equals(method)) {
                 String body = getRequestBody(exchange);
                 String action = extractJsonValue(body, "action");
                 
                 if ("create".equals(action)) {
                     String accNum = extractJsonValue(body, "accountNumber");
                     String name = extractJsonValue(body, "name");
                     String type = extractJsonValue(body, "type");
                     String password = extractJsonValue(body, "password");
                     if (password == null) password = "default123";
                     double initialDeposit = Double.parseDouble(extractJsonValue(body, "initialDeposit"));
                     String res = bankService.createAccount(accNum, name, type, password, initialDeposit);
                     sendResponse(exchange, 200, res);
                 } else if ("details".equals(action)) {
                     String accNum = extractJsonValue(body, "accountNumber");
                     String res = bankService.getAccountDetails(accNum);
                     sendResponse(exchange, 200, res);
                 } else if ("update".equals(action)) {
                     String accNum = extractJsonValue(body, "accountNumber");
                     String newName = extractJsonValue(body, "name");
                     String newType = extractJsonValue(body, "type");
                     String res = bankService.updateAccount(accNum, newName, newType);
                     sendResponse(exchange, 200, res);
                 } else if ("delete".equals(action)) {
                     String accNum = extractJsonValue(body, "accountNumber");
                     String adminId = extractJsonValue(body, "adminId");
                     if (adminId == null) adminId = "admin";
                     String res = bankService.deleteAccount(accNum, adminId);
                     sendResponse(exchange, 200, res);
                 } else if ("freeze".equals(action)) {
                     String accNum = extractJsonValue(body, "accountNumber");
                     String adminId = extractJsonValue(body, "adminId");
                     if (adminId == null) adminId = "admin";
                     String res = bankService.freezeAccount(accNum, adminId);
                     sendResponse(exchange, 200, res);
                 } else {
                     sendResponse(exchange, 400, "{\"error\":\"Invalid action\"}");
                 }
             }
        }
    }

    static class TransactionsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                 String body = getRequestBody(exchange);
                 String action = extractJsonValue(body, "action");
                 
                 if ("deposit".equals(action)) {
                     String accNum = extractJsonValue(body, "accountNumber");
                     double amount = Double.parseDouble(extractJsonValue(body, "amount"));
                     String res = bankService.depositMoney(accNum, amount);
                     sendResponse(exchange, 200, res);
                 } else if ("withdraw".equals(action)) {
                     String accNum = extractJsonValue(body, "accountNumber");
                     double amount = Double.parseDouble(extractJsonValue(body, "amount"));
                     String res = bankService.withdrawMoney(accNum, amount);
                     sendResponse(exchange, 200, res);
                 } else if ("transfer".equals(action)) {
                     String fromAccNum = extractJsonValue(body, "fromAccountNumber");
                     String toAccNum = extractJsonValue(body, "toAccountNumber");
                     double amount = Double.parseDouble(extractJsonValue(body, "amount"));
                     String res = bankService.transferMoney(fromAccNum, toAccNum, amount);
                     sendResponse(exchange, 200, res);
                 } else {
                      sendResponse(exchange, 400, "{\"error\":\"Invalid action\"}");
                 }
            } else if ("GET".equals(method(exchange))) {
                  String query = exchange.getRequestURI().getQuery();
                  String token = "";
                  if (query != null && query.contains("token=")) {
                      int start = query.indexOf("token=") + 6;
                      int end = query.indexOf("&", start);
                      if (end == -1) end = query.length();
                      token = query.substring(start, end);
                  }
                  
                  if(query != null && query.contains("type=mini") && query.contains("accountNumber=")) {
                      int start = query.indexOf("accountNumber=") + 14;
                      int end = query.indexOf("&", start);
                      if (end == -1) end = query.length();
                      String accNum = query.substring(start, end);
                      sendResponse(exchange, 200, bankService.getMiniStatement(accNum));
                  } else if(query != null && query.contains("type=account") && query.contains("accountNumber=")) {
                      int start = query.indexOf("accountNumber=") + 14;
                      int end = query.indexOf("&", start);
                      if (end == -1) end = query.length();
                      String accNum = query.substring(start, end);
                      
                      if ("admin_token".equals(token) || ("user_" + accNum).equals(token)) {
                          sendResponse(exchange, 200, bankService.getAccountTransactions(accNum));
                      } else {
                          sendResponse(exchange, 401, "{\"error\":\"Unauthorized to view transactions for this account\"}");
                      }
                  } else if (query != null && query.contains("type=all") && "admin_token".equals(token)) {
                      sendResponse(exchange, 200, bankService.getAllTransactionHistory());
                  } else {
                      sendResponse(exchange, 401, "{\"error\":\"Unauthorized to view full history\"}");
                  }
            }
        }
        
        private String method(HttpExchange e) { return e.getRequestMethod(); }
    }
}
