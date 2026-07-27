package com.atguigu.service;

import com.atguigu.service.impl.WebSocketService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.lang.reflect.Field;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class WebSocketServiceTest {

    @SuppressWarnings("unchecked")
    private Set<WebSocketSession> getSessions() throws Exception {
        Field field = WebSocketService.class.getDeclaredField("sessions");
        field.setAccessible(true);
        return (Set<WebSocketSession>) field.get(null);
    }

    @AfterEach
    void cleanUp() throws Exception {
        getSessions().clear();
    }

    // ===================== Connection management =====================

    @Test
    void afterConnectionEstablished_shouldAddSession() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session = mock(WebSocketSession.class);

        service.afterConnectionEstablished(session);

        assertThat(getSessions()).containsExactly(session);
    }

    @Test
    void afterConnectionClosed_shouldRemoveSession() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session = mock(WebSocketSession.class);
        service.afterConnectionEstablished(session);

        service.afterConnectionClosed(session, CloseStatus.NORMAL);

        assertThat(getSessions()).isEmpty();
    }

    @Test
    void multipleConnections_shouldTrackAll() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);

        service.afterConnectionEstablished(session1);
        service.afterConnectionEstablished(session2);

        assertThat(getSessions()).hasSize(2);
    }

    // ===================== Broadcast functionality =====================

    @Test
    void broadcast_shouldSendToAllSessions() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);
        service.afterConnectionEstablished(session1);
        service.afterConnectionEstablished(session2);

        WebSocketService.broadcast("test message");

        verify(session1).sendMessage(new TextMessage("test message"));
        verify(session2).sendMessage(new TextMessage("test message"));
    }

    @Test
    void broadcast_shouldHandleFailedSession() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession goodSession = mock(WebSocketSession.class);
        WebSocketSession badSession = mock(WebSocketSession.class);
        doThrow(new RuntimeException("send failed")).when(badSession).sendMessage(new TextMessage("test"));
        service.afterConnectionEstablished(goodSession);
        service.afterConnectionEstablished(badSession);

        assertThatCode(() -> WebSocketService.broadcast("test")).doesNotThrowAnyException();

        verify(goodSession).sendMessage(new TextMessage("test"));
    }

    @Test
    void broadcast_withNoConnections_shouldNotThrow() {
        assertThatCode(() -> WebSocketService.broadcast("test")).doesNotThrowAnyException();
    }
}
