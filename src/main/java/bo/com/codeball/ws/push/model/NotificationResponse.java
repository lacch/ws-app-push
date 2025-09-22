package bo.com.codeball.ws.push.model;

public class NotificationResponse {
    private String messageId;
    private String status;
    private String error;

    public NotificationResponse(String messageId, String status) {
        this.messageId = messageId;
        this.status = status;
    }

    public NotificationResponse(String error) {
        this.error = error;
        this.status = "error";
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
