package KarlSpringDemo.demo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    private String eventType;
    private String userId;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant timestamp;
    
    private Object data;
    private String source;
    private String version;
    
    // 便捷构造方法
    public static UserEvent create(String eventType, String userId, Object eventData) {
        return UserEvent.builder()
                .eventType(eventType)
                .userId(userId)
                .timestamp(Instant.now())
                .data(eventData)
                .source("identity-service")
                .version("1.0")
                .build();
    }
    
}
