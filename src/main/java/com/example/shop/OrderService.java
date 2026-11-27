package com.example.shop;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
@Service
public class OrderService {
    private final ProductMapper products;
    private final OrderMapper orders;
    private final ApplicationEventPublisher events;
    public OrderService(ProductMapper products, OrderMapper orders, ApplicationEventPublisher events) {
        this.products=products; this.orders=orders; this.events=events;
    }
    @Transactional
    public ShopOrder create(long productId, int quantity) {
        if (quantity <= 0) throw new BusinessException(HttpStatus.BAD_REQUEST, "数量必须为正数");
        Product product = products.find(productId);
        if (product == null) throw new BusinessException(HttpStatus.NOT_FOUND, "商品不存在");
        if (products.deduct(productId, quantity) != 1) {
            throw new BusinessException(HttpStatus.CONFLICT, "库存不足");
        }
        ShopOrder order = new ShopOrder(UUID.randomUUID().toString(), productId, product.name(),
            product.price(), quantity, product.price().multiply(BigDecimal.valueOf(quantity)),
            "CREATED", LocalDateTime.now());
        orders.insert(order);
        events.publishEvent(new ProductChanged(productId));
        return order;
    }
    public ShopOrder find(String id) {
        ShopOrder order = orders.find(id);
        if (order == null) throw new BusinessException(HttpStatus.NOT_FOUND, "订单不存在");
        return order;
    }
    @Transactional
    public void cancel(String id) {
        ShopOrder order = find(id);
        if (orders.markCancelled(id) != 1) {
            throw new BusinessException(HttpStatus.CONFLICT, "订单不能重复取消");
        }
        if (products.restore(order.productId(), order.quantity()) != 1) {
            throw new IllegalStateException("恢复库存失败");
        }
        events.publishEvent(new ProductChanged(order.productId()));
    }
    @Transactional
    public void updatePrice(long id, BigDecimal price) {
        if (price == null || price.signum() <= 0 || price.scale() > 2) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "金额需为正数且最多两位小数");
        }
        if (products.updatePrice(id, price) != 1) throw new BusinessException(HttpStatus.NOT_FOUND, "商品不存在");
        events.publishEvent(new ProductChanged(id));
    }
}
