import { useEffect, useRef, useCallback } from 'react';
import { wsService, WebSocketMessage } from '../services/websocket';

export function useWebSocket(
  conversationId: number | null,
  onMessage: (msg: WebSocketMessage) => void
) {
  const connectedRef = useRef(false);

  useEffect(() => {
    if (!connectedRef.current) {
      wsService.connect(() => {
        connectedRef.current = true;
      });
    }

    return () => {
      // Don't disconnect on unmount - reuse connection
    };
  }, []);

  useEffect(() => {
    if (!conversationId) return;

    const destination = `/topic/conversation/${conversationId}`;
    
    const trySubscribe = () => {
      if (wsService.isConnected()) {
        wsService.subscribe(destination, onMessage);
      } else {
        setTimeout(trySubscribe, 500);
      }
    };

    trySubscribe();

    return () => {
      wsService.unsubscribe(destination);
    };
  }, [conversationId, onMessage]);

  const sendMessage = useCallback(
    (content: string, sender: string) => {
      if (conversationId) {
        wsService.send(`/app/chat/${conversationId}`, {
          conversationId,
          content,
          sender,
          senderType: 'USER',
        });
      }
    },
    [conversationId]
  );

  const sendTyping = useCallback(
    (sender: string) => {
      if (conversationId) {
        wsService.send(`/app/typing/${conversationId}`, { sender });
      }
    },
    [conversationId]
  );

  return { sendMessage, sendTyping };
}
