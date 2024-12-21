package be.kdg.enviroalert.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;

/**
 * Configuration class for enabling and customizing WebSocket messaging.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {


    /**
     * Configures the message broker.
     * Enables a simple message broker for topic-based and queue-based messaging.
     * Sets a prefix for application-level messages and user-specific messages.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker( "/queue","/topic");
        // Enable simple broker for broadcasting messages to topics or queues.
        config.setApplicationDestinationPrefixes("/app");
        // Prefix for application-destination messages (e.g., server to client).

        config.setUserDestinationPrefix("/user");
        // Prefix for user-specific messages, enabling private messaging.
    }

    /**
     * Registers STOMP (Simple Text Oriented Messaging Protocol) endpoints for WebSocket communication.
     * Enables SockJS as a fallback for clients that do not support WebSocket.
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-endpoint") // Endpoint for WebSocket connections.
                .setAllowedOrigins("*") // Allow all origins for cross-origin requests (CORS).
                .withSockJS() // Enable SockJS fallback.
                .setWebSocketEnabled(true) // Ensure WebSocket is enabled.
                .setHeartbeatTime(25000) // Configure a heartbeat to keep the connection alive (25 seconds).
                .setDisconnectDelay(5000); // Delay before disconnecting inactive clients (5 seconds).
    }

    /**
     * Configures WebSocket transport settings.
     * Sets limits for message size, buffer size, and message send time.
     */
    @Override
    public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
        registration.setMessageSizeLimit(128 * 1024) // Limit the maximum size of a single message to 128KB.
                .setSendBufferSizeLimit(512 * 1024) // Set buffer size for outgoing messages to 512KB.
                .setSendTimeLimit(20 * 1000); // Allow a maximum of 20 seconds to send a message.
    }
}