package com.LibraryManagementSystem;

import java.sql.*;
import java.util.Scanner;
import java.time.LocalDate;

public class LibrarySystem {
    
    static Scanner sc = new Scanner(System.in);
    static Connection conn = null;
    static int currentUserId = -1;
    static String currentUserName = "";
    
    public static void main(String[] args) {
        
        System.out.println("==========================================");
        System.out.println("   LIBRARY MANAGEMENT SYSTEM");
        System.out.println("==========================================\n");
        
        // connect to database
        connectDB();
        
        if(conn != null) {
            
            boolean running = true;
            while(running) {
                if(currentUserId == -1) {
                    // not logged in
                    System.out.println("\n--- MAIN MENU ---");
                    System.out.println("1. Login");
                    System.out.println("2. Register New User");
                    System.out.println("3. Exit");
                    System.out.print("Choose: ");
                    
                    int choice = sc.nextInt();
                    sc.nextLine(); 
                    
                    switch(choice) {
                        case 1:
                            login();
                            break;
                        case 2:
                            register();
                            break;
                        case 3:
                            running = false;
                            break;
                        default:
                            System.out.println("Invalid choice!");
                    }
                } else {
                    showUserMenu();
                }
            }
            
            closeDB();
        }
        
        System.out.println("\nThank you for using Library System!");
    }
    
    static void connectDB() {
        try {
        	 Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/librarydb";
            String username = "root";
            String password = "Raja@4200"; 
            
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("Connected to database successfully!");
            
        } catch(SQLException | ClassNotFoundException e) {
            System.out.println("Database connection failed!");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.out.println("\nMake sure MySQL is running and database 'librarydb' exists.");
        }
    }
    
    
    static void register() {
        System.out.println("\n=== USER REGISTRATION ===");
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        
        try {
            String sql = "INSERT INTO users (username, password, email, join_date) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, email);
            pstmt.setDate(4, Date.valueOf(LocalDate.now()));
            
            int rows = pstmt.executeUpdate();
            if(rows > 0) {
                System.out.println("\nRegistration successful! You can now login.");
            }
            pstmt.close();
            
        } catch(SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }
    
    static void login() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Username: ");
        String username = sc.nextLine();
        System.out.print("Password: ");
        String password = sc.nextLine();
        
        try {
            String sql = "SELECT user_id, username FROM users WHERE username=? AND password=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            
            if(rs.next()) {
                currentUserId = rs.getInt("user_id");
                currentUserName = rs.getString("username");
                System.out.println("\nWelcome back, " + currentUserName + "!");
            } else {
                System.out.println("Invalid credentials!");
            }
            
            rs.close();
            pstmt.close();
            
        } catch(SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }
    }
    
