package org.example.infrastructure.persistence;

import org.example.application.ports.out.BatchRepository;
import org.example.domain.model.Batch;
import org.example.domain.model.Reports.StockByBatchReportItem;
import org.example.infrastructure.config.Database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class DatabaseBatchRepository implements BatchRepository {
    private final Database database;

    // In-memory fallback
    private volatile boolean useInMemory = false;
    private final Map<Long, Batch> inMemoryBatches = new ConcurrentHashMap<>();
    private String tableName = null; // resolved table name (batches or batch)
    // cache of table -> set of column names (lowercase)
    private final Map<String, Set<String>> tableColumns = new ConcurrentHashMap<>();

    public DatabaseBatchRepository(Database database) {
        this.database = database;
    }

    // Ensure the set of columns for a given table is cached
    private void ensureColumnsForTable(String table) {
        if (table == null) return;
        if (tableColumns.containsKey(table)) return;
        Set<String> cols = new HashSet<>();
        try (Connection c = database.getConnection()) {
            DatabaseMetaData md = c.getMetaData();
            try (ResultSet rs = md.getColumns(c.getCatalog(), null, table, "%")) {
                while (rs.next()) {
                    String col = rs.getString("COLUMN_NAME");
                    if (col != null) cols.add(col.toLowerCase(Locale.ROOT));
                }
            }
        } catch (SQLException e) {
            // ignore - leave empty set
        }
        tableColumns.put(table, cols);
    }

    // Return the name of the qty column that exists for the table, if any
    private String findQtyColumn(String table) {
        if (table == null) return null;
        ensureColumnsForTable(table);
        Set<String> cols = tableColumns.getOrDefault(table, Collections.emptySet());
        if (cols.contains("qty_available")) return "qty_available";
        if (cols.contains("qty_availabe")) return "qty_availabe";
        return null;
    }

    // Resolve actual table name if exists ('batches' preferred, fallback to 'batch')
    private synchronized void resolveTableNameIfNeeded() {
        if (tableName != null) return;
        try (Connection c = database.getConnection()) {
            DatabaseMetaData md = c.getMetaData();
            try (ResultSet rs = md.getTables(c.getCatalog(), null, "%", new String[]{"TABLE"})) {
                boolean foundBatches = false;
                boolean foundBatch = false;
                while (rs.next()) {
                    String t = rs.getString("TABLE_NAME");
                    if (t == null) continue;
                    String lower = t.toLowerCase(Locale.ROOT);
                    if (lower.equals("batches")) foundBatches = true;
                    if (lower.equals("batch")) foundBatch = true;
                }
                if (foundBatches && foundBatch) {
                    // Prefer the table with actual rows (in case an empty 'batches' was created)
                    try {
                        long cntBatches = 0;
                        long cntBatch = 0;
                        try (Statement st = c.createStatement()) {
                            try (ResultSet r1 = st.executeQuery("SELECT COUNT(*) FROM batches")) { if (r1.next()) cntBatches = r1.getLong(1); }
                            try (ResultSet r2 = st.executeQuery("SELECT COUNT(*) FROM batch")) { if (r2.next()) cntBatch = r2.getLong(1); }
                        }
                        if (cntBatches >= cntBatch) tableName = "batches"; else tableName = "batch";
                    } catch (SQLException ex) {
                        // fallback to prefer 'batches'
                        tableName = "batches";
                    }
                } else if (foundBatches) tableName = "batches";
                else if (foundBatch) tableName = "batch";
                // populate column cache for resolved table
                if (tableName != null) {
                    ensureColumnsForTable(tableName);
                }
            }
        } catch (SQLException e) {
            // ignore — we'll handle missing table elsewhere
        }
    }

    // Try to apply schema.sql from resources if available. This helps developers quickly create the DB when missing.
    private void tryApplySchemaFromResource() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
            if (in == null) return; // no bundled schema available
            String sql = new String(in.readAllBytes());
            // Split statements by ';' and execute each non-empty trimmed statement.
            String[] statements = sql.split(";");
            try (Connection c = database.getConnection(); Statement st = c.createStatement()) {
                for (String stmt : statements) {
                    String s = stmt.trim();
                    if (s.isEmpty()) continue;
                    // Skip SQL comments lines starting with --
                    if (s.startsWith("--")) continue;
                    try {
                        st.execute(s);
                    } catch (SQLException ex) {
                        // Log and continue: some statements may fail (e.g., duplicate keys on repeated runs)
                        System.out.println("Failed to execute schema statement: " + ex.getMessage());
                    }
                }
                System.out.println("Applied schema.sql from resources (if statements succeeded).");
            } catch (SQLException e) {
                System.out.println("Failed to apply schema.sql: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("Failed to read bundled schema.sql: " + e.getMessage());
        }
    }

    // Ensure the essential `batches` table exists. If it doesn't, attempt to create a minimal compatible table.
    private void ensureBatchesTableExists() throws SQLException {
        String createSql = "CREATE TABLE IF NOT EXISTS batches (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "item_code VARCHAR(50) NOT NULL, " +
                "purchased_on DATE NOT NULL, " +
                "qty_initial INT NOT NULL, " +
                "qty_available INT NOT NULL, " +
                "expires_on DATE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Connection c = database.getConnection(); Statement st = c.createStatement()) {
            st.execute(createSql);
        }
    }

    // Build a helpful instruction string telling the user how to run the bundled schema.sql locally
    private String buildSchemaApplyInstructions() {
        String defaultCmd = "mysql -u <user> -p < path/to/schema.sql";
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) return defaultCmd;
            java.util.Properties props = new java.util.Properties();
            props.load(in);
            String user = props.getProperty("db.username", "<user>");
            return String.format("Run: mysql -u %s -p < <project-root>/src/main/resources/schema.sql (adjust user/password/host as needed)", user);
        } catch (Exception e) {
            return defaultCmd;
        }
    }

    private boolean isTableMissing(SQLException e) {
        if (e == null) return false;
        String msg = e.getMessage();
        if (msg == null) return false;
        return msg.contains("doesn't exist") || msg.toLowerCase().contains("does not exist") || msg.toLowerCase().contains("unknown table") || msg.toLowerCase().contains("no such table");
    }


    private synchronized void tryMigrateInMemoryToDb() {
        if (!useInMemory) return;
        // If we previously switched to in-memory but there are no in-memory entries, still probe the DB
        resolveTableNameIfNeeded();
        if (tableName == null) {
            // table still not present
            return;
        }
        // If table exists and no in-memory entries, just switch back to DB-only mode
        if (inMemoryBatches.isEmpty()) {
            // Quick test query to ensure table is usable
            String testSql = "SELECT 1 FROM " + tableName + " LIMIT 1";
            try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(testSql); ResultSet rs = ps.executeQuery()) {
                // table is queryable, switch back
                useInMemory = false;
                return;
            } catch (SQLException e) {
                // table not ready yet
                return;
            }
        }

        // Migrate entries
        String sql = "INSERT INTO " + tableName + " (item_code, purchased_on, qty_initial, qty_available, expires_on) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (Batch b : new ArrayList<>(inMemoryBatches.values())) {
                try {
                    ps.setString(1, b.getItemCode());
                    ps.setDate(2, b.getPurchasedOn() == null ? null : Date.valueOf(b.getPurchasedOn()));
                    ps.setInt(3, b.getQtyInitial());
                    ps.setInt(4, b.getQtyAvailable());
                    ps.setDate(5, b.getExpiresOn() == null ? null : Date.valueOf(b.getExpiresOn()));
                    ps.executeUpdate();
                    try (ResultSet gk = ps.getGeneratedKeys()) {
                        if (gk.next()) {
                            // generated id available (ignored here), remove in-memory entry
                            inMemoryBatches.remove(b.getId());
                        } else {
                            // no generated key; still remove the in-memory entry
                            inMemoryBatches.remove(b.getId());
                        }
                    }
                } catch (SQLException ex) {
                    System.out.println("Failed to migrate batch id=" + b.getId() + " : " + ex.getMessage());
                    // continue with next
                }
            }
            useInMemory = false;
        } catch (SQLException e) {
            System.out.println("Migration failed: " + e.getMessage());
        }
    }

    @Override
    public Batch save(Batch batch) {
        // If previously in-memory, try to migrate now before saving
        if (useInMemory) tryMigrateInMemoryToDb();

        if (useInMemory) {
            inMemoryBatches.put(batch.getId(), batch);
            return batch;
        }

        resolveTableNameIfNeeded();
        String target = tableName != null ? tableName : "batches"; // fallback

        try (Connection c = database.getConnection()) {
            if (batch.getId() == 0L) {
                // Insert without id, let DB generate AUTO_INCREMENT id
                String sql = "INSERT INTO " + target + " (item_code, purchased_on, qty_initial, qty_available, expires_on) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, batch.getItemCode());
                    ps.setDate(2, batch.getPurchasedOn() == null ? null : Date.valueOf(batch.getPurchasedOn()));
                    ps.setInt(3, batch.getQtyInitial());
                    ps.setInt(4, batch.getQtyAvailable());
                    ps.setDate(5, batch.getExpiresOn() == null ? null : Date.valueOf(batch.getExpiresOn()));
                    ps.executeUpdate();
                    try (ResultSet gk = ps.getGeneratedKeys()) {
                        if (gk.next()) {
                            long newId = gk.getLong(1);
                            return new Batch(newId, batch.getItemCode(), batch.getPurchasedOn(), batch.getQtyInitial(), batch.getQtyAvailable(), batch.getExpiresOn());
                        } else {
                            // No generated key — fallback to returning batch as-is
                            return batch;
                        }
                    }
                }
            } else {
                String sql = "INSERT INTO " + target + " (id, item_code, purchased_on, qty_initial, qty_available, expires_on) " +
                        "VALUES (?, ?, ?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE item_code = VALUES(item_code), purchased_on = VALUES(purchased_on), qty_initial = VALUES(qty_initial), qty_available = VALUES(qty_available), expires_on = VALUES(expires_on)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setLong(1, batch.getId());
                    ps.setString(2, batch.getItemCode());
                    ps.setDate(3, batch.getPurchasedOn() == null ? null : Date.valueOf(batch.getPurchasedOn()));
                    ps.setInt(4, batch.getQtyInitial());
                    ps.setInt(5, batch.getQtyAvailable());
                    ps.setDate(6, batch.getExpiresOn() == null ? null : Date.valueOf(batch.getExpiresOn()));
                    ps.executeUpdate();
                    return batch;
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.save: " + e.getMessage());
            if (isTableMissing(e)) {
                System.out.println("Batches table missing — attempting to create it and retry save...");
                try {
                    ensureBatchesTableExists();
                    // Retry save once
                    try (Connection c2 = database.getConnection()) {
                        if (batch.getId() == 0L) {
                            String sql = "INSERT INTO batches (item_code, purchased_on, qty_initial, qty_available, expires_on) VALUES (?, ?, ?, ?, ?)";
                            try (PreparedStatement ps2 = c2.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                                ps2.setString(1, batch.getItemCode());
                                ps2.setDate(2, batch.getPurchasedOn() == null ? null : Date.valueOf(batch.getPurchasedOn()));
                                ps2.setInt(3, batch.getQtyInitial());
                                ps2.setInt(4, batch.getQtyAvailable());
                                ps2.setDate(5, batch.getExpiresOn() == null ? null : Date.valueOf(batch.getExpiresOn()));
                                ps2.executeUpdate();
                                try (ResultSet gk = ps2.getGeneratedKeys()) {
                                    if (gk.next()) {
                                        long newId = gk.getLong(1);
                                        return new Batch(newId, batch.getItemCode(), batch.getPurchasedOn(), batch.getQtyInitial(), batch.getQtyAvailable(), batch.getExpiresOn());
                                    } else {
                                        return batch;
                                    }
                                }
                            }
                        } else {
                            String sql = "INSERT INTO batches (id, item_code, purchased_on, qty_initial, qty_available, expires_on) VALUES (?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE item_code = VALUES(item_code), purchased_on = VALUES(purchased_on), qty_initial = VALUES(qty_initial), qty_available = VALUES(qty_available), expires_on = VALUES(expires_on)";
                            try (PreparedStatement ps2 = c2.prepareStatement(sql)) {
                                ps2.setLong(1, batch.getId());
                                ps2.setString(2, batch.getItemCode());
                                ps2.setDate(3, batch.getPurchasedOn() == null ? null : Date.valueOf(batch.getPurchasedOn()));
                                ps2.setInt(4, batch.getQtyInitial());
                                ps2.setInt(5, batch.getQtyAvailable());
                                ps2.setDate(6, batch.getExpiresOn() == null ? null : Date.valueOf(batch.getExpiresOn()));
                                ps2.executeUpdate();
                                return batch;
                            }
                        }
                    }
                } catch (SQLException ex2) {
                    String hint = buildSchemaApplyInstructions();
                    System.out.println("Failed to create batches table or retry save: " + ex2.getMessage());
                    useInMemory = true; // fallback
                    throw new RuntimeException("Database error in BatchRepository.save: " + ex2.getMessage() + ".\n" + hint, ex2);
                }
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Batch> findById(Long id) {
        // If we are in in-memory fallback, try migrating now that the DB may be available again
        if (useInMemory) tryMigrateInMemoryToDb();
        if (useInMemory) return Optional.ofNullable(inMemoryBatches.get(id));

        resolveTableNameIfNeeded();
        String target = tableName != null ? tableName : "batches";
        String sql = "SELECT * FROM " + target + " WHERE id = ?";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToBatch(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.findById: " + e.getMessage());
            if (isTableMissing(e)) {
                // try alternate singular table name
                try {
                    String altTarget = "batch";
                    String altSql = "SELECT * FROM " + altTarget + " WHERE id = ?";
                    try (Connection c2 = database.getConnection(); PreparedStatement ps2 = c2.prepareStatement(altSql)) {
                        ps2.setLong(1, id);
                        try (ResultSet rs2 = ps2.executeQuery()) {
                            if (rs2.next()) return Optional.of(mapRowToBatch(rs2));
                        }
                    }
                } catch (SQLException ex2) {
                    System.out.println("Alternate table lookup failed: " + ex2.getMessage());
                }

                useInMemory = true;
                return Optional.ofNullable(inMemoryBatches.get(id));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Batch> findByItemCodeOrderByExpiry(String itemCode) {
        // First, try to query the DB directly. If the DB is unavailable or table is missing, fall back to in-memory.
        resolveTableNameIfNeeded();
        String target = tableName != null ? tableName : "batches";
        String qtyCol = findQtyColumn(target);
        String sql;
        if (qtyCol != null) {
            sql = "SELECT * FROM " + target + " WHERE item_code = ? AND " + qtyCol + " > 0 ORDER BY (expires_on IS NULL), expires_on ASC";
        } else {
            sql = "SELECT * FROM " + target + " WHERE item_code = ? ORDER BY (expires_on IS NULL), expires_on ASC";
        }
        List<Batch> result = new ArrayList<>();
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, itemCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRowToBatch(rs));
            }
            // If the DB returned rows, return them even if we were previously in-memory
            if (!result.isEmpty()) return result;
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.findByItemCodeOrderByExpiry: " + e.getMessage());
            if (!isTableMissing(e)) throw new RuntimeException(e);
            // else fall through to try alternate table name or in-memory fallback
        }

        // Try alternate singular table name if DB query returned empty or had missing-table error
        try {
            String altTarget = "batch";
            String altSql = "SELECT * FROM " + altTarget + " WHERE item_code = ? AND (qty_available > 0 OR qty_availabe > 0) ORDER BY (expires_on IS NULL), expires_on ASC";
            try (Connection c2 = database.getConnection(); PreparedStatement ps2 = c2.prepareStatement(altSql)) {
                ps2.setString(1, itemCode);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    while (rs2.next()) result.add(mapRowToBatch(rs2));
                }
            }
            if (!result.isEmpty()) return result;
        } catch (SQLException ex2) {
            System.out.println("Alternate table lookup failed: " + ex2.getMessage());
        }

        // Finally, try in-memory fallback
        if (useInMemory) {
            List<Batch> out = new ArrayList<>();
            for (Batch b : inMemoryBatches.values()) if (itemCode.equals(b.getItemCode()) && b.getQtyAvailable() > 0) out.add(b);
            out.sort((a,b) -> {
                if (a.getExpiresOn() == null && b.getExpiresOn() == null) return 0;
                if (a.getExpiresOn() == null) return 1;
                if (b.getExpiresOn() == null) return -1;
                return a.getExpiresOn().compareTo(b.getExpiresOn());
            });
            return out;
        }

        return result;
    }

    @Override
    public List<Batch> findByItemCode(String itemCode) {
        // Try DB first, then alternate table name, then in-memory fallback
        resolveTableNameIfNeeded();
        String target = tableName != null ? tableName : "batches";
        String sql = "SELECT * FROM " + target + " WHERE item_code = ? ORDER BY id";
        List<Batch> result = new ArrayList<>();
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, itemCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRowToBatch(rs));
            }
            if (!result.isEmpty()) return result;
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.findByItemCode: " + e.getMessage());
            if (!isTableMissing(e)) throw new RuntimeException(e);
        }

        try {
            String altTarget = "batch";
            String altSql = "SELECT * FROM " + altTarget + " WHERE item_code = ? ORDER BY id";
            try (Connection c2 = database.getConnection(); PreparedStatement ps2 = c2.prepareStatement(altSql)) {
                ps2.setString(1, itemCode);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    while (rs2.next()) result.add(mapRowToBatch(rs2));
                }
            }
            if (!result.isEmpty()) return result;
        } catch (SQLException ex2) {
            System.out.println("Alternate table lookup failed: " + ex2.getMessage());
        }

        // in-memory fallback
        if (useInMemory) {
            List<Batch> out = new ArrayList<>();
            for (Batch b : inMemoryBatches.values()) if (itemCode.equals(b.getItemCode())) out.add(b);
            out.sort(Comparator.comparingLong(Batch::getId));
            return out;
        }

        return result;
    }

    @Override
    public List<Batch> findAll() {
        // Try DB first
        resolveTableNameIfNeeded();
        String target = tableName != null ? tableName : "batches";
        String sql = "SELECT * FROM " + target + " ORDER BY id";
        List<Batch> result = new ArrayList<>();
        try (Connection c = database.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) result.add(mapRowToBatch(rs));
            if (!result.isEmpty()) return result;
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.findAll: " + e.getMessage());
            if (!isTableMissing(e)) throw new RuntimeException(e);
        }

        // Try alternate singular table
        try {
            String altTarget = "batch";
            String altSql = "SELECT * FROM " + altTarget + " ORDER BY id";
            try (Connection c2 = database.getConnection(); PreparedStatement ps2 = c2.prepareStatement(altSql); ResultSet rs2 = ps2.executeQuery()) {
                while (rs2.next()) result.add(mapRowToBatch(rs2));
            }
            if (!result.isEmpty()) return result;
        } catch (SQLException ex2) {
            System.out.println("Alternate table lookup failed: " + ex2.getMessage());
        }

        // in-memory fallback
        if (useInMemory) return new ArrayList<>(inMemoryBatches.values());

        return result;
    }

    @Override
    public void deleteById(Long id) {
        if (useInMemory) { inMemoryBatches.remove(id); return; }
        String sql = "DELETE FROM batches WHERE id = ?";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.deleteById: " + e.getMessage());
            if (isTableMissing(e)) {
                System.out.println("Batches table missing — attempting to create it and retry delete...");
                try {
                    ensureBatchesTableExists();
                    // retry once
                    try (Connection c2 = database.getConnection(); PreparedStatement ps2 = c2.prepareStatement(sql)) {
                        ps2.setLong(1, id);
                        ps2.executeUpdate();
                        return;
                    }
                } catch (SQLException ex2) {
                    String hint = buildSchemaApplyInstructions();
                    System.out.println("Failed to create batches table or retry delete: " + ex2.getMessage());
                    useInMemory = true;
                    throw new RuntimeException("Database error in BatchRepository.deleteById: " + ex2.getMessage() + ".\n" + hint, ex2);
                }
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Long id, LocalDate purchasedOn, int qtyInitial, int qtyAvailable, LocalDate expiresOn) {
        if (useInMemory) {
            Batch existing = inMemoryBatches.get(id);
            if (existing != null) {
                Batch updated = new Batch(id, existing.getItemCode(), purchasedOn, qtyInitial, qtyAvailable, expiresOn);
                inMemoryBatches.put(id, updated);
            }
            return;
        }

        resolveTableNameIfNeeded();
        String target = tableName != null ? tableName : "batches";
        String qtyCol = findQtyColumn(target);
        if (qtyCol == null) qtyCol = "qty_available"; // fallback

        String sql = "UPDATE " + target + " SET purchased_on = ?, qty_initial = ?, " + qtyCol + " = ?, expires_on = ? WHERE id = ?";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, purchasedOn == null ? null : Date.valueOf(purchasedOn));
            ps.setInt(2, qtyInitial);
            ps.setInt(3, qtyAvailable);
            ps.setDate(4, expiresOn == null ? null : Date.valueOf(expiresOn));
            ps.setLong(5, id);
            int updated = ps.executeUpdate();
            // Immediately verify the written value using the same connection
            try (PreparedStatement psCheck = c.prepareStatement("SELECT " + qtyCol + " FROM " + target + " WHERE id = ?")) {
                psCheck.setLong(1, id);
                try (ResultSet rsCheck = psCheck.executeQuery()) {
                    if (rsCheck.next()) {
                        int dbAfter = rsCheck.getInt(1);
                        System.out.println("Post-update check: table=" + target + " id=" + id + " " + qtyCol + "=" + dbAfter);
                    } else {
                        System.out.println("Post-update check: table=" + target + " id=" + id + " not found");
                    }
                }
            } catch (SQLException ex) {
                System.out.println("Post-update verification failed: " + ex.getMessage());
            }
            if (updated == 0) {
                // Nothing updated — possibly table name mismatch or id not present
                // Try alternate singular/plural target if different
                String altTarget = target.equals("batches") ? "batch" : "batches";
                String altQty = findQtyColumn(altTarget);
                if (altQty == null) altQty = qtyCol;
                String altSql = "UPDATE " + altTarget + " SET purchased_on = ?, qty_initial = ?, " + altQty + " = ?, expires_on = ? WHERE id = ?";
                try (PreparedStatement ps2 = c.prepareStatement(altSql)) {
                    ps2.setDate(1, purchasedOn == null ? null : Date.valueOf(purchasedOn));
                    ps2.setInt(2, qtyInitial);
                    ps2.setInt(3, qtyAvailable);
                    ps2.setDate(4, expiresOn == null ? null : Date.valueOf(expiresOn));
                    ps2.setLong(5, id);
                    int upd2 = ps2.executeUpdate();
                    // Verify alternate update
                    try (PreparedStatement psCheck2 = c.prepareStatement("SELECT " + altQty + " FROM " + altTarget + " WHERE id = ?")) {
                        psCheck2.setLong(1, id);
                        try (ResultSet rsCheck2 = psCheck2.executeQuery()) {
                            if (rsCheck2.next()) {
                                int dbAfter2 = rsCheck2.getInt(1);
                                System.out.println("Post-update check (alt): table=" + altTarget + " id=" + id + " " + altQty + "=" + dbAfter2 + " (rowsUpdated=" + upd2 + ")");
                            } else {
                                System.out.println("Post-update check (alt): table=" + altTarget + " id=" + id + " not found (rowsUpdated=" + upd2 + ")");
                            }
                        }
                    } catch (SQLException ex) {
                        System.out.println("Post-update verification (alt) failed: " + ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.update: " + e.getMessage());
            if (isTableMissing(e)) {
                System.out.println("Batches table missing — attempting to create it and retry update...");
                try {
                    ensureBatchesTableExists();
                    // retry update once
                    try (Connection c2 = database.getConnection(); PreparedStatement ps2 = c2.prepareStatement(sql)) {
                        ps2.setDate(1, purchasedOn == null ? null : Date.valueOf(purchasedOn));
                        ps2.setInt(2, qtyInitial);
                        ps2.setInt(3, qtyAvailable);
                        ps2.setDate(4, expiresOn == null ? null : Date.valueOf(expiresOn));
                        ps2.setLong(5, id);
                        ps2.executeUpdate();
                        return;
                    }
                } catch (SQLException ex2) {
                    String hint = buildSchemaApplyInstructions();
                    System.out.println("Failed to create batches table or retry update: " + ex2.getMessage());
                    useInMemory = true;
                    throw new RuntimeException("Database error in BatchRepository.update: " + ex2.getMessage() + ".\n" + hint, ex2);
                }
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<StockByBatchReportItem> getStockByBatch() {
        if (useInMemory) {
            List<StockByBatchReportItem> out = new ArrayList<>();
            for (Batch b : inMemoryBatches.values()) if (b.getQtyAvailable() > 0) out.add(new StockByBatchReportItem(b.getItemCode(), String.valueOf(b.getId()), b.getQtyAvailable()));
            return out;
        }

        String target = tableName != null ? tableName : "batches";
        String qtyCol = findQtyColumn(target);
        String sql;
        if (qtyCol != null) sql = "SELECT * FROM " + target + " WHERE " + qtyCol + " > 0";
        else sql = "SELECT item_code, id, 0 AS qty_available FROM " + target + " WHERE 1=0"; // no qty column => no rows
        List<StockByBatchReportItem> result = new ArrayList<>();
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int qtyVal = 0;
                try {
                    if (rs.findColumn("qty_available") > 0) qtyVal = rs.getInt("qty_available");
                } catch (SQLException ex) {
                    try { qtyVal = rs.getInt("qty_availabe"); } catch (SQLException ex2) { qtyVal = 0; }
                }
                result.add(new StockByBatchReportItem(rs.getString("item_code"), String.valueOf(rs.getLong("id")), qtyVal));
            }
        } catch (SQLException e) {
            System.out.println("Database error in BatchRepository.getStockByBatch: " + e.getMessage());
            if (isTableMissing(e)) {
                // try alternate singular table name
                try {
                    String altSql = "SELECT * FROM batch WHERE (qty_available > 0 OR qty_availabe > 0)";
                    try (Connection c2 = database.getConnection(); PreparedStatement ps2 = c2.prepareStatement(altSql); ResultSet rs2 = ps2.executeQuery()) {
                        while (rs2.next()) {
                            result.add(new StockByBatchReportItem(rs2.getString("item_code"), String.valueOf(rs2.getLong("id")), rs2.getInt("qty_available")));
                        }
                    }
                    if (!result.isEmpty()) return result;
                } catch (SQLException ex2) {
                    System.out.println("Alternate table lookup failed: " + ex2.getMessage());
                }
                useInMemory = true;
                throw new RuntimeException("Database error in BatchRepository.getStockByBatch: " + e.getMessage(), e);
            }
            throw new RuntimeException(e);
        }
        return result;
    }

    private Batch mapRowToBatch(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String itemCode = rs.getString("item_code");
        Date purchased = rs.getDate("purchased_on");
        LocalDate purchasedOn = purchased == null ? null : purchased.toLocalDate();
        int qtyInitial = rs.getInt("qty_initial");
        int qtyAvailable = 0;
        try {
            if (rs.findColumn("qty_available") > 0) qtyAvailable = rs.getInt("qty_available");
        } catch (SQLException ex) {
            try { qtyAvailable = rs.getInt("qty_availabe"); } catch (SQLException ex2) { qtyAvailable = 0; }
        }
        Date exp = rs.getDate("expires_on");
        LocalDate expiresOn = exp == null ? null : exp.toLocalDate();
        return new Batch(id, itemCode, purchasedOn, qtyInitial, qtyAvailable, expiresOn);
    }

    // Diagnostic helper for debugging DB connectivity and table contents
    public String diagnostic(String itemCode) {
        StringBuilder sb = new StringBuilder();
        sb.append("Diagnostic run for itemCode=").append(itemCode).append("\n");
        try (Connection c = database.getConnection()) {
            sb.append("Catalog: ").append(c.getCatalog()).append("\n");
            DatabaseMetaData md = c.getMetaData();
            sb.append("DB Product: ").append(md.getDatabaseProductName()).append(" ").append(md.getDatabaseProductVersion()).append("\n");

            sb.append("Available tables:\n");
            try (ResultSet rs = md.getTables(c.getCatalog(), null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    String t = rs.getString("TABLE_NAME");
                    sb.append(" - ").append(t).append("\n");
                }
            }

            // Check counts and sums in both 'batches' and 'batch'
            String[] targets = new String[]{"batches", "batch"};
            for (String t : targets) {
                try {
                    String qtyCol = findQtyColumn(t);
                    String cntSql;
                    if (qtyCol != null) cntSql = "SELECT COUNT(*) AS c, COALESCE(SUM(" + qtyCol + "),0) AS total_available FROM " + t + (itemCode == null ? "" : " WHERE item_code='" + itemCode + "'");
                    else cntSql = "SELECT COUNT(*) AS c, 0 AS total_available FROM " + t + (itemCode == null ? "" : " WHERE item_code='" + itemCode + "'");
                     try (PreparedStatement ps = c.prepareStatement(cntSql); ResultSet rs = ps.executeQuery()) {
                         if (rs.next()) {
                             sb.append(String.format("Table %s: rows=%d, total_available=%d\n", t, rs.getInt("c"), rs.getInt("total_available")));
                         }
                     }
                 } catch (SQLException ex) {
                     sb.append(String.format("Table %s: error: %s\n", t, ex.getMessage()));
                 }
             }

         } catch (SQLException e) {
             sb.append("Connection error: ").append(e.getMessage()).append("\n");
         }
         return sb.toString();
     }

    @Override
    public int decreaseAvailable(Long id, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be positive");

        // If we previously fell back to in-memory, try migrating now to ensure DB is available
        if (useInMemory) tryMigrateInMemoryToDb();
        // If still using in-memory after migration attempt, fail — we must not silently accept non-persistent moves
        if (useInMemory) {
            throw new RuntimeException("Database unavailable — cannot persist stock move. Please run DB Check (Manager → 10).");
        }

         resolveTableNameIfNeeded();
         String target = tableName != null ? tableName : "batches";
         String qtyCol = findQtyColumn(target);
         if (qtyCol == null) qtyCol = "qty_available";

         String sql = "UPDATE " + target + " SET " + qtyCol + " = " + qtyCol + " - ? WHERE id = ? AND " + qtyCol + " >= ?";
         try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
             ps.setInt(1, amount);
             ps.setLong(2, id);
             ps.setInt(3, amount);
             int updated = ps.executeUpdate();
             if (updated == 0) {
                 // try alternate table
                 String altTarget = target.equals("batches") ? "batch" : "batches";
                 String altQty = findQtyColumn(altTarget);
                 if (altQty == null) altQty = qtyCol;
                 String altSql = "UPDATE " + altTarget + " SET " + altQty + " = " + altQty + " - ? WHERE id = ? AND " + altQty + " >= ?";
                 try (PreparedStatement ps2 = c.prepareStatement(altSql)) {
                     ps2.setInt(1, amount);
                     ps2.setLong(2, id);
                     ps2.setInt(3, amount);
                     int upd2 = ps2.executeUpdate();
                     if (upd2 == 0) {
                         // nothing updated => insufficient or not found
                         // read current value if present to provide better error
                         try (PreparedStatement psr = c.prepareStatement("SELECT " + altQty + " FROM " + altTarget + " WHERE id = ?")) {
                             psr.setLong(1, id);
                             try (ResultSet rs = psr.executeQuery()) {
                                if (rs.next()) {
                                    int current = rs.getInt(1);
                                    throw new RuntimeException("Insufficient stock in batch " + id + ". Available: " + current + ", required: " + amount);
                                }
                            }
                        } catch (SQLException ex) {
                            // ignore and fall through
                        }
                        throw new RuntimeException("Failed to decrease stock for batch " + id + "; insufficient or not found.");
                    }
                    // read back value
                    try (PreparedStatement psr = c.prepareStatement("SELECT " + altQty + " FROM " + altTarget + " WHERE id = ?")) {
                        psr.setLong(1, id);
                        try (ResultSet rs = psr.executeQuery()) {
                            if (rs.next()) return rs.getInt(1);
                        }
                    }
                }
            } else {
                // read back value from target
                try (PreparedStatement psr = c.prepareStatement("SELECT " + qtyCol + " FROM " + target + " WHERE id = ?")) {
                    psr.setLong(1, id);
                    try (ResultSet rs = psr.executeQuery()) {
                        if (rs.next()) return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new RuntimeException("Failed to decrease stock for batch " + id);
    }
}
