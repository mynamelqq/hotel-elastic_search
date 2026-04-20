package cn.itcast.hotel.constants;

import org.springframework.context.annotation.Configuration;

public class MqConstants {
    public final static String HOTEL_EXCHANGER="hotel.topic";
    public final static String HOTEL_INSERT="hotel.insert";
    public final static String HOTEL_DELETE="hotel.delete";
    public final static String INSERT_routingKey="hotel.insertRoutingKey";
    public final static String DELETE_routingKey="hotel.deleteRoutingKey";

}
