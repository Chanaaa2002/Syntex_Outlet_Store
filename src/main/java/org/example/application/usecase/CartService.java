package org.example.application.usecase;

import org.example.application.ports.in.CartUseCase;
import org.example.application.ports.out.DiscountRepository;
import org.example.application.ports.out.ItemRepository;
import org.example.application.ports.out.BatchRepository;
import org.example.domain.model.Batch;
import org.example.domain.model.CartItem;
import org.example.domain.model.Item;

import java.util.*;

public class CartService implements CartUseCase {
    private final ItemRepository items;
    private final DiscountRepository discounts;
    private final BatchRepository batches; // NEW

    private final Map<String, CartItem> cart = new LinkedHashMap<>();

    public CartService(ItemRepository items, DiscountRepository discounts, BatchRepository batches) {
        this.items = items;
        this.discounts = discounts;
        this.batches = batches;
    }

    @Override
    public void add(String code, int qty) {
        Item i = items.findByCode(code).orElseThrow(() -> new RuntimeException("item not found"));
        double pct = bestPercentForItem(code); // 0 if none
        CartItem existing = cart.get(code);
        int newQty = (existing == null ? 0 : existing.getQty()) + qty;
        cart.put(code, new CartItem(i.getCode(), i.getName(), i.getPrice(), newQty, pct));
    }

    @Override public void remove(String code) { cart.remove(code); }
    @Override public void clear() { cart.clear(); }
    @Override public List<CartItem> items() { return new ArrayList<>(cart.values()); }

    private double bestPercentForItem(String itemCode) {
        double best = 0.0;
        // use only batches that still have available qty (your repo already has a helper for this)
        for (Batch b : batches.findByItemCodeOrderByExpiry(itemCode)) {
            Double p = discounts.getBatchDiscount(b.getId());
            if (p != null && p > best) best = p;
        }
        return best;
    }
}
