# MythModeration Gateway Server

Routes web panel traffic between browsers and Minecraft servers.

## Quick Start (Windows)

The easiest way to start the gateway on Windows is using the provided startup scripts:

### Method 1: Double-Click (Easiest)

1. Navigate to the project root: `C:\projects\MythModeration\`
2. Double-click `start-gateway.bat`
3. Wait for the tunnel URL to appear
4. Copy the tunnel URL shown in the console

### Method 2: PowerShell Script

```powershell
cd C:\projects\MythModeration
.\start-gateway.ps1
```

The script will:

- ✓ Check Node.js is installed
- ✓ Check cloudflared is installed
- ✓ Start the gateway server on port 3000
- ✓ Create a Cloudflare Quick Tunnel
- ✓ Display the public tunnel URL
- ✓ Keep both services running until you press Ctrl+C

**Example Output:**

```
============================================
  Gateway is Live!
============================================

Tunnel URL:
  https://availability-reasoning-reflects-surround.trycloudflare.com

WebSocket Endpoints:
  MC Servers: wss://availability-reasoning-reflects-surround.trycloudflare.com/server
  Panels:     wss://availability-reasoning-reflects-surround.trycloudflare.com/panel/{serverId}

Gateway Dashboard:
  http://localhost:3000/health

Press Ctrl+C to stop both services...
```

## Manual Quick Start

### Prerequisites

- Node.js 18+ installed ([download](https://nodejs.org))
- (Optional) Cloudflare account for tunnel

### 1. Install Dependencies

```bash
cd gateway
npm install
```

### 2. Run Gateway

```bash
npm start
```

Gateway runs on port 3000 by default.

### 3. Test It

Open browser: <http://localhost:3000/health>

You should see:

```json
{
  "status": "ok",
  "servers": 0,
  "clients": 0,
  "uptime": 5.123
}
```

## Architecture

```
Browser (Staff Panel)                    Minecraft Server
        │                                       │
        │ wss://admin.originascendants.com/panel/abc123
        │                                       │
        ▼                                       │
┌───────────────────────────────────────────────┴───────┐
│                   MythModeration Gateway                      │
│                                                        │
│  ┌─────────────┐         ┌─────────────────────────┐  │
│  │ Browser     │◄───────►│  Server Registry        │  │
│  │ Connections │         │  Map<serverId, ws>      │  │
│  └─────────────┘         └─────────────────────────┘  │
│                                    ▲                   │
└────────────────────────────────────┼───────────────────┘
                                     │
                                     │ wss://admin.originascendants.com/server
                                     │
                              Minecraft Server
                              (MythModeration Plugin)
