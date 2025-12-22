# FlowPulse

A real-time command-line tool for monitoring GitHub Actions workflow runs. FlowPulse polls the GitHub API and streams workflow, job, and step events to stdout with color-coded output and timestamps.

## Features

- **Real-time monitoring** — Polls GitHub Actions API and reports events as they happen
- **Hierarchical event tracking** — Tracks workflow runs, jobs, and individual steps
- **Color-coded output** — Success (green), failure (red), cancelled (yellow) for easy visual scanning
- **State persistence** — Remembers where it left off and replays missed events on restart
- **Graceful shutdown** — Press `Ctrl+C` to stop cleanly with state saved

## Installation

### Prerequisites

- Java 21 or higher
- A GitHub Personal Access Token with `repo` and `workflow` permissions

### Option 1: Download JAR (Recommended)

Download the latest release from the [Releases page](https://github.com/lukaDjordjevic01/FlowPulse/releases):

```bash
# Download the JAR
curl -L -o flowpulse.jar https://github.com/lukaDjordjevic01/FlowPulse/releases/latest/download/flowpulse.jar

# Run it
java -jar flowpulse.jar --repo owner/repo --token <your-token>
```

### Option 2: Install with script (adds `flowpulse` command)

Clone the repository and run the installation script:

```bash
git clone https://github.com/lukaDjordjevic01/FlowPulse.git
cd FlowPulse
```

**Linux / macOS:**
```bash
./install.sh
```

**Windows (PowerShell):**
```powershell
.\install.ps1
```

After installation, restart your terminal and use:
```bash
flowpulse --repo owner/repo --token <your-token>
```

### Option 3: Build from source

```bash
git clone https://github.com/lukaDjordjevic01/FlowPulse.git
cd FlowPulse
./gradlew build

# Run directly
java -jar app/build/libs/app.jar --repo owner/repo --token <your-token>
```

## Usage

```bash
# If installed via script
flowpulse --repo <owner/repo> --token <github-token>

# If using JAR directly
java -jar flowpulse.jar --repo <owner/repo> --token <github-token>
```

### Options

| Option | Required | Description |
|--------|----------|-------------|
| `--repo` | Yes | GitHub repository in `owner/repo` format |
| `--token` | Yes | GitHub Personal Access Token |
| `--help` | No | Show help message |
| `--version` | No | Show version info |

### Example

```bash
flowpulse --repo octocat/Hello-World --token ghp_xxxxxxxxxxxx
```

## Output Format

FlowPulse outputs one event per line with the following format:

```
<timestamp>  <TYPE>  <status>  <details>
```

### Event Types

- **RUN** — Workflow run events (queued, started, completed)
- **JOB** — Job events within a workflow run
- **STEP** — Individual step events within a job

### Sample Output

```
2024-01-15T10:30:00Z  RUN   queued   run=12345 wf="CI" branch=main sha=abc1234
2024-01-15T10:30:01Z  RUN   started  run=12345 wf="CI" branch=main sha=abc1234
2024-01-15T10:30:02Z  JOB   started  run=12345 jobId=67890 job="build"
2024-01-15T10:30:03Z  STEP  started  run=12345 jobId=67890 job="build" step=01:"Checkout"
2024-01-15T10:30:05Z  STEP  success  run=12345 jobId=67890 job="build" step=01:"Checkout"
2024-01-15T10:30:06Z  STEP  started  run=12345 jobId=67890 job="build" step=02:"Build"
2024-01-15T10:30:45Z  STEP  success  run=12345 jobId=67890 job="build" step=02:"Build"
2024-01-15T10:30:46Z  JOB   success  run=12345 jobId=67890 job="build"
2024-01-15T10:30:47Z  RUN   success  run=12345 wf="CI" branch=main sha=abc1234
```

## State Persistence

FlowPulse saves its state to `~/.flowpulse/state.json` when you stop it. On the next run for the same repository, it will replay any completion events that occurred while the tool was not running.

### State file format

```json
{
  "owner/repo": "2024-01-15T10:30:47.123456Z"
}
```
