package com.example.shop;
import org.apache.ibatis.annotations.*;
@Mapper
public interface NotificationMapper {
    @Insert("INSERT INTO notification(event_id,order_id) VALUES(#{eventId},#{orderId}) "
          + "ON DUPLICATE KEY UPDATE event_id=event_id")
    int insertOnce(@Param("eventId") String eventId,@Param("orderId") String orderId);
    @Select("SELECT COUNT(*) FROM notification WHERE event_id=#{eventId}")
    int count(String eventId);
}
