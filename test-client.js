const WebSocket = require('ws');
const { Client } = require('@stomp/stompjs');

// Polyfill WebSocket for Node environment
Object.assign(global, { WebSocket });

const client = new Client({
    brokerURL: 'ws://localhost:8082/ws',
    debug: function (str) {
        console.log(str);
    },
    reconnectDelay: 5000,
    heartbeatIncoming: 4000,
    heartbeatOutgoing: 4000,
});

client.onConnect = function (frame) {
    console.log('Connected: ' + frame);

    const docId = '123e4567-e89b-12d3-a456-426614174000';

    client.subscribe('/topic/document/' + docId, function (message) {
        console.log('--- MESSAGE RECEIVED ---');
        console.log('Body type:', typeof message.body);
        console.log('Is Buffer?', Buffer.isBuffer(message.body));
        console.log('Body content:', message.body);

        if (message.isBinaryBody) {
            console.log('Binary body detected');
            console.log('Binary content:', message.binaryBody);
        } else {
            console.log('Text body detected');
        }

        client.deactivate();
    });

    console.log('Sending update...');
    const update = new TextEncoder().encode('Hello from test script');
    client.publish({
        destination: '/app/document/' + docId + '/update',
        binaryBody: update,
        headers: { 'content-type': 'application/octet-stream' }
    });
};

client.onStompError = function (frame) {
    console.log('Broker reported error: ' + frame.headers['message']);
    console.log('Additional details: ' + frame.body);
};

client.activate();
