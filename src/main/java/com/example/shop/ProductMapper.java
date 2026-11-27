package com.example.shop;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.*;
@Mapper
public interface ProductMapper {
    @Select("SELECT id,name,price,stock FROM product WHERE id=#{id}")
    Product find(long id);
    @Select("SELECT id,name,price,stock FROM product ORDER BY id LIMIT #{size} OFFSET #{offset}")
    List<Product> page(@Param("offset") int offset, @Param("size") int size);
    @Select("SELECT COUNT(*) FROM product")
    long count();
    @Update("UPDATE product SET stock=stock-#{quantity} WHERE id=#{id} AND stock>=#{quantity}")
    int deduct(@Param("id") long id, @Param("quantity") int quantity);
    @Update("UPDATE product SET stock=stock+#{quantity} WHERE id=#{id}")
    int restore(@Param("id") long id, @Param("quantity") int quantity);
    @Update("UPDATE product SET price=#{price} WHERE id=#{id}")
    int updatePrice(@Param("id") long id, @Param("price") BigDecimal price);
}
