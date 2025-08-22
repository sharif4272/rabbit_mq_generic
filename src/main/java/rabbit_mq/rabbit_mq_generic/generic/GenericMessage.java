package rabbit_mq.rabbit_mq_generic.generic;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GenericMessage<T> {
    private String type;
    private Long timestamp;
    private T payload;

    public GenericMessage() {
        this.timestamp = System.currentTimeMillis();
    }

    public GenericMessage(String type, T payload) {
        this.type = type;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public T getPayload() { return payload; }
    public void setPayload(T payload) { this.payload = payload; }
}