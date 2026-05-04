package org.example.infrastructure;

import org.example.application.ports.out.BillRepository;
import org.example.domain.model.Bill;
import org.example.domain.model.BillLine;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.infrastructure.config.Database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DatabaseBillRepository implements BillRepository {

    private final Database database;

    public DatabaseBillRepository(Database database) {
        this.database = database;
    }

    @Override
    public Bill save(Bill bill) {
        String billSql = """
            INSERT INTO bills (id, user_id, bill_date, total)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                user_id = VALUES(user_id),
                bill_date = VALUES(bill_date),
                total = VALUES(total)
            """;

        String deleteOldBillItemsSql = """
            DELETE FROM bill_items
            WHERE bill_id = ?
            """;

        String billItemSql = """
            INSERT INTO bill_items
            (bill_id, item_code, item_name, quantity, unit_price, discount)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        String receiptSql = """
            INSERT INTO receipts (id, user_id, receipt_date, total)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                user_id = VALUES(user_id),
                receipt_date = VALUES(receipt_date),
                total = VALUES(total)
            """;

        String deleteOldReceiptLinesSql = """
            DELETE FROM receipt_lines
            WHERE receipt_id = ?
            """;

        String receiptLineSql = """
            INSERT INTO receipt_lines
            (receipt_id, item_code, item_name, qty, unit_price, discount)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        String deleteOldReceiptItemsSql = """
            DELETE FROM receipt_items
            WHERE receipt_id = ?
            """;

        String receiptItemSql = """
            INSERT INTO receipt_items
            (receipt_id, item_code, qty, unit_price, line_total)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection c = database.getConnection()) {
            c.setAutoCommit(false);

            try (
                    PreparedStatement billPs = c.prepareStatement(billSql);
                    PreparedStatement deleteBillItemsPs = c.prepareStatement(deleteOldBillItemsSql);
                    PreparedStatement billItemPs = c.prepareStatement(billItemSql);

                    PreparedStatement receiptPs = c.prepareStatement(receiptSql);
                    PreparedStatement deleteReceiptLinesPs = c.prepareStatement(deleteOldReceiptLinesSql);
                    PreparedStatement receiptLinePs = c.prepareStatement(receiptLineSql);
                    PreparedStatement deleteReceiptItemsPs = c.prepareStatement(deleteOldReceiptItemsSql);
                    PreparedStatement receiptItemPs = c.prepareStatement(receiptItemSql)
            ) {
                // 1. Save main bill
                billPs.setLong(1, bill.getId());
                billPs.setInt(2, bill.getUserId());
                billPs.setDate(3, Date.valueOf(bill.getBillDate()));
                billPs.setDouble(4, bill.getTotal());
                billPs.executeUpdate();

                // 2. Save bill items
                deleteBillItemsPs.setLong(1, bill.getId());
                deleteBillItemsPs.executeUpdate();

                for (BillLine line : bill.getLines()) {
                    billItemPs.setLong(1, bill.getId());
                    billItemPs.setString(2, line.getCode());
                    billItemPs.setString(3, line.getName());
                    billItemPs.setInt(4, line.getQty());
                    billItemPs.setDouble(5, line.getUnitPrice());
                    billItemPs.setDouble(6, line.getDiscountPct());
                    billItemPs.addBatch();
                }

                billItemPs.executeBatch();

                // 3. Save receipt header
                receiptPs.setLong(1, bill.getId());
                receiptPs.setInt(2, bill.getUserId());
                receiptPs.setTimestamp(3, Timestamp.valueOf(bill.getBillDate().atStartOfDay()));
                receiptPs.setDouble(4, bill.getTotal());
                receiptPs.executeUpdate();

                // 4. Save receipt lines
                deleteReceiptLinesPs.setLong(1, bill.getId());
                deleteReceiptLinesPs.executeUpdate();

                for (BillLine line : bill.getLines()) {
                    receiptLinePs.setLong(1, bill.getId());
                    receiptLinePs.setString(2, line.getCode());
                    receiptLinePs.setString(3, line.getName());
                    receiptLinePs.setInt(4, line.getQty());
                    receiptLinePs.setDouble(5, line.getUnitPrice());
                    receiptLinePs.setDouble(6, line.getDiscountPct());
                    receiptLinePs.addBatch();
                }

                receiptLinePs.executeBatch();

                // 5. Save receipt items
                deleteReceiptItemsPs.setLong(1, bill.getId());
                deleteReceiptItemsPs.executeUpdate();

                for (BillLine line : bill.getLines()) {
                    double grossLineTotal = line.getUnitPrice() * line.getQty();
                    double discountAmount = grossLineTotal * (line.getDiscountPct() / 100.0);
                    double finalLineTotal = grossLineTotal - discountAmount;

                    receiptItemPs.setLong(1, bill.getId());
                    receiptItemPs.setString(2, line.getCode());
                    receiptItemPs.setInt(3, line.getQty());
                    receiptItemPs.setDouble(4, line.getUnitPrice());
                    receiptItemPs.setDouble(5, finalLineTotal);
                    receiptItemPs.addBatch();
                }

                receiptItemPs.executeBatch();

                c.commit();
                return bill;

            } catch (SQLException e) {
                c.rollback();
                throw new RuntimeException("Database error while saving bill/receipt: " + e.getMessage(), e);
            } finally {
                c.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database connection error while saving bill/receipt: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Bill> findById(Long id) {
        String billSql = """
                SELECT id, user_id, bill_date, total
                FROM bills
                WHERE id = ?
                """;

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(billSql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    List<BillLine> lines = findBillLines(id);
                    return Optional.of(new Bill(
                            rs.getLong("id"),
                            rs.getInt("user_id"),
                            rs.getDate("bill_date").toLocalDate(),
                            lines,
                            rs.getDouble("total")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in BillRepository.findById: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Bill> findByUserId(int userId) {
        String sql = """
                SELECT id, user_id, bill_date, total
                FROM bills
                WHERE user_id = ?
                ORDER BY bill_date DESC
                """;

        List<Bill> bills = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long billId = rs.getLong("id");
                    bills.add(new Bill(
                            billId,
                            rs.getInt("user_id"),
                            rs.getDate("bill_date").toLocalDate(),
                            findBillLines(billId),
                            rs.getDouble("total")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in BillRepository.findByUserId: " + e.getMessage(), e);
        }

        return bills;
    }

    @Override
    public List<Bill> findAll() {
        String sql = """
                SELECT id, user_id, bill_date, total
                FROM bills
                ORDER BY bill_date DESC
                """;

        List<Bill> bills = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long billId = rs.getLong("id");
                bills.add(new Bill(
                        billId,
                        rs.getInt("user_id"),
                        rs.getDate("bill_date").toLocalDate(),
                        findBillLines(billId),
                        rs.getDouble("total")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in BillRepository.findAll: " + e.getMessage(), e);
        }

        return bills;
    }

    @Override
    public void deleteById(Long id) {
        String deleteItemsSql = "DELETE FROM bill_items WHERE bill_id = ?";
        String deleteBillSql = "DELETE FROM bills WHERE id = ?";

        try (Connection c = database.getConnection()) {
            c.setAutoCommit(false);

            try (
                    PreparedStatement itemPs = c.prepareStatement(deleteItemsSql);
                    PreparedStatement billPs = c.prepareStatement(deleteBillSql)
            ) {
                itemPs.setLong(1, id);
                itemPs.executeUpdate();

                billPs.setLong(1, id);
                billPs.executeUpdate();

                c.commit();

            } catch (SQLException e) {
                c.rollback();
                throw new RuntimeException("Database error while deleting bill: " + e.getMessage(), e);
            } finally {
                c.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database connection error while deleting bill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SalesReportItem> getSalesData(String startDate, String endDate) {
        String sql = """
                SELECT item_code, SUM(quantity) AS quantity_sold,
                       SUM((unit_price * quantity) - ((unit_price * quantity) * discount / 100)) AS revenue
                FROM bill_items bi
                JOIN bills b ON bi.bill_id = b.id
                WHERE b.bill_date BETWEEN ? AND ?
                GROUP BY item_code
                """;

        List<SalesReportItem> result = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(LocalDate.parse(startDate)));
            ps.setDate(2, Date.valueOf(LocalDate.parse(endDate)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new SalesReportItem(
                            rs.getString("item_code"),
                            rs.getInt("quantity_sold"),
                            rs.getDouble("revenue")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in BillRepository.getSalesData: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    public List<RevenueReportItem> getRevenueData(String startDate, String endDate) {
        String sql = """
                SELECT item_code,
                       SUM((unit_price * quantity) - ((unit_price * quantity) * discount / 100)) AS revenue
                FROM bill_items bi
                JOIN bills b ON bi.bill_id = b.id
                WHERE b.bill_date BETWEEN ? AND ?
                GROUP BY item_code
                """;

        List<RevenueReportItem> result = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(LocalDate.parse(startDate)));
            ps.setDate(2, Date.valueOf(LocalDate.parse(endDate)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new RevenueReportItem(
                            rs.getString("item_code"),
                            rs.getDouble("revenue")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error in BillRepository.getRevenueData: " + e.getMessage(), e);
        }

        return result;
    }

    private List<BillLine> findBillLines(long billId) {
        String sql = """
                SELECT item_code, item_name, quantity, unit_price, discount
                FROM bill_items
                WHERE bill_id = ?
                """;

        List<BillLine> lines = new ArrayList<>();

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, billId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add(new BillLine(
                            rs.getString("item_code"),
                            rs.getString("item_name"),
                            rs.getDouble("unit_price"),
                            rs.getInt("quantity"),
                            rs.getDouble("discount")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error while reading bill items: " + e.getMessage(), e);
        }

        return lines;
    }
}