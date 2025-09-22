package bo.com.codeball.ws.push.health;


import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.HttpURLConnection;
import java.net.URL;

@Readiness
@ApplicationScoped
public class FirebaseHealthCheck implements HealthCheck {

    private static final Logger LOG = LoggerFactory.getLogger(FirebaseHealthCheck.class);

    @Override
    public HealthCheckResponse call() {
        try {
            // Verificar conectividad a FCM
            URL url = new URL("https://fcm.googleapis.com");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(3000);
            connection.connect();

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                return HealthCheckResponse.up("Firebase Connection");
            } else {
                return HealthCheckResponse.down("Firebase Connection");

                        //.("error", "HTTP " + responseCode);
            }

        } catch (Exception e) {
            LOG.error("Firebase health check failed: {}", e.getMessage());
            return HealthCheckResponse.down("Firebase Connection");
                    //.withData("error", e.getMessage());
        }
    }
}