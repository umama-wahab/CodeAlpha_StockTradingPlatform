package com.stocktrading.service;

import com.stocktrading.model.PortfolioHolding;
import com.stocktrading.model.Transaction;
import com.stocktrading.model.User;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles CSV and TXT export of portfolio and transaction data.
 */
public class ExportService {

    private static final Logger LOGGER = Logger.getLogger(ExportService.class.getName());
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ── Portfolio export ──────────────────────────────────────────────────────

    public boolean exportPortfolioCSV(User user, List<PortfolioHolding> holdings, File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Symbol,Company,Quantity,Avg Buy Price,Current Price,Total Invested,Current Value,P&L,P&L %");
            writer.newLine();
            for (PortfolioHolding h : holdings) {
                writer.write(String.format("%s,%s,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f%%",
                        h.getStockSymbol(), h.getCompanyName(),
                        h.getQuantity(), h.getAvgBuyPrice(), h.getCurrentPrice(),
                        h.getTotalInvested(), h.getCurrentValue(),
                        h.getProfitLoss(), h.getProfitLossPct()));
                writer.newLine();
            }
            // Summary
            double totalInvested     = holdings.stream().mapToDouble(PortfolioHolding::getTotalInvested).sum();
            double totalCurrentValue = holdings.stream().mapToDouble(PortfolioHolding::getCurrentValue).sum();
            writer.newLine();
            writer.write(String.format("TOTAL,,,%,.2f,,%,.2f,%,.2f,%,.2f,",
                    totalInvested / holdings.size(), totalInvested,
                    totalCurrentValue, totalCurrentValue - totalInvested));
            writer.newLine();
            writer.write("Generated: " + LocalDateTime.now().format(TS));
            LOGGER.info("Portfolio exported to " + file.getPath());
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Export portfolio CSV failed.", e);
            return false;
        }
    }

    public boolean exportPortfolioTXT(User user, List<PortfolioHolding> holdings, File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("================================================================================");
            writer.newLine();
            writer.write("  STOCK TRADING PLATFORM - PORTFOLIO REPORT");
            writer.newLine();
            writer.write("  User    : " + user.getFullName() + " (" + user.getUsername() + ")");
            writer.newLine();
            writer.write("  Generated: " + LocalDateTime.now().format(TS));
            writer.newLine();
            writer.write("================================================================================");
            writer.newLine();
            writer.newLine();
            writer.write(String.format("%-8s %-25s %8s %12s %12s %14s %10s",
                    "Symbol", "Company", "Qty", "Avg Price", "Cur Price", "P&L", "P&L %"));
            writer.newLine();
            writer.write("─".repeat(90));
            writer.newLine();
            double totalPL = 0;
            for (PortfolioHolding h : holdings) {
                totalPL += h.getProfitLoss();
                writer.write(String.format("%-8s %-25s %8d %12.2f %12.2f %+14.2f %9.2f%%",
                        h.getStockSymbol(), truncate(h.getCompanyName(), 24),
                        h.getQuantity(), h.getAvgBuyPrice(), h.getCurrentPrice(),
                        h.getProfitLoss(), h.getProfitLossPct()));
                writer.newLine();
            }
            writer.write("─".repeat(90));
            writer.newLine();
            writer.write(String.format("%-8s %-25s %56s %+14.2f", "TOTAL", "", "", totalPL));
            writer.newLine();
            writer.write("================================================================================");
            LOGGER.info("Portfolio TXT exported to " + file.getPath());
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Export portfolio TXT failed.", e);
            return false;
        }
    }

    // ── Transaction export ────────────────────────────────────────────────────

    public boolean exportTransactionsCSV(User user, List<Transaction> transactions, File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Date/Time,Symbol,Company,Type,Quantity,Price,Total Amount,P&L");
            writer.newLine();
            for (Transaction t : transactions) {
                writer.write(String.format("%s,%s,%s,%s,%d,%.2f,%.2f,%.2f",
                        t.getFormattedDate(), t.getStockSymbol(), t.getCompanyName(),
                        t.getTypeLabel(), t.getQuantity(), t.getPrice(),
                        t.getTotalAmount(), t.getProfitLoss()));
                writer.newLine();
            }
            writer.write("Generated: " + LocalDateTime.now().format(TS));
            LOGGER.info("Transactions exported to " + file.getPath());
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Export transactions CSV failed.", e);
            return false;
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
