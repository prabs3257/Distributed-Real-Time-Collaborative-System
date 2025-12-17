// Simple client demo without actual Yjs library for simplicity
// In a real app, we would use y-websocket and yjs npm packages
// Here we simulate the behavior with text updates

let stompClient = null;
let currentDocId = null;

async function createDocument() {
    const title = document.getElementById('docTitle').value;

    try {
        const response = await fetch('http://localhost:8081/api/documents', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title: title, ownerId: 'user-' + Math.floor(Math.random() * 1000) })
        });

        const doc = await response.json();
        console.log('Created document:', doc);

        document.getElementById('docIdInput').value = doc.docId;
        joinDocument();
    } catch (error) {
        console.error('Error creating document:', error);
        alert('Failed to create document');
    }
}

async function joinDocument() {
    const docId = document.getElementById('docIdInput').value;
    if (!docId) {
        alert('Please enter a Document ID');
        return;
    }

    currentDocId = docId;
    document.getElementById('editorContainer').style.display = 'block';
    document.getElementById('currentDocId').innerText = docId;

    // Production sync: fetch metadata and CDN snapshot first
    try {
        const metadataResponse = await fetch(`http://localhost:8081/api/documents/${docId}`);
        const metadata = await metadataResponse.json();

        console.log('Document metadata:', metadata);

        // Fetch CDN snapshot
        const cdnUrl = `http://localhost:4566/collab-documents/${metadata.s3Key}`;
        console.log('Fetching CDN snapshot from:', cdnUrl);

        const snapshotResponse = await fetch(cdnUrl);
        const snapshotBlob = await snapshotResponse.arrayBuffer();
        const snapshotText = new TextDecoder().decode(snapshotBlob);

        console.log('CDN snapshot loaded, length:', snapshotText.length);

        // Initialize editor with snapshot
        document.getElementById('editor').value = snapshotText;

        // Connect WebSocket with last-synced-seq to get only new updates
        connectWebSocket(docId, metadata.s3SyncedSeq || 0);
    } catch (error) {
        console.error('Error loading document:', error);
        // Fallback to WebSocket-only sync
        connectWebSocket(docId, 0);
    }
}

// Generate a unique sender ID for this client
const mySenderId = 'client-' + Math.floor(Math.random() * 1000000);

function connectWebSocket(docId, lastSyncedSeq = 0) {
    const socket = new WebSocket('ws://localhost:8082/ws');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, function (frame) {
        console.log('Connected: ' + frame);
        document.getElementById('status').innerText = 'Connected';

        // Subscribe to updates
        stompClient.subscribe('/topic/document/' + docId, function (message) {
            // Check sender-id header to avoid echoing own messages
            if (message.headers['sender-id'] === mySenderId) {
                console.log("Ignoring own message");
                return;
            }

            // Check target-sender-id header
            // If present, it MUST match mySenderId. If not present, it's a broadcast.
            const targetId = message.headers['target-sender-id'];
            if (targetId && targetId !== mySenderId) {
                console.log("Ignoring message targeted for another client:", targetId);
                return;
            }

            // In real app, apply Yjs update
            // Here we just append text for demo purposes if it's a string
            // But our server sends byte array, so we might see base64 or raw bytes
            console.log('Received update:', message.body);

            // For demo visualization, let's just say "Update received"
            const editor = document.getElementById('editor');

            console.log("Received message:", message);
            console.log("Body type:", typeof message.body);
            console.log("Body:", message.body);

            // Try to decode if it's text, otherwise show placeholder
            try {
                let text;
                if (typeof message.body === 'string') {
                    // Check if it looks like a JSON array of numbers
                    if (message.body.startsWith('[') && message.body.endsWith(']')) {
                        try {
                            const parsed = JSON.parse(message.body);
                            if (Array.isArray(parsed)) {
                                text = new TextDecoder().decode(new Uint8Array(parsed));
                            } else {
                                text = message.body;
                            }
                        } catch (e) {
                            text = message.body;
                        }
                    } else {
                        text = message.body;
                    }
                } else {
                    text = new TextDecoder().decode(message.body);
                }

                console.log("Decoded text:", text);

                // Simple check to see if it looks like text
                if (/^[\x20-\x7E\n\r\t]*$/.test(text)) {
                    editor.value += text;
                } else {
                    console.log("Text looks binary, showing placeholder");
                    editor.value += "\n[Binary Data]";
                }
            } catch (e) {
                console.error("Error decoding:", e);
                editor.value += "\n[Error Decoding Update]";
            }
        });

        // Send join message with sender-id and last-synced-seq for incremental sync
        stompClient.send("/app/document/" + docId + "/join", {
            'sender-id': mySenderId,
            'last-synced-seq': lastSyncedSeq.toString()
        }, {});

    }, function (error) {
        console.error('WebSocket error:', error);
        document.getElementById('status').innerText = 'Error: ' + error;
    });
}

// Simple text input handler to simulate sending updates
document.getElementById('editor').addEventListener('input', function (e) {
    if (stompClient && currentDocId) {
        // We only want to send the *new* character, but for this simple demo
        // we are just appending. In a real app, we'd compute diffs.
        // But wait, the event listener triggers on every input.
        // If we type "a", e.target.value is "a". We send "a".
        // If we type "b", e.target.value is "ab". We send "ab"?
        // No, we should only send the diff.
        // But the current logic sends `e.target.value`?
        // Let's look at the original code.
        // const text = e.target.value;
        // const update = ... encode(text);
        // It sends the WHOLE text every time?
        // If so, appending it on the other side `editor.value += text` is WRONG.
        // It would duplicate the whole text.

        // Let's assume for this demo we just want to send the last char?
        // Or maybe the user is typing at the end.
        // Let's just send the last character for now to make the demo work "okay".
        // Or better, just send the whole text and REPLACE it on the other side?
        // But that would overwrite concurrent edits.
        // Given this is a "simple demo without actual Yjs", let's just send the last char.

        const val = e.target.value;
        const char = val.slice(-1); // Just send the last char

        const update = new TextEncoder().encode(char);

        // Convert to regular array and stringify to ensure consistent format
        const jsonUpdate = JSON.stringify(Array.from(update));

        // Send with sender-id header
        stompClient.send("/app/document/" + currentDocId + "/update", { 'sender-id': mySenderId }, jsonUpdate);
    }
});
