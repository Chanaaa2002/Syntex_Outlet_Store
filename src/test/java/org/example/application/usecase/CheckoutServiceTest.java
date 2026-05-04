package org.example.application.usecase;

import org.example.application.ports.out.BillRepository;
import org.example.application.ports.out.StockRepository;
import org.example.domain.enums.StockLocation;
import org.example.domain.model.Bill;
import org.example.domain.model.CartItem;
import org.example.domain.model.Receipt;
import org.example.domain.model.Reports.RevenueReportItem;
import org.example.domain.model.Reports.SalesReportItem;
import org.example.domain.model.Reports.StockItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CheckoutService Tests")
class CheckoutServiceTest {

    @Test
    @DisplayName("Should create receipt and save bill during checkout")
    void shouldCreateReceiptAndSaveBillDuringCheckout() {
        FakeBillRepository billRepository = new FakeBillRepository();
        CheckoutService checkoutService = new CheckoutService(billRepository);

        List<CartItem> cartItems = List.of(
                new CartItem("APPLE001", "Red Apple", 100.00, 2, 10.0),
                new CartItem("MILK001", "Fresh Milk", 250.00, 1, 0.0)
        );

        Receipt receipt = checkoutService.checkout(101, cartItems);

        assertThat(receipt).isNotNull();
        assertThat(receipt.getId()).isGreaterThan(0);
        assertThat(receipt.getUserId()).isEqualTo(101);
        assertThat(receipt.getItems()).hasSize(2);
        assertThat(receipt.getTotal()).isEqualTo(430.00);

        assertThat(billRepository.savedBills).hasSize(1);

        Bill savedBill = billRepository.savedBills.get(0);
        assertThat(savedBill.getUserId()).isEqualTo(101);
        assertThat(savedBill.getLines()).hasSize(2);
        assertThat(savedBill.getTotal()).isEqualTo(430.00);
        assertThat(savedBill.getBillDate()).isEqualTo(receipt.getReceiptDate());
    }

    @Test
    @DisplayName("Should reject null cart during checkout")
    void shouldRejectNullCartDuringCheckout() {
        FakeBillRepository billRepository = new FakeBillRepository();
        CheckoutService checkoutService = new CheckoutService(billRepository);

        assertThatThrownBy(() -> checkoutService.checkout(101, null))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Cart cannot be empty during checkout");

        assertThat(billRepository.savedBills).isEmpty();
    }

