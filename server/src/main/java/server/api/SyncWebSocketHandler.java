package server.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Collection;
import commons.Note;
import commons.SelectionMessage;
import javafx.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class SyncWebSocketHandler implements WebSocketHandler {

    private WebSocketSession session;
    private static Set<SyncWebSocketHandler> syncWebSocketHandlers
            = new CopyOnWriteArraySet<>();
    private static HashMap<WebSocketSession, Pair<Long, Long>> users = new HashMap<>();
    private ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("opened connection");
        this.session = session;
        syncWebSocketHandlers.add(this);
        users.put(session, new Pair<>(-1L, -1L));
        // each entry is a session(client) + pair of the collection and note selected
        // ids are set to -1 because connection happens at startup (disregarding any collection/note selection)
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        SelectionMessage sm = mapper.readValue(message.getPayload().toString(), SelectionMessage.class);
        users.put(session, new Pair<>(sm.getCollectionId(), sm.getNoteId()));

        System.out.println("Session: " + session.getId() + " selected collection " + sm.getCollectionId()
            + " note " + sm.getNoteId());
        for(SyncWebSocketHandler syncWebSocketHandler : syncWebSocketHandlers) {
            System.out.println(syncWebSocketHandler.session.getId());
        };
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.err.println("transport error: " + exception.getMessage());
        exception.printStackTrace();
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        users.remove(session);
        syncWebSocketHandlers.remove(this);
        System.out.println("closed connection");
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    //todo: things to broadcast / when
    // collection/note title on selected collection
    // addition/deletion of notes on selected collection
    // note content, when said note is selected
    public static void updateUsersNote(Note note) {
        syncWebSocketHandlers.forEach(endpoint -> {
            if(users.get(endpoint.session).getValue() != note.getId()) {
                // checks if session is not subscribed to the note
                return; //in this context works like continue;
            }
            broadcast(endpoint, note);
        });
    }

    public static void updateUsersCollection(Collection collection) {
        syncWebSocketHandlers.forEach(endpoint -> {
            if(users.get(endpoint.session).getKey() != collection.getId()) {
                // checks if session is not subscribed to the collection
                return; //in this context works like continue;
            }
            synchronized (endpoint) {
                broadcast(endpoint, collection);
                System.out.println(users.get(endpoint.session).getKey());
            }
        });
    }

    private static void broadcast(SyncWebSocketHandler endpoint,  Object object) {
        try {
            String objectType = object.getClass().getSimpleName();
            endpoint.session.sendMessage(new TextMessage(objectType +
                    endpoint.mapper.writeValueAsString(object)
            ));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}