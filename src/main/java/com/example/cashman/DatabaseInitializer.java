package com.example.cashman;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseInitializer {

    public static void initializeDatabase(Connection connection) {
        String createDealSlipsTable = """
            CREATE TABLE IF NOT EXISTS deal_slips (
                deal_id INT AUTO_INCREMENT PRIMARY KEY,
                institution TEXT,
                amount DECIMAL(15, 2),
                interest_rate DECIMAL(5, 2),
                start_date DATE,
                maturity_date DATE,
                interest_payment_frequency TEXT,
                linked_bank_account TEXT,
                status VARCHAR(20) DEFAULT 'DRAFT',
                deal_type VARCHAR(20)
            );
        """;

        String createInvestmentsTable = """
            CREATE TABLE IF NOT EXISTS investments (
                investment_id INT AUTO_INCREMENT PRIMARY KEY,
                deal_id INT NOT NULL,
                institution VARCHAR(100),
                instrument VARCHAR(100),
                principalAmount DECIMAL(15, 2),
                interestRate DECIMAL(5, 2),
                start_date DATE,
                maturityDate DATE,
                FOREIGN KEY (deal_id) REFERENCES deal_slips(deal_id) ON DELETE CASCADE
            );
        """;

        String createBorrowingsTable = """
            CREATE TABLE IF NOT EXISTS borrowings (
                borrowing_id INT AUTO_INCREMENT PRIMARY KEY,
                deal_id INT NOT NULL,
                lender VARCHAR(100),
                instrument VARCHAR(100),
                amount DECIMAL(15, 2),
                interestRate DECIMAL(5, 2),
                start_date DATE,
                maturityDate DATE,
                FOREIGN KEY (deal_id) REFERENCES deal_slips(deal_id) ON DELETE CASCADE
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createDealSlipsTable);
            stmt.executeUpdate(createInvestmentsTable);
            stmt.executeUpdate(createBorrowingsTable);
            System.out.println("✅ Tables created successfully.");
        } catch (SQLException e) {
            System.err.println("❌ Error creating tables.");
            e.printStackTrace();
        }
    }
}