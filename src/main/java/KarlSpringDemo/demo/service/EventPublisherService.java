package KarlSpringDemo.demo.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisherService {

    @Autowired
    private KafkaTemplate<String,String> kafkaTemplate;

    public void publishUserEvent(String userID, String eventType, Object eventData){

        String jsonPayload = convertToJson(eventType, eventData);
        kafkaTemplate.send("identity.events", userID, jsonPayload);
    }

    private String convertToJson(String eventType, Object eventData){
        return "{\"eventType\":\"" + eventType + "\",\"data\":" + eventData + "}";
    }
}
