package com.example.shop;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
public class ShopController {
    private final ProductReader reader;
    private final ProductMapper products;
    private final OrderService service;
    public ShopController(ProductReader reader, ProductMapper products, OrderService service) {
        this.reader=reader; this.products=products; this.service=service;
    }
    public record CreateOrder(@NotNull @Positive Long productId, @NotNull @Positive Integer quantity) {}
    public record UpdatePrice(@NotNull @DecimalMin("0.01") @Digits(integer=8, fraction=2) BigDecimal price) {}
    public record Page<T>(List<T> items, int page, int size, long total) {}
    @GetMapping("/products/{id}")
    public Product product(@PathVariable long id) { return reader.find(id); }
    @GetMapping("/products")
    public Page<Product> products(@RequestParam(defaultValue="1") int page,
                                  @RequestParam(defaultValue="10") int size) {
        if (page < 1 || page > 100000 || size < 1 || size > 100) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "分页参数不合法");
        }
        return new Page<>(products.page((page-1)*size,size), page,size,products.count());
    }
    @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED)
    public ShopOrder create(@Valid @RequestBody CreateOrder body) {
        return service.create(body.productId(),body.quantity());
    }
    @GetMapping("/orders/{id}")
    public ShopOrder order(@PathVariable String id) { return service.find(id); }
    @PostMapping("/orders/{id}/cancel") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable String id) { service.cancel(id); }
    @PutMapping("/products/{id}/price") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void price(@PathVariable long id, @Valid @RequestBody UpdatePrice body) {
        service.updatePrice(id,body.price());
    }
}