```

## Endpoints

| Endpoint | Purpose |
| ---------- | --------- |
| `GET /health` | Health check (JSON) |
| `GET /api/servers` | List connected servers |
| `GET /api/server/{id}` | Check if server exists |
| `WS /server` | MC server plugin connection |
| `WS /panel/{serverId}` | Browser panel connection |

## Protocol

### MC Server → Gateway

**Registration:**

```json
{
  "type": "register",
  "serverId": "abc12345",
  "serverName": "My Server",
  "version": "2.0.0",
  "players": 10
}
```

**Heartbeat (every 30s):**

```json
{
  "type": "heartbeat",
  "players": 15
}
```

**Response to browser:**

```json
{
  "type": "panel_response",
  "clientId": "client_abc123",
  "...": "response data"
}
```

**Broadcast to all browsers:**

```json
{
  "type": "broadcast",
  "data": { "...": "data to send to all connected browsers" }
}
```

### Browser → Gateway

Any message sent is forwarded to the MC server with `clientId` attached:

```json
{
  "type": "request_players",
  "clientId": "client_abc123"  // Added by gateway
}
```

### Gateway → Browser

**Connection successful:**

```json
{
  "type": "connected",
  "serverId": "abc12345",
  "serverName": "My Server"
}
```

**Server disconnected:**

```json
{
  "type": "server_disconnected",
  "message": "Minecraft server disconnected from gateway"
}
```

**Error:**

```json
{
  "type": "error",
  "code": "SERVER_NOT_FOUND",
  "message": "Server not connected to gateway"
}
```

## Configuration

Set via environment variables:

| Variable | Default | Description |
|----------|---------|-------------|
| `PORT` | 3000 | Server port |

Example:

```bash
PORT=8080 npm start
```

## Staff Roles

The gateway contains the current staff-role map in `gateway.js`. Developer and Admin UUIDs
are authorized for gateway admin access; Mods and Jr. Mods are documented in the map but
do not receive gateway admin access.

| Role | Minecraft Username | UUID |
| ------ | -------------------- | ------ |
| Developer | iJinhsi_ | `aec1c645-d325-449a-bf1d-d9e28865c3a8` |
| Admin | ScarletRevera | `4e026e99-5d25-4c18-8358-2d77e4aa55df` |
| Admin | spn_423 | `381f7ccc-79f8-4d15-a09a-67810605ce2e` |
| Admin | zynel_0 | `2c8a1eb8-067a-4590-b811-dd5a673e3cb5` |
| Mods | 0oRainyDayso0 | `7f751298-e514-4829-9c46-8ea14b730c33` |
| Mods | Addison_berk | `8b532c06-c863-4118-b0a9-5b91766f2de7` |
| Mods | WeirdRacoon | `9cbff550-67ec-446f-872e-f57729a9ad60` |
| Mods | princeon | `8f3e7275-1086-446d-ac3c-346c272d0aa1` |
| Jr. Mods | biggibbins | `a473f4cf-91af-41a0-9d95-bc3533136185` |
| Jr. Mods | count_lucien | `c6d6b825-4c64-47c4-94da-d71310faf420` |

`ADMIN_UUIDS` remains available for extra temporary admin UUIDs. It is merged with the
Developer/Admin UUIDs from the staff map.

## Exposing to Internet

### Option A: Cloudflare Tunnel (Recommended)

1. Install cloudflared:
   - Windows: `winget install Cloudflare.cloudflared`
   - Mac: `brew install cloudflared`
   - Linux: Download from [releases](https://github.com/cloudflare/cloudflared/releases)

2. Login to Cloudflare:

   ```bash
   cloudflared tunnel login
   ```

3. Create tunnel:

   ```bash
   cloudflared tunnel create mythmoderation-gateway
   ```

4. Create config file `~/.cloudflared/config.yml`:

   ```yaml
   tunnel: <your-tunnel-id>
   credentials-file: ~/.cloudflared/<your-tunnel-id>.json

   ingress:
     - hostname: admin.originascendants.com
       service: http://localhost:3000
     - hostname: admin.originascendants.com
       service: http://localhost:3000
     - service: http_status:404
   ```

5. Run tunnel:

   ```bash
   cloudflared tunnel run mythmoderation-gateway
   ```

6. Add DNS records in Cloudflare dashboard:
   - `gateway` → CNAME → `<tunnel-id>.cfargotunnel.com`
   - `panel` → CNAME → `<tunnel-id>.cfargotunnel.com`

### Option B: Port Forwarding

1. Forward port 3000 on your router
2. Access via `http://your-public-ip:3000`

Note: You'll also need SSL (Let's Encrypt) for production.

## Running as a Service

### Linux (systemd)

Create `/etc/systemd/system/mythmoderation-gateway.service`:

```ini
[Unit]
Description=MythModeration Gateway Server
After=network.target

[Service]
Type=simple
User=mythmoderation
WorkingDirectory=/opt/mythmoderation-gateway
ExecStart=/usr/bin/node gateway.js
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

Enable and start:

```bash
sudo systemctl enable mythmoderation-gateway
sudo systemctl start mythmoderation-gateway
```

### Windows

Use [NSSM](https://nssm.cc/) or PM2:

```bash
npm install -g pm2
pm2 start gateway.js --name mythmoderation-gateway
pm2 save
pm2 startup
```

### PM2 (Cross-platform)

```bash
npm install -g pm2
pm2 start gateway.js --name mythmoderation-gateway
pm2 save
pm2 startup  # Follow instructions to enable auto-start
```

## Development

Run with auto-reload:

```bash
npm run dev
```

## Logs

Gateway logs to stdout. Key events:

- `[Server] abc12345 registered: My Server` - MC server connected
- `[Server] abc12345 disconnected` - MC server disconnected
- `[Browser] client_xyz connected to server abc12345` - Browser connected
- `[Browser] client_xyz disconnected` - Browser disconnected

## Troubleshooting

### "Server not found" error

- MC server hasn't connected to gateway yet
- Check MC server logs for gateway connection errors
- Verify server ID is correct (8 characters, case-insensitive)

### Frequent disconnections

- Check network stability
- Increase heartbeat timeout in gateway.js
- Check for firewall interference

### Can't connect from MC server

- Ensure gateway URL is correct in plugin config
- Check firewall allows outbound WebSocket connections
- Try connecting to gateway health endpoint first
