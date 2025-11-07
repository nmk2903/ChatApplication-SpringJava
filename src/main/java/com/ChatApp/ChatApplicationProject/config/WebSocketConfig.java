package com.ChatApp.ChatApplicationProject.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.security.config.annotation.web.messaging.MessageSecurityMetadataSourceRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    //Client nhan message tu server
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        //Clients dang nhap to app
        registry.enableSimpleBroker("/topic","/user");
        //Clients gui message toi server phai co prefix /app
        registry.setApplicationDestinationPrefixes("/app");
        //Tự động ánh xạ /user/{id}
        registry.setUserDestinationPrefix("/user");
    }

    //Client ket noi toi websocket
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        //URL client connecti
        registry.addEndpoint("/ws")
                .setAllowedOrigins("http://127.0.0.1:5500","http://localhost:5500")
                .withSockJS();

    }
}
