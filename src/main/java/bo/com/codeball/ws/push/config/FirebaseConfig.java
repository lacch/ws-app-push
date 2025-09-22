package bo.com.codeball.ws.push.config;


import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.*;
import java.nio.charset.StandardCharsets;


@ApplicationScoped
public class FirebaseConfig {

    private static final Logger LOG = LoggerFactory.getLogger(FirebaseConfig.class);

    @ConfigProperty(name = "app.firebase.project-id", defaultValue = "app-push-6afb8")
    String projectId;

    private static boolean initialized = false;

    @Produces
    @ApplicationScoped
    public FirebaseMessaging firebaseMessaging() {
        try {
            LOG.info("Getting Firebase Messaging instance...");

            // Si ya está inicializado, retornar la instancia existente
            if (!initialized) {
                initializeFirebase();
                initialized = true;
            }

            FirebaseMessaging messaging = FirebaseMessaging.getInstance();
            LOG.info("Firebase Messaging instance obtained successfully");
            return messaging;

        } catch (Exception e) {
            LOG.error("Error getting Firebase Messaging: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get Firebase Messaging: " + e.getMessage());
        }
    }

    private synchronized void initializeFirebase() {
        try {
            // Verificar si ya está inicializado
            if (!FirebaseApp.getApps().isEmpty()) {
                LOG.info("Firebase App already initialized, skipping...");
                return;
            }

            LOG.info("Initializing Firebase for project: {}", projectId);

            // Cargar credenciales desde classpath
            InputStream credentialsStream = getClass().getResourceAsStream("/firebase-service-account.json");

            if (credentialsStream == null) {
                throw new RuntimeException("Firebase credentials file not found. Please place firebase-service-account.json in src/main/resources/");
            }

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(credentialsStream))
                    .setProjectId(projectId)
                    .build();

            FirebaseApp.initializeApp(options);
            LOG.info("Firebase App initialized successfully for project: {}", projectId);

        } catch (Exception e) {
            LOG.error("Error initializing Firebase: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize Firebase: " + e.getMessage());
        }
    }
}