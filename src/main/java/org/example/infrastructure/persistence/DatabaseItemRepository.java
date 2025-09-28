package org.example.infrastructure.persistence;

import org.example.application.ports.out.ItemRepository;
import org.example.domain.model.Item;
import org.example.infrastructure.config.Database;

import java.sql.*;
import java.util.*;

public class DatabaseItemRepository implements ItemRepository {
    private final Database database;

    // Cached resolved column names for the items table
    private volatile boolean columnsResolved = false;
    private String colCode = null;
    private String colName = null;
    private String colPrice = null;
    private String colRestock = null;

    private Set<String> availableColumns = new HashSet<>();

    public DatabaseItemRepository(Database database) {
        this.database = database;
    }

    // Resolve which columns exist in the items table and map common candidates
    private synchronized void resolveColumnsIfNeeded() {
        if (columnsResolved) return;
        Set<String> cols = new HashSet<>();
        String catalog = null;

        try (Connection c = database.getConnection()) {
            try {
                catalog = c.getCatalog();
            } catch (SQLException ignore) { /* ignore */ }

            DatabaseMetaData md = c.getMetaData();
            try (ResultSet rs = md.getColumns(catalog, null, "items", null)) {
                while (rs.next()) {
                    String name = rs.getString("COLUMN_NAME");
                    if (name != null) cols.add(name.toLowerCase(Locale.ROOT));
                }
            } catch (SQLException e) {
                // ignore and try other ways
            }

            // If metadata didn't return columns, try information_schema
            if (cols.isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COLUMN_NAME FROM information_schema.columns WHERE table_schema = ? AND table_name = 'items'")) {
                    ps.setString(1, catalog != null ? catalog : c.getCatalog());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String name = rs.getString(1);
                            if (name != null) cols.add(name.toLowerCase(Locale.ROOT));
                        }
                    }
                } catch (SQLException e) {
                    // ignore
                }
            }

            // If still empty, try reading a sample row's ResultSetMetaData
            if (cols.isEmpty()) {
                try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT * FROM items LIMIT 1")) {
                    ResultSetMetaData rm = rs.getMetaData();
                    for (int i = 1; i <= rm.getColumnCount(); i++) {
                        String name = rm.getColumnName(i);
                        if (name != null) cols.add(name.toLowerCase(Locale.ROOT));
                    }
                } catch (SQLException e) {
                    // ignore
                }
            }

        } catch (SQLException e) {
            System.out.println("Warning: could not access DB to read items metadata: " + e.getMessage());
        }

        this.availableColumns = cols; // store actual columns

        colCode = choose(cols, Arrays.asList("code", "item_code", "sku", "id"));
        colName = choose(cols, Arrays.asList("name", "item_name", "title", "description"));
        colPrice = choose(cols, Arrays.asList("price", "unit_price", "cost", "amount"));
        colRestock = choose(cols, Arrays.asList("restock_level", "restock", "reorder_level", "min_stock"));

        // Diagnostic logging removed to avoid noisy console output during CLI interactions.
        // If you need to debug column detection, re-enable logging or use a logger at DEBUG level.
        // System.out.println("Resolved items columns: code=" + colCode + ", name=" + colName + ", price=" + colPrice + ", restock=" + colRestock);
        columnsResolved = true;
    }

    private String choose(Set<String> cols, List<String> candidates) {
        for (String c : candidates) if (cols.contains(c.toLowerCase(Locale.ROOT))) return c;
        return null;
    }

    @Override
    public Item save(Item item) {
        resolveColumnsIfNeeded();
        String codeVal = item.getCode() == null ? null : item.getCode().toUpperCase();

        // Build INSERT based on available columns
        List<String> insertCols = new ArrayList<>();
        List<String> placeholders = new ArrayList<>();
        List<Object> values = new ArrayList<>();

        if (colCode != null) { insertCols.add(colCode); placeholders.add("?"); values.add(codeVal); }
        if (colName != null) { insertCols.add(colName); placeholders.add("?"); values.add(item.getName()); }
        if (colPrice != null) { insertCols.add(colPrice); placeholders.add("?"); values.add(item.getPrice()); }
        if (colRestock != null) { insertCols.add(colRestock); placeholders.add("?"); values.add(item.getRestockLevel()); }

        // If no columns detected, fallback to the standard schema (code,name,price,restock_level)
        if (insertCols.isEmpty()) {
            insertCols = Arrays.asList("code","name","price","restock_level");
            placeholders = Arrays.asList("?","?","?","?");
            values = Arrays.asList(codeVal, item.getName(), item.getPrice(), item.getRestockLevel());
        }

        String insertSql = String.format("INSERT INTO items (%s) VALUES (%s) ON DUPLICATE KEY UPDATE %s",
                String.join(",", insertCols),
                String.join(",", placeholders),
                buildOnDuplicateUpdate(insertCols));

        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(insertSql)) {
            for (int i = 0; i < values.size(); i++) ps.setObject(i + 1, values.get(i));
            ps.executeUpdate();
            // Return normalized Item with uppercase code
            return new Item(codeVal != null ? codeVal : item.getCode(), item.getName(), item.getPrice(), item.getRestockLevel());
        } catch (SQLException e) {
            System.out.println("Database error in ItemRepository.save: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private String buildOnDuplicateUpdate(List<String> cols) {
        // Build update clause that sets each column = VALUES(column) for known columns
        List<String> updates = new ArrayList<>();
        for (String c : cols) {
            updates.add(String.format("%s = VALUES(%s)", c, c));
        }
        if (updates.isEmpty()) return "";
        return String.join(", ", updates);
    }

    @Override
    public Optional<Item> findByCode(String code) {
        resolveColumnsIfNeeded();
        if (code == null) return Optional.empty();
        String codeKey = code.toUpperCase(Locale.ROOT);

        // Choose the primary code column to query by (prefer resolved colCode, fallback list)
        String codeCol = colCode != null ? colCode : "code";
        List<String> fallbackCodeCols = Arrays.asList("item_code","code","sku","id");
        if (!fallbackCodeCols.contains(codeCol)) fallbackCodeCols = new ArrayList<>(fallbackCodeCols);

        List<String> codeColsToTry = new ArrayList<>();
        // only try columns that actually exist
        for (String candidate : codeColsToTry) if (availableColumns.contains(candidate.toLowerCase(Locale.ROOT))) {}
        // build from resolved + available
        if (colCode != null && availableColumns.contains(colCode.toLowerCase(Locale.ROOT))) codeColsToTry.add(colCode);
        for (String c : fallbackCodeCols) if (!codeColsToTry.contains(c) && availableColumns.contains(c.toLowerCase(Locale.ROOT))) codeColsToTry.add(c);

        // If no known code columns available, skip WHERE attempts and fallback to scan
        if (codeColsToTry.isEmpty()) {
            // fallback to scanning entire table
            try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM items"); ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData rm = rs.getMetaData();
                while (rs.next()) {
                    int idxCode = findColumnIndex(rm, Arrays.asList("code","item_code","sku","id"));
                    if (idxCode <= 0) continue;
                    String val = rs.getString(idxCode);
                    if (val != null && val.equalsIgnoreCase(codeKey)) {
                        int idxName = findColumnIndex(rm, Arrays.asList("name","item_name","title","description"));
                        int idxPrice = findColumnIndex(rm, Arrays.asList("price","unit_price","cost","amount"));
                        int idxRestock = findColumnIndex(rm, Arrays.asList("restock_level","restock","reorder_level","min_stock"));
                        String ccode = rs.getString(idxCode);
                        String nm = idxName > 0 ? rs.getString(idxName) : "";
                        double price = idxPrice > 0 ? rs.getDouble(idxPrice) : 0.0;
                        int restock = idxRestock > 0 ? rs.getInt(idxRestock) : 0;
                        return Optional.of(new Item(ccode, nm, price, restock));
                    }
                }
            } catch (SQLException e) {
                System.out.println("Database error while scanning items table: " + e.getMessage());
            }
            return Optional.empty();
        }

        for (String ccol : codeColsToTry) {
            String sql = String.format("SELECT * FROM items WHERE %s = ? LIMIT 1", ccol);
            try (Connection conn = database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codeKey);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) continue;
                    ResultSetMetaData rm = rs.getMetaData();
                    // locate columns by name (case-insensitive)
                    int idxCode = findColumnIndex(rm, Arrays.asList("code","item_code","sku","id"));
                    int idxName = findColumnIndex(rm, Arrays.asList("name","item_name","title","description"));
                    int idxPrice = findColumnIndex(rm, Arrays.asList("price","unit_price","cost","amount"));
                    int idxRestock = findColumnIndex(rm, Arrays.asList("restock_level","restock","reorder_level","min_stock"));

                    String ccode = idxCode > 0 ? rs.getString(idxCode) : rs.getString(1);
                    String nm = idxName > 0 ? rs.getString(idxName) : (rm.getColumnCount() >= 2 ? rs.getString(2) : "");
                    double price = idxPrice > 0 ? rs.getDouble(idxPrice) : 0.0;
                    int restock = idxRestock > 0 ? rs.getInt(idxRestock) : 0;
                    return Optional.of(new Item(ccode, nm, price, restock));
                }
            } catch (SQLException e) {
                // try next code column
                System.out.println("Database error while querying items with column '" + ccol + "': " + e.getMessage());
            }
        }

        return Optional.empty();
    }

    // helper: find column index in ResultSetMetaData matching any candidate names (case-insensitive)
    private int findColumnIndex(ResultSetMetaData rm, List<String> candidates) throws SQLException {
        int cols = rm.getColumnCount();
        for (int i = 1; i <= cols; i++) {
            String colName = rm.getColumnName(i);
            for (String cand : candidates) {
                if (colName != null && colName.equalsIgnoreCase(cand)) return i;
            }
        }
        return -1;
    }

    @Override
    public List<Item> findAll() {
        resolveColumnsIfNeeded();
        List<Item> result = new ArrayList<>();

        String codeCol = colCode != null ? colCode : "code";
        String sql = String.format("SELECT * FROM items ORDER BY %s", codeCol);
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData rm = rs.getMetaData();
            int idxCode = findColumnIndex(rm, Arrays.asList("code","item_code","sku","id"));
            int idxName = findColumnIndex(rm, Arrays.asList("name","item_name","title","description"));
            int idxPrice = findColumnIndex(rm, Arrays.asList("price","unit_price","cost","amount"));
            int idxRestock = findColumnIndex(rm, Arrays.asList("restock_level","restock","reorder_level","min_stock"));

            while (rs.next()) {
                String code = idxCode > 0 ? rs.getString(idxCode) : rs.getString(1);
                String name = idxName > 0 ? rs.getString(idxName) : (rm.getColumnCount() >= 2 ? rs.getString(2) : "");
                double price = idxPrice > 0 ? rs.getDouble(idxPrice) : 0.0;
                int restock = idxRestock > 0 ? rs.getInt(idxRestock) : 0;
                result.add(new Item(code, name, price, restock));
            }
            return result;
        } catch (SQLException e) {
            System.out.println("Database error in ItemRepository.findAll: " + e.getMessage());
            return result; // may be empty
        }
    }

    @Override
    public void deleteByCode(String code) {
        resolveColumnsIfNeeded();
        if (code == null) return;
        String codeCol = colCode != null ? colCode : "code";
        String sql = String.format("DELETE FROM items WHERE %s = ?", codeCol);
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code.toUpperCase(Locale.ROOT));
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Database error in ItemRepository.deleteByCode: " + e.getMessage());
        }
    }

    @Override
    public boolean existsByCode(String code) {
        resolveColumnsIfNeeded();
        if (code == null) return false;
        String codeCol = colCode != null ? colCode : "code";
        String sql = String.format("SELECT COUNT(*) FROM items WHERE %s = ?", codeCol);
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code.toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Database error in ItemRepository.existsByCode: " + e.getMessage());
            return false;
        }
        return false;
    }
}
