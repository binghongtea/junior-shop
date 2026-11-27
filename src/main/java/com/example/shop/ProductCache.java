package com.example.shop;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.*;
import org.springframework.context.annotation.*;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.*;
import org.springframework.http.HttpStatus;
@Service @Primary @Profile("redis")
public class ProductCache implements ProductReader {
    private static final Logger log = LoggerFactory.getLogger(ProductCache.class);
    private final ProductMapper products;
    private final StringRedisTemplate redis;
    private final ObjectMapper json;
    public ProductCache(ProductMapper products,StringRedisTemplate redis,ObjectMapper json) {
        this.products=products; this.redis=redis; this.json=json;
    }
    private String key(long id) { return "course:product:"+id; }
    public Product find(long id) {
        try {
            String cached=redis.opsForValue().get(key(id));
            if ("__NULL__".equals(cached)) throw new BusinessException(HttpStatus.NOT_FOUND,"商品不存在");
            if (cached!=null) return json.readValue(cached,Product.class);
        } catch (DataAccessException | JsonProcessingException ex) {
            log.warn("Cache read failed for product {}",id);
        }
        Product product=products.find(id);
        try {
            String value=product==null ? "__NULL__" : json.writeValueAsString(product);
            long ttl=product==null ? 30 : 120+ThreadLocalRandom.current().nextInt(30);
            redis.opsForValue().set(key(id),value,Duration.ofSeconds(ttl));
        } catch (DataAccessException | JsonProcessingException ex) {
            log.warn("Cache write failed for product {}",id);
        }
        if (product==null) throw new BusinessException(HttpStatus.NOT_FOUND,"商品不存在");
        return product;
    }
    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public void invalidate(ProductChanged event) {
        try { redis.delete(key(event.productId())); }
        catch (DataAccessException ex) { log.warn("Cache invalidation failed for product {}",event.productId()); }
    }
}
