import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

let client: Client | null = null;

export function connectMonitoringSocket(
  onMessage: (data: any) => void
) {
  client = new Client({
    webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
    reconnectDelay: 5000,

    onConnect: () => {
      console.log('✅ WebSocket Connected');

      client?.subscribe('/topic/monitoring', (message) => {
        const data = JSON.parse(message.body);
        onMessage(data);
      });
    },

    onStompError: (frame) => {
      console.error('WebSocket Error', frame);
    },
  });

  client.activate();
}

export function disconnectMonitoringSocket() {
  client?.deactivate();
}