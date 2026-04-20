package cn.itcast.hotel.Config;

import cn.itcast.hotel.constants.MqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MQConfig {
    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(MqConstants.HOTEL_EXCHANGER,true,false);
    }
    @Bean
    public Queue insert_queue() {
        return new Queue(MqConstants.HOTEL_INSERT,true);
    }
        @Bean
    public Queue delete_queue() {
        return new Queue(MqConstants.HOTEL_DELETE,true);
    }
    @Bean
    public Binding insertBinding() {
        return BindingBuilder.bind(delete_queue()).to(topicExchange()).with(MqConstants.DELETE_routingKey);
    }
    @Bean Binding deleteBinding() {
        return BindingBuilder.bind(insert_queue()).to(topicExchange()).with(MqConstants.INSERT_routingKey);
    }
}
