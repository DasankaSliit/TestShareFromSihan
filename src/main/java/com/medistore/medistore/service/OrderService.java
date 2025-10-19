package com.medistore.medistore.service;

import com.medistore.medistore.dto.OrderCreateDTO;
import com.medistore.medistore.dto.OrderDTO;
import com.medistore.medistore.exception.BadRequestException;
import com.medistore.medistore.exception.NotFoundException;
import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.model.Order;
import com.medistore.medistore.model.OrderItem;
import com.medistore.medistore.model.User;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.repository.OrderItemRepository;
import com.medistore.medistore.repository.OrderRepository;
import com.medistore.medistore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final OrderItemRepository itemRepo;
    private final InventoryRepository inventoryRepo;
    private final UserRepository userRepo;

    // if you already have this property elsewhere, you can @Value it.
    private final int expiringSoonDays = 7;

    public OrderService(OrderRepository orderRepo,
                        OrderItemRepository itemRepo,
                        InventoryRepository inventoryRepo,
                        UserRepository userRepo) {
        this.orderRepo = orderRepo;
        this.itemRepo = itemRepo;
        this.inventoryRepo = inventoryRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public OrderDTO createOrder(OrderCreateDTO dto) {
        if (dto.items == null || dto.items.isEmpty()) {
            throw new BadRequestException("Order must include at least one item.");
        }

        // Reference the user (does not hit DB yet)
        User user = userRepo.getReferenceById(dto.userId);

        // Validate stock first to avoid partial updates
        for (OrderCreateDTO.Item i : dto.items) {
            Inventory inv = inventoryRepo.findById(i.inventoryId)
                    .orElseThrow(() -> new BadRequestException("Inventory not found: " + i.inventoryId));

            if (i.quantity <= 0) {
                throw new BadRequestException("Quantity must be > 0");
            }
            if (inv.getStock() < i.quantity) {
                throw new BadRequestException("Insufficient stock for " + inv.getName()
                        + " (have " + inv.getStock() + ", need " + i.quantity + ")");
            }
        }

        // Create order + items & update stock atomically
        Order order = new Order();
        order.setUser(user);
        order.setCreatedAt(java.time.LocalDateTime.now());
        order.setTotal(BigDecimal.ZERO);

        List<OrderItem> items = new ArrayList<>();

        for (OrderCreateDTO.Item i : dto.items) {
            Inventory inv = inventoryRepo.findById(i.inventoryId).orElseThrow();

            // unit price from inventory
            BigDecimal unitPrice = inv.getPrice() == null ? BigDecimal.ZERO : inv.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(i.quantity));

            // create item
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setInventory(inv);
            oi.setQuantity(i.quantity);
            oi.setUnitPrice(unitPrice);
            oi.setLineTotal(lineTotal);
            items.add(oi);

            // decrease stock
            inv.setStock(inv.getStock() - i.quantity);

            // keep status consistent (assuming your Inventory entity has this helper)
            inv.recalcStatus(LocalDate.now(), expiringSoonDays);

            inventoryRepo.save(inv);
        }

        order.setItems(items);
        // compute order total
        order.setTotal(items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // save order cascade (or save order then items)
        Order saved = orderRepo.save(order);
        itemRepo.saveAll(items);

        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> list() {
        return orderRepo.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public OrderDTO get(Long id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
        return toDTO(order);
    }

    /* ---------- mapping ---------- */

    private OrderDTO toDTO(Order e) {
        OrderDTO d = new OrderDTO();
        d.id = e.getId();
        d.userId = e.getUser() != null ? e.getUser().getId() : null;
        d.createdAt = e.getCreatedAt();
        d.total = e.getTotal();

        d.items = e.getItems() == null ? List.of() : e.getItems().stream().map(oi -> {
            OrderDTO.Item di = new OrderDTO.Item();
            di.id = oi.getId();
            di.inventoryId = oi.getInventory() != null ? oi.getInventory().getId() : null;
            if (oi.getInventory() != null) {
                di.inventoryCode = oi.getInventory().getMedicineCode();
                di.inventoryName = oi.getInventory().getName();
            }
            di.quantity = oi.getQuantity();
            di.unitPrice = oi.getUnitPrice();
            di.lineTotal = oi.getLineTotal();
            return di;
        }).toList();

        return d;
    }
}

