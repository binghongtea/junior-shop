package com.example.shop;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
@Sql(scripts="/test-schema.sql",executionPhase=Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class OrderFlowTest {
    @Autowired OrderService service;
    @Autowired ProductMapper products;
    @Autowired JdbcTemplate db;
    @Autowired MockMvc mvc;
    @Autowired PlatformTransactionManager transactions;
    @Test void createAndCancel() {
        ShopOrder order=service.create(1,3);
        assertEquals(0,new java.math.BigDecimal("299.70").compareTo(order.total()));
        assertEquals(7,products.find(1).stock());
        service.cancel(order.id());
        assertEquals(10,products.find(1).stock());
        assertThrows(BusinessException.class,()->service.cancel(order.id()));
        assertEquals(10,products.find(1).stock());
    }
    @Test void rejectInvalidAndOversold() {
        assertThrows(BusinessException.class,()->service.create(1,11));
        assertThrows(BusinessException.class,()->service.create(1,0));
        assertThrows(BusinessException.class,()->service.create(999,1));
        assertEquals(10,products.find(1).stock());
        assertEquals(0,db.queryForObject("SELECT COUNT(*) FROM shop_order",Integer.class));
    }
    @Test void outerTransactionRollbackRestoresStockAndOrder() {
        TransactionTemplate tx=new TransactionTemplate(transactions);
        assertThrows(IllegalStateException.class,()->tx.execute(status->{
            service.create(1,3);
            throw new IllegalStateException("模拟后续业务失败");
        }));
        assertEquals(10,products.find(1).stock());
        assertEquals(0,db.queryForObject("SELECT COUNT(*) FROM shop_order",Integer.class));
    }
    @Test void validatesHttpAndPaginates() throws Exception {
        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
            .content("{\"productId\":1,\"quantity\":0}" )).andExpect(status().isBadRequest());
        mvc.perform(get("/products?page=1&size=1")).andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.items.length()").value(1));
        mvc.perform(get("/products/999")).andExpect(status().isNotFound());
        mvc.perform(get("/products?page=0")).andExpect(status().isBadRequest());
    }
    @Test void updatePriceDoesNotChangeOrderSnapshot() {
        ShopOrder order=service.create(1,1);
        service.updatePrice(1,new java.math.BigDecimal("88.00"));
        assertEquals(0,new java.math.BigDecimal("99.90").compareTo(service.find(order.id()).unitPrice()));
        assertEquals(0,new java.math.BigDecimal("88.00").compareTo(products.find(1).price()));
    }
}