    @Test
    @DisplayName("Should reject empty cart during checkout")
    void shouldRejectEmptyCartDuringCheckout() {
        FakeBillRepository billRepository = new FakeBillRepository();
        CheckoutService checkoutService = new CheckoutService(billRepository);

        assertThatThrownBy(() -> checkoutService.checkout(101, List.of()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Cart cannot be empty during checkout");

        assertThat(billRepository.savedBills).isEmpty();
    }

    @Test
    @DisplayName("Should reject null bill repository")
    void shouldRejectNullBillRepository() {
        assertThatThrownBy(() -> new CheckoutService(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("BillRepository cannot be null");
    }

    @Test
    @DisplayName("Should reduce shelf stock during normal checkout")
    void shouldReduceShelfStockDuringNormalCheckout() {
        FakeBillRepository billRepository = new FakeBillRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();

        stockRepository.updateStock("APPLE001", StockLocation.SHELF, 10);

        CheckoutService checkoutService = new CheckoutService(billRepository, stockRepository);

        List<CartItem> cartItems = List.of(
                new CartItem("APPLE001", "Red Apple", 100.00, 3, 0.0)
        );

        Receipt receipt = checkoutService.checkout(101, cartItems);

        assertThat(receipt).isNotNull();
        assertThat(stockRepository.getQty("APPLE001", StockLocation.SHELF)).isEqualTo(7);
        assertThat(billRepository.savedBills).hasSize(1);
    }

    @Test
    @DisplayName("Should reduce website stock during online checkout")
    void shouldReduceWebsiteStockDuringOnlineCheckout() {
        FakeBillRepository billRepository = new FakeBillRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();

        stockRepository.updateStock("MILK001", StockLocation.WEBSITE, 8);

        CheckoutService checkoutService = new CheckoutService(billRepository, stockRepository);

        List<CartItem> cartItems = List.of(
                new CartItem("MILK001", "Fresh Milk", 250.00, 2, 0.0)
        );

        Receipt receipt = checkoutService.checkoutFromLocation(
                202,
                cartItems,
                StockLocation.WEBSITE
        );

        assertThat(receipt).isNotNull();
        assertThat(stockRepository.getQty("MILK001", StockLocation.WEBSITE)).isEqualTo(6);
        assertThat(billRepository.savedBills).hasSize(1);
    }

    @Test
    @DisplayName("Should reject checkout when stock is insufficient")
    void shouldRejectCheckoutWhenStockIsInsufficient() {
        FakeBillRepository billRepository = new FakeBillRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();

        stockRepository.updateStock("BREAD001", StockLocation.SHELF, 1);

        CheckoutService checkoutService = new CheckoutService(billRepository, stockRepository);

        List<CartItem> cartItems = List.of(
                new CartItem("BREAD001", "White Bread", 180.00, 5, 0.0)
        );

        assertThatThrownBy(() -> checkoutService.checkout(101, cartItems))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Insufficient stock for item: BREAD001");

        assertThat(stockRepository.getQty("BREAD001", StockLocation.SHELF)).isEqualTo(1);
        assertThat(billRepository.savedBills).isEmpty();
    }

    @Test
    @DisplayName("Should reject null stock location")
    void shouldRejectNullStockLocation() {
        FakeBillRepository billRepository = new FakeBillRepository();
        FakeStockRepository stockRepository = new FakeStockRepository();

        CheckoutService checkoutService = new CheckoutService(billRepository, stockRepository);

        List<CartItem> cartItems = List.of(
                new CartItem("APPLE001", "Red Apple", 100.00, 1, 0.0)
        );

        assertThatThrownBy(() -> checkoutService.checkoutFromLocation(101, cartItems, null))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Stock location cannot be null");

        assertThat(billRepository.savedBills).isEmpty();
    }

    static class FakeBillRepository implements BillRepository {

        private final List<Bill> savedBills = new ArrayList<>();

        @Override
        public Bill save(Bill bill) {
            savedBills.add(bill);
            return bill;
        }

        @Override
        public Optional<Bill> findById(Long id) {
            return savedBills.stream()
                    .filter(bill -> bill.getId() == id)
                    .findFirst();
        }

        @Override
        public List<Bill> findByUserId(int userId) {
            return savedBills.stream()
                    .filter(bill -> bill.getUserId() == userId)
                    .toList();
        }

        @Override
        public List<Bill> findAll() {
            return savedBills;
        }

        @Override
        public void deleteById(Long id) {
            savedBills.removeIf(bill -> bill.getId() == id);
        }

        @Override
        public List<SalesReportItem> getSalesData(String startDate, String endDate) {
            return List.of();
        }

        @Override
        public List<RevenueReportItem> getRevenueData(String startDate, String endDate) {
            return List.of();
        }
    }

    static class FakeStockRepository implements StockRepository {

        private final Map<String, Map<StockLocation, Integer>> stock = new HashMap<>();

        @Override
        public void add(String itemCode, StockLocation location, int quantity) {
            stock.putIfAbsent(itemCode, new HashMap<>());
            Map<StockLocation, Integer> locationStock = stock.get(itemCode);
            locationStock.put(location, locationStock.getOrDefault(location, 0) + quantity);
        }

        @Override
        public int getQty(String itemCode, StockLocation location) {
            return stock.getOrDefault(itemCode, Map.of())
                    .getOrDefault(location, 0);
        }

        @Override
        public void updateStock(String itemCode, StockLocation location, int quantity) {
            stock.putIfAbsent(itemCode, new HashMap<>());
            stock.get(itemCode).put(location, quantity);
        }

        @Override
        public int getStockLevel(String itemCode, StockLocation location) {
            return getQty(itemCode, location);
        }

        @Override
        public List<StockItem> getAllStockLevels() {
            return List.of();
        }

        @Override
        public List<StockItem> getStockByLocation(StockLocation location) {
            return List.of();
        }

        @Override
        public List<StockItem> getLowStockItems() {
            return List.of();
        }

        @Override
        public List<StockItem> getStockBelowThreshold(int threshold) {
            return List.of();
        }
    }
}