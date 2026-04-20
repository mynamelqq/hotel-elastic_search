package cn.itcast.hotel;

import cn.itcast.hotel.constants.MqConstants;
import cn.itcast.hotel.service.IHotelService;
import co.elastic.clients.elasticsearch.inference.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MqHotelListener {
    @Autowired
    private IHotelService iHotelService;
    @RabbitListener(queues = MqConstants.HOTEL_INSERT)
    public void insertHotel(Long id) throws IOException {
        iHotelService.put(id);

    }
    @RabbitListener(queues = MqConstants.HOTEL_DELETE)
    public void deleteHotel(Long id) throws IOException {

        iHotelService.delete(id);
    }
}
