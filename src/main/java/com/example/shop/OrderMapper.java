package com.example.shop;
import org.apache.ibatis.annotations.*;
@Mapper
public interface OrderMapper {
    @Insert("INSERT INTO shop_order(id,product_id,product_name,unit_price,quantity,total,status,created_at) "
          + "VALUES(#{id},#{productId},#{productName},#{unitPrice},#{quantity},#{total},#{status},#{createdAt})")
    int insert(ShopOrder order);
    @Select("SELECT id,product_id,product_name,unit_price,quantity,total,status,created_at FROM shop_order WHERE id=#{id}")
    ShopOrder find(String id);
    @Update("UPDATE shop_order SET status='CANCELLED' WHERE id=#{id} AND status='CREATED'")
    int markCancelled(String id);
}
