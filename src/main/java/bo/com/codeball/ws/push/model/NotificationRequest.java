package bo.com.codeball.ws.push.model;

import java.util.Map;

public class NotificationRequest {
    private String title;
    private String body;
    private String token;
    private String imagen;
    private String url;
    private Map<String, String> data;

    public NotificationRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "PushNotificationRequest{" +
                "title='" + title + '\'' +
                ", body='" + body + '\'' +
                ", token='" + token + '\'' +
                ", imagen='" + imagen + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
