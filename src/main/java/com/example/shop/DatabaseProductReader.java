package com.example.shop;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
@Service
public class DatabaseProductReader implements ProductReader {
    private final ProductMapper products;
    public DatabaseProductReader(ProductMapper products) { this.products = products; }
    public Product find(long id) {
        Product result = products.find(id);
        if (result == null) throw new BusinessException(HttpStatus.NOT_FOUND, "商品不存在");
        return result;
    }
}
