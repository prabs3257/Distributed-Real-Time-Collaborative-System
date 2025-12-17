# Distributed Collaborative Text Editor

A real-time collaborative text editor (Google Docs clone) using CRDTs (Yjs), Spring Boot, Cassandra, Kafka, and S3.

## Architecture

- **Document Service (8081)**: Manages document metadata and S3 storage.
- **Editing Service (8082)**: Handles real-time collaboration via WebSockets.
- **Sync Service (8083)**: Background service to sync edits to S3 when sessions end.
- **Infrastructure**: Cassandra (Metadata/Edits), Kafka (Events), LocalStack (S3), Zookeeper.

## Prerequisites

- Java 17+
- Docker & Docker Compose
- Maven

## Getting Started

### 1. Start Infrastructure

Start Cassandra, Kafka, and LocalStack:

```bash
docker-compose up -d
```

Wait for services to be healthy (approx 30-60s).

### 2. Initialize Database and Topics

Run the initialization scripts:

```bash
# Initialize Cassandra Schema
docker exec -i $(docker-compose ps -q cassandra) cqlsh < infrastructure/cassandra-init.cql

# Create Kafka Topics
./infrastructure/kafka-topics.sh

# Initialize S3 Bucket
./infrastructure/localstack-init.sh
```

### 3. Build and Run Services

Open three separate terminals:

**Terminal 1: Document Service**
```bash
cd document-service
mvn spring-boot:run
```

**Terminal 2: Editing Service**
```bash
cd editing-service
mvn spring-boot:run
```

**Terminal 3: Sync Service**
```bash
cd sync-service
mvn spring-boot:run
```

### 4. Run Client Demo

**Terminal 4: Client**
```bash
cd client-demo
npx serve .
```

Open `http://localhost:3000` in multiple browser tabs.

## Testing the System

1.  **Create Document**: In one tab, enter a title and click "Create New Document".
2.  **Copy Doc ID**: Copy the generated Document ID.
3.  **Join in Tab 2**: Paste the Doc ID in another tab and click "Join Document".
4.  **Collaborate**: Type in the editor (note: this demo simulates updates with simple text appending/logging as we don't have the full Yjs JS library integrated, but the backend flow is fully functional).
5.  **Verify Sync**:
    - Check Cassandra tables: `cqlsh> select * from collab.yjs_updates;`
    - Stop the client (close tabs).
    - Watch Sync Service logs for "SessionEndEvent".
    - Check S3 bucket in LocalStack for new version.

## Key Features Implemented

- **CRDT Support**: Architecture designed for Yjs binary updates.
- **Scalable Storage**: Cassandra for high-throughput edit logs.
- **Offline Support**: 7-day edit retention with TTL.
- **Force Reload**: Logic to force full document reload if client is too far behind (>1000 updates).
- **Versioned S3**: Immutable document versions for reliable caching.