    static void showUserMenu() {
        System.out.println("\n--- LIBRARY MENU (User: " + currentUserName + ") ---");
        System.out.println("1. Browse Books");
        System.out.println("2. Search Books");
        System.out.println("3. Issue Book");
        System.out.println("4. Return Book");
        System.out.println("5. My Issued Books");
        System.out.println("6. Book Recommendations");
        System.out.println("7. Add New Book (Admin)");
        System.out.println("8. Logout");
        System.out.print("Choose: ");
        
        int choice = sc.nextInt();
        sc.nextLine();
        
        switch(choice) {
            case 1:
                browseBooks();
                break;
            case 2:
                searchBooks();
                break;
            case 3:
                issueBook();
                break;
            case 4:
                returnBook();
                break;
            case 5:
                myIssuedBooks();
                break;
            case 6:
                showRecommendations();
                break;
            case 7:
                addBook();
                break;
            case 8:
                logout();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }
    
    static void browseBooks() {
        System.out.println("\n=== AVAILABLE BOOKS ===");
        
        try {
            String sql = "SELECT * FROM books WHERE available_copies > 0 ORDER BY title";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("ID\tTitle\t\t\tAuthor\t\t\tCategory\tAvailable");
            System.out.println("------------------------------------------------------------------");
            
            while(rs.next()) {
                System.out.printf("%d\t%-20s\t%-20s\t%-15s\t%d/%d\n",
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("available_copies"),
                    rs.getInt("total_copies"));
            }
            
            rs.close();
            stmt.close();
            
        } catch(SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    static void searchBooks() {
        System.out.print("\nEnter book title or author name: ");
        String keyword = sc.nextLine();
        
        try {
            String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("\n=== SEARCH RESULTS ===");
            System.out.println("ID\tTitle\t\t\tAuthor\t\t\tCategory\tAvailable");
            System.out.println("------------------------------------------------------------------");
            
            boolean found = false;
            while(rs.next()) {
                found = true;
                System.out.printf("%d\t%-20s\t%-20s\t%-15s\t%d/%d\n",
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("available_copies"),
                    rs.getInt("total_copies"));
            }
            
            if(!found) {
                System.out.println("No books found!");
            }
            
            rs.close();
            pstmt.close();
            
        } catch(SQLException e) {
            System.out.println("Search error: " + e.getMessage());
        }
    }
    
    static void issueBook() {
        System.out.print("\nEnter Book ID to issue: ");
        int bookId = sc.nextInt();
        sc.nextLine();
        
        try {
            String checkSql = "SELECT available_copies, title, category FROM books WHERE book_id=?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, bookId);
            ResultSet rs = checkStmt.executeQuery();
            
            if(rs.next()) {
                int available = rs.getInt("available_copies");
                String title = rs.getString("title");
                String category = rs.getString("category");
                
                if(available > 0) {
                    String issueSql = "INSERT INTO issued_books (user_id, book_id, issue_date, status) VALUES (?, ?, ?, 'issued')";
                    PreparedStatement issueStmt = conn.prepareStatement(issueSql);
                    issueStmt.setInt(1, currentUserId);
                    issueStmt.setInt(2, bookId);
                    issueStmt.setDate(3, Date.valueOf(LocalDate.now()));
                    issueStmt.executeUpdate();
                    
                    String updateSql = "UPDATE books SET available_copies = available_copies - 1 WHERE book_id=?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setInt(1, bookId);
                    updateStmt.executeUpdate();
                    
                    updatePreferences(category);
                    
                    System.out.println("\nBook '" + title + "' issued successfully!");
                    System.out.println("Please return within 14 days.");
                    
                    issueStmt.close();
                    updateStmt.close();
                } else {
                    System.out.println("Sorry, book not available right now!");
                }
            } else {
                System.out.println("Book ID not found!");
            }
            
            rs.close();
            checkStmt.close();
            
        } catch(SQLException e) {
            System.out.println("Issue error: " + e.getMessage());
        }
    }
    
    static void returnBook() {
        System.out.print("\nEnter Book ID to return: ");
        int bookId = sc.nextInt();
        sc.nextLine();
        
        try {
            String findSql = "SELECT issue_id FROM issued_books WHERE user_id=? AND book_id=? AND status='issued'";
            PreparedStatement findStmt = conn.prepareStatement(findSql);
            findStmt.setInt(1, currentUserId);
            findStmt.setInt(2, bookId);
            
            ResultSet rs = findStmt.executeQuery();
            
            if(rs.next()) {
                int issueId = rs.getInt("issue_id");
                
                String returnSql = "UPDATE issued_books SET return_date=?, status='returned' WHERE issue_id=?";
                PreparedStatement returnStmt = conn.prepareStatement(returnSql);
                returnStmt.setDate(1, Date.valueOf(LocalDate.now()));
                returnStmt.setInt(2, issueId);
                returnStmt.executeUpdate();
                
                String updateSql = "UPDATE books SET available_copies = available_copies + 1 WHERE book_id=?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
                
                System.out.println("Book returned successfully! Thank you.");
                
                returnStmt.close();
                updateStmt.close();
            } else {
                System.out.println("No issued record found for this book!");
            }
            
            rs.close();
            findStmt.close();
            
        } catch(SQLException e) {
            System.out.println("Return error: " + e.getMessage());
        }
    }
    
    // show user's issued books
    static void myIssuedBooks() {
        System.out.println("\n=== MY ISSUED BOOKS ===");
        
        try {
            String sql = "SELECT b.title, b.author, i.issue_date, i.status " +
                        "FROM issued_books i JOIN books b ON i.book_id = b.book_id " +
                        "WHERE i.user_id=? AND i.status='issued'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, currentUserId);
            
            ResultSet rs = pstmt.executeQuery();
            
            boolean hasBooks = false;
            while(rs.next()) {
                hasBooks = true;
                System.out.println("\nTitle: " + rs.getString("title"));
                System.out.println("Author: " + rs.getString("author"));
                System.out.println("Issue Date: " + rs.getDate("issue_date"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("---");
            }
            
            if(!hasBooks) {
                System.out.println("You have no issued books currently.");
            }
            
            rs.close();
            pstmt.close();
            
        } catch(SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    static void updatePreferences(String category) {
        try {
            String checkSql = "SELECT pref_id, read_count FROM user_preferences WHERE user_id=? AND category=?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, currentUserId);
            checkStmt.setString(2, category);
            
            ResultSet rs = checkStmt.executeQuery();
            
            if(rs.next()) {
                int count = rs.getInt("read_count");
                String updateSql = "UPDATE user_preferences SET read_count=? WHERE user_id=? AND category=?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, count + 1);
                updateStmt.setInt(2, currentUserId);
                updateStmt.setString(3, category);
                updateStmt.executeUpdate();
                updateStmt.close();
            } else {
                String insertSql = "INSERT INTO user_preferences (user_id, category, read_count) VALUES (?, ?, 1)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setInt(1, currentUserId);
                insertStmt.setString(2, category);
                insertStmt.executeUpdate();
                insertStmt.close();
            }
            
            rs.close();
            checkStmt.close();
            
        } catch(SQLException e) {
        }
    }
    
    static void showRecommendations() {
        System.out.println("\n=== RECOMMENDED FOR YOU ===");
        
        try {
            String prefSql = "SELECT category FROM user_preferences WHERE user_id=? ORDER BY read_count DESC LIMIT 3";
            PreparedStatement prefStmt = conn.prepareStatement(prefSql);
            prefStmt.setInt(1, currentUserId);
            
            ResultSet prefRs = prefStmt.executeQuery();
            
            boolean hasPrefs = false;
            while(prefRs.next()) {
                hasPrefs = true;
                String category = prefRs.getString("category");
                
                String bookSql = "SELECT * FROM books WHERE category=? AND available_copies > 0 " +
                               "AND book_id NOT IN (SELECT book_id FROM issued_books WHERE user_id=?) " +
                               "LIMIT 3";
                PreparedStatement bookStmt = conn.prepareStatement(bookSql);
                bookStmt.setString(1, category);
                bookStmt.setInt(2, currentUserId);
                
                ResultSet bookRs = bookStmt.executeQuery();
                
                System.out.println("\nBased on your interest in " + category + ":");
                while(bookRs.next()) {
                    System.out.println("  - " + bookRs.getString("title") + " by " + bookRs.getString("author"));
                }
                
                bookRs.close();
                bookStmt.close();
            }
            
            if(!hasPrefs) {
                System.out.println("Issue some books to get personalized recommendations!");
            }
            
            prefRs.close();
            prefStmt.close();
            
        } catch(SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    static void addBook() {
        System.out.println("\n=== ADD NEW BOOK ===");
        System.out.print("Enter title: ");
        String title = sc.nextLine();
        System.out.print("Enter author: ");
        String author = sc.nextLine();
        System.out.print("Enter ISBN: ");
        String isbn = sc.nextLine();
        System.out.print("Enter category: ");
        String category = sc.nextLine();
        System.out.print("Enter number of copies: ");
        int copies = sc.nextInt();
        sc.nextLine();
        
        try {
            String sql = "INSERT INTO books (title, author, isbn, category, available_copies, total_copies) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.setString(3, isbn);
            pstmt.setString(4, category);
            pstmt.setInt(5, copies);
            pstmt.setInt(6, copies);
            
            int rows = pstmt.executeUpdate();
            if(rows > 0) {
                System.out.println("Book added successfully!");
            }
            
            pstmt.close();
            
        } catch(SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }
    
    static void logout() {
        currentUserId = -1;
        currentUserName = "";
        System.out.println("\nLogged out successfully!");
    }
    
    static void closeDB() {
        try {
            if(conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Database connection closed.");
            }
        } catch(SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
}
