# LiveKit Local Setup (Required for Audio/Video/Screen Share)

This project requires a running LiveKit SFU server.

Backend expects:
- `livekit.url=ws://localhost:7880`
- `livekit.api-key=devkey`
- `livekit.api-secret=secret`

Those values already exist in `liveclassspring/src/main/resources/application.properties`.

## Option 1: Docker (Recommended)

1. Install Docker Desktop.
2. From project root, run:

```powershell
docker compose -f livekit/docker-compose.yml up -d
```

3. Verify:

```powershell
curl http://localhost:7880
```

## Option 2: LiveKit Binary

1. Install `livekit-server` binary.
2. Run:

```powershell
livekit-server --config livekit/livekit.yaml
```

## Start Full App

1. Start LiveKit
2. Start Spring backend (`:8080`)
3. Start Angular frontend (`:4200`)

In live room, click `Check Server` and verify `Media server: Ready`.
