//package com.ChatApp.ChatApplicationProject.config;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.messaging.simp.config.MessageBrokerRegistry;
//import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
//import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
//import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
//
//@Configuration
//@EnableWebSocketMessageBroker
//public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
//
//    //Client nhan message tu server
//    @Override
//    public void configureMessageBroker(MessageBrokerRegistry registry) {
//        //Clients dang nhap to app
//        registry.enableSimpleBroker("/topic");
//        //Clients gui message toi server phai co prefix /app
//        registry.setApplicationDestinationPrefixes("/app");
//    }
//
//    //Client ket noi toi websocket
//    @Override
//    public void registerStompEndpoints(StompEndpointRegistry registry) {
//        //URL client connecti
//        registry.addEndpoint("/ws")
//                .setAllowedOriginPatterns("*")
//                .withSockJS();
//
//    }
//}
