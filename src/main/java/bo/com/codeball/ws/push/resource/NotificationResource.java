package bo.com.codeball.ws.push.resource;



import bo.com.codeball.ws.push.model.ApiResponse;
import bo.com.codeball.ws.push.model.NotificationResponse;
import bo.com.codeball.ws.push.model.NotificationRequest;
import bo.com.codeball.ws.push.model.TopicNotificationRequest;
import bo.com.codeball.ws.push.service.FCMService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.security.RolesAllowed;


@Path("/api/notifications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationResource {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationResource.class);

    @Inject
    FCMService fcmService;

    @POST
    @Path("/token")
    //@Counted(name = "notifications_sent_count", description = "How many notifications have been sent")
    //@Timed(name = "notifications_processing_time", description = "Time to process a notification")
    public Response sendToToken(NotificationRequest request) {
        try {
            NotificationResponse response = fcmService.sendToToken(request);

            return Response.ok()
                    .entity(new ApiResponse<>("success", "Notification sent", response))
                    .build();

        } catch (Exception e) {
            LOG.error("Error in sendToToken: {}", e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse<>("error", e.getMessage(), null))
                    .build();
        }
    }

    @POST
    @Path("/topic")
    //@RolesAllowed("admin") // Solo admins pueden enviar a topics
    public Response sendToTopic(TopicNotificationRequest request) {
        try {
            NotificationResponse response = fcmService.sendToTopic(request);

            return Response.ok()
                    .entity(new ApiResponse<>("success", "Notification sent to topic", response))
                    .build();

        } catch (Exception e) {
            LOG.error("Error in sendToTopic: {}", e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse<>("error", e.getMessage(), null))
                    .build();
        }
    }

    @POST
    @Path("/subscribe/{topic}")
    public Response subscribeToTopic(
            @PathParam("topic") String topic,
            @QueryParam("token") String token) {

        try {
            String result = null;// fcmService.subscribeToTopic(token, topic);

            return Response.ok()
                    .entity(new ApiResponse<>("success", result, null))
                    .build();

        } catch (Exception e) {
            LOG.error("Error subscribing to topic: {}", e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiResponse<>("error", e.getMessage(), null))
                    .build();
        }
    }

    @GET
    @Path("/health")
    public Response healthCheck() {
        return Response.ok()
                .entity(new ApiResponse<>("success", "Notification service is healthy", null))
                .build();
    }
}
