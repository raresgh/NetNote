package server.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;
import server.api.SyncWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final SyncWebSocketHandler syncWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new SyncWebSocketHandler(), "/sync");
    }

    public WebSocketConfig(SyncWebSocketHandler syncWebSocketHandler) {
        this.syncWebSocketHandler = syncWebSocketHandler;
    }
}