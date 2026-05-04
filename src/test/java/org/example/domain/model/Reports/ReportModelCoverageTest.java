package org.example.domain.model.Reports;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Report Model Coverage Tests")
class ReportModelCoverageTest {

    @Test
    @DisplayName("Should cover RevenueReportItem methods")
    void shouldCoverRevenueReportItemMethods() {
        RevenueReportItem item = new RevenueReportItem("APPLE001", 500.00);

        assertThat(item.getItemCode()).isEqualTo("APPLE001");
        assertThat(item.getRevenue()).isEqualTo(500.00);
        assertThat(item.toString()).contains("APPLE001").contains("500.0");
    }

    @Test
    @DisplayName("Should cover SalesReportItem getters setters and toString")
    void shouldCoverSalesReportItemGettersSettersAndToString() {
        SalesReportItem item = new SalesReportItem("MILK001", 5, 1250.00);

        assertThat(item.getItemCode()).isEqualTo("MILK001");
        assertThat(item.getQuantitySold()).isEqualTo(5);
        assertThat(item.getRevenue()).isEqualTo(1250.00);

        item.setItemCode("MILK002");
        item.setQuantitySold(10);
        item.setRevenue(2500.00);

        assertThat(item.getItemCode()).isEqualTo("MILK002");
        assertThat(item.getQuantitySold()).isEqualTo(10);
        assertThat(item.getRevenue()).isEqualTo(2500.00);
        assertThat(item.toString()).contains("MILK002").contains("10").contains("2500.0");
    }

    @Test
    @DisplayName("Should cover StockByBatchReportItem methods")
    void shouldCoverStockByBatchReportItemMethods() {
        StockByBatchReportItem item = new StockByBatchReportItem("BREAD001", "BATCH001", 40);

        assertThat(item.getItemCode()).isEqualTo("BREAD001");
        assertThat(item.getBatchId()).isEqualTo("BATCH001");
        assertThat(item.getQuantity()).isEqualTo(40);
        assertThat(item.toString()).contains("BREAD001").contains("BATCH001").contains("40");
    }

    @Test
    @DisplayName("Should cover StockItem getters setters and toString")
    void shouldCoverStockItemGettersSettersAndToString() {
        StockItem item = new StockItem("RICE001", "Rice Pack", 10, 5, 50);

        assertThat(item.getItemCode()).isEqualTo("RICE001");
        assertThat(item.getName()).isEqualTo("Rice Pack");
        assertThat(item.getQtyShelf()).isEqualTo(10);
        assertThat(item.getQtyStore()).isEqualTo(5);
        assertThat(item.getQtyMain()).isEqualTo(50);

        item.setItemCode("RICE002");
        item.setName("Red Rice");
        item.setQtyShelf(20);
        item.setQtyStore(15);
        item.setQtyMain(100);

        assertThat(item.getItemCode()).isEqualTo("RICE002");
        assertThat(item.getName()).isEqualTo("Red Rice");
        assertThat(item.getQtyShelf()).isEqualTo(20);
        assertThat(item.getQtyStore()).isEqualTo(15);
        assertThat(item.getQtyMain()).isEqualTo(100);
        assertThat(item.toString()).contains("RICE002").contains("Red Rice").contains("20").contains("15").contains("100");
    }

    @Test
    @DisplayName("Should cover StockMovementReportItem getters and setters")
    void shouldCoverStockMovementReportItemGettersAndSetters() {
        StockMovementReportItem item = new StockMovementReportItem(
                "TEA001",
                "MAIN_STORE",
                "SHELF",
                20,
                "2026-05-01"
        );

        assertThat(item.getItemCode()).isEqualTo("TEA001");
        assertThat(item.getFromLocation()).isEqualTo("MAIN_STORE");
        assertThat(item.getToLocation()).isEqualTo("SHELF");
        assertThat(item.getQuantityMoved()).isEqualTo(20);
        assertThat(item.getDate()).isEqualTo("2026-05-01");

        item.setItemCode("TEA002");
        item.setFromLocation("MAIN_STORE");
        item.setToLocation("WEBSITE");
        item.setQuantityMoved(35);
        item.setDate("2026-05-02");

        assertThat(item.getItemCode()).isEqualTo("TEA002");
        assertThat(item.getFromLocation()).isEqualTo("MAIN_STORE");
        assertThat(item.getToLocation()).isEqualTo("WEBSITE");
        assertThat(item.getQuantityMoved()).isEqualTo(35);
        assertThat(item.getDate()).isEqualTo("2026-05-02");
    }
}