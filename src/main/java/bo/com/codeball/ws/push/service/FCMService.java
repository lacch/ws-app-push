package bo.com.codeball.ws.push.service;


import bo.com.codeball.ws.push.model.NotificationResponse;
import bo.com.codeball.ws.push.model.NotificationRequest;
import bo.com.codeball.ws.push.model.TopicNotificationRequest;
import com.google.firebase.messaging.*;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.concurrent.ExecutionException;



@ApplicationScoped
public class FCMService {

    private static final Logger LOG = LoggerFactory.getLogger(FCMService.class);

    @Inject
    FirebaseMessaging firebaseMessaging;

    public NotificationResponse sendToToken(NotificationRequest request) {
        try {
            // Validación
            if (request.getToken() == null || request.getToken().trim().isEmpty()) {
                return new NotificationResponse("Token is required");
            }

            String token = request.getToken();

            // Modo de prueba para desarrollo
            if (isTestToken(token)) {
                LOG.warn("TEST MODE: Simulating success for test token");
                return new NotificationResponse("test-message-id-" + System.currentTimeMillis(), "success");
            }

            // Construir mensaje
            Message message = buildMessage(request, token);

            // Enviar mensaje real
            String messageId = firebaseMessaging.send(message);
            LOG.info("✅ Message sent successfully to token: {}, messageId: {}",
                    maskToken(token), messageId);

            return new NotificationResponse(messageId, "success");

        } catch (FirebaseMessagingException e) {
            String errorMsg = "FCM error: " + e.getErrorCode() + " - " + e.getMessage();
            LOG.error("❌ {}", errorMsg);
            return new NotificationResponse(errorMsg);

        } catch (Exception e) {
            String errorMsg = "Unexpected error: " + e.getMessage();
            LOG.error("❌ {}", errorMsg, e);
            return new NotificationResponse(errorMsg);
        }
    }

    public NotificationResponse sendToTopic(TopicNotificationRequest request) {
        try {
            // Validación básica
            if (request == null) {
                return new NotificationResponse("Request cannot be null");
            }

            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                return new NotificationResponse("Title is required");
            }

            if (request.getBody() == null || request.getBody().trim().isEmpty()) {
                return new NotificationResponse("Body is required");
            }

            // Validar que tenga topic o condition
            boolean hasTopic = request.getTopic() != null && !request.getTopic().trim().isEmpty();
            boolean hasCondition = request.getCondition() != null && !request.getCondition().trim().isEmpty();

            if (!hasTopic && !hasCondition) {
                return new NotificationResponse("Either topic or condition is required");
            }

            // Si tiene topic, validar formato
            if (hasTopic && !isValidTopicName(request.getTopic().trim())) {
                return new NotificationResponse("Invalid topic name. Use only letters, numbers, hyphens and underscores");
            }

            // Si tiene condition, validar sintaxis básica
            /*if (hasCondition && !isValidCondition(request.getCondition().trim())) {
                return new NotificationResponse("Invalid condition syntax");
            }

            // Modo de prueba
            String target = hasCondition ? request.getCondition() : request.getTopic();
            if (isTestTarget(target)) {
                LOG.warn("TEST MODE: Simulating success for test target: {}", target);
                return new NotificationResponse("test-topic-message-id-" + System.currentTimeMillis(), "success");
            }*/

            // Construir y enviar mensaje
            Message message = buildMessage(request);
            String messageId = firebaseMessaging.send(message);

            LOG.info("✅ Message sent successfully to {}: '{}', messageId: {}",
                    hasCondition ? "condition" : "topic", "target", messageId);

            return new NotificationResponse(messageId, "success");

        } catch (FirebaseMessagingException e) {
            String errorMsg = "FCM topic error: " + e.getErrorCode() + " - " + e.getMessage();
            LOG.error("❌ {}", errorMsg);
            return new NotificationResponse(errorMsg);
        } catch (Exception e) {
            String errorMsg = "Unexpected topic error: " + e.getMessage();
            LOG.error("❌ {}", errorMsg, e);
            return new NotificationResponse(errorMsg);
        }
    }

    private boolean isTestToken(String token) {
        return token.equals("test-token") ||
                token.startsWith("test-") ||
                token.contains("simulate");
    }

    private boolean isTestTopic(String topic) {
        return topic.equals("test-topic") ||
                topic.startsWith("test-") ||
                topic.contains("simulate");
    }

    private boolean isValidTopicName(String topic) {
        // Los topics de FCM deben cumplir estas reglas:
        // - Solo letras, números, guiones y guiones bajos
        // - No puede empezar con "fcm" o "gcm"
        // - Máximo 900 caracteres
        if (topic == null || topic.isEmpty() || topic.length() > 900) {
            return false;
        }

        if (topic.toLowerCase().startsWith("fcm") || topic.toLowerCase().startsWith("gcm")) {
            return false;
        }

        return topic.matches("^[a-zA-Z0-9_-]+$");
    }

    private Message buildMessage(NotificationRequest request, String token) {
        Message.Builder builder = Message.builder()
                .setToken(token)
                .setNotification(Notification.builder()
                        .setTitle(request.getTitle())
                        .setBody(request.getBody())
                        .build());

        if (request.getData() != null && !request.getData().isEmpty()) {
            builder.putAllData(request.getData());
        }

        return builder.build();
    }

    private Message buildMessage(TopicNotificationRequest request) {
        Message.Builder builder = Message.builder();

        // Configurar destino: topic o condition (mutuamente excluyentes)
        if (request.getCondition() != null && !request.getCondition().trim().isEmpty()) {
            // Si hay condición, usarla (más flexible que topic simple)
            builder.setCondition(request.getCondition().trim());
            LOG.debug("Message configured with condition: {}", request.getCondition());
        } else if (request.getTopic() != null && !request.getTopic().trim().isEmpty()) {
            // Si no hay condición, usar topic simple
            builder.setTopic(request.getTopic().trim());
            LOG.debug("Message configured with topic: {}", request.getTopic());
        } else {
            throw new IllegalArgumentException("Either topic or condition must be provided");
        }

        // Construir notificación
        Notification.Builder notificationBuilder = Notification.builder()
                .setTitle(request.getTitle())
                .setBody(request.getBody());

        // Agregar imagen si está presente
        if (request.getImageUrl() != null && !request.getImageUrl().trim().isEmpty()) {
            notificationBuilder.setImage(request.getImageUrl().trim());
            LOG.debug("Image URL added to notification: {}", request.getImageUrl());
        }

        builder.setNotification(notificationBuilder.build());

        // Agregar datos custom si existen
        if (request.getData() != null && !request.getData().isEmpty()) {
            builder.putAllData(request.getData());
            LOG.debug("Custom data added: {} fields", request.getData().size());
        }

        return builder.build();
    }
    private Message buildMessage(TopicNotificationRequest request, String token) {
        Message.Builder builder = Message.builder()
                .setToken(token)
                .setNotification(Notification.builder()
                        .setTitle(request.getTitle())
                        .setBody(request.getBody())
                        .build());

        if (request.getData() != null && !request.getData().isEmpty()) {
            builder.putAllData(request.getData());
        }

        return builder.build();
    }

    private String maskToken(String token) {
        if (token == null || token.length() <= 8) return "***";
        return token.substring(0, 4) + "***" + token.substring(token.length() - 4);
    }
}