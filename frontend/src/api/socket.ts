import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

let client: Client | null = null;

export const connectMonitoringSocket = (
  onMessage: (data: any) => void
) => {
  if (client?.connected) return;

  client = new Client({
    webSocketFactory: () =>
      new SockJS("http://localhost:8080/ws-monitoring"),
    reconnectDelay: 5000,

    onConnect: () => {
      console.log("✅ WebSocket Connected");

      client?.subscribe("/topic/monitoring", (message) => {
        if (message.body) {
          onMessage(JSON.parse(message.body));
        }
      });
    },

    onDisconnect: () => {
      console.log("❌ WebSocket Disconnected");
    },

    onStompError: (frame) => {
      console.error("WebSocket Error:", frame);
    },
  });

  client.activate();
};

export const disconnectMonitoringSocket = () => {
  client?.deactivate();
};