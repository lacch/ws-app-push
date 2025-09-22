package bo.com.codeball.ws.push;

import bo.com.codeball.ws.push.model.NotificationRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/hello")
public class GreetingResource {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Hello from Quarkus REST";
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public String sendNotification(NotificationRequest pushNotification) {
        return "Hello from Quarkus REST";
    }
}
