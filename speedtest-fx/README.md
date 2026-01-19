# SpeedTest FX

A JavaFX application for running network speed tests using the Ookla Speedtest CLI.

## Prerequisites

- Java 21 or later
- Maven 3.8+
- Speedtest CLI installed (`brew install speedtest-cli` on macOS)

## Features

- **Multiple Scenarios**: Create different test scenarios (e.g., WiFi 5GHz, Ethernet, different servers)
- **Configurable Parameters**:
  - Scenario name for identification
  - Server ID (optional) - specify a particular test server
  - Network interface (optional) - bind to a specific interface
  - Test count - number of times to run the test per scenario
- **Real-time Charts**: Watch download and upload speeds as tests run
- **Scenario Comparison**: Compare results across scenarios with:
  - Bar charts for average speeds
  - Line charts for individual run trends
  - Summary statistics table
  - Detailed results table with all data

## Running the Application

### Option 1: Using Maven
```bash
cd speedtest-fx
mvn javafx:run
```

### Option 2: Using the run script
```bash
cd speedtest-fx
./run.sh
```

## How to Use

1. **Add Scenarios**: Enter a scenario name (e.g., "TELUS Router 5GHz"), optionally specify a server ID or interface, set the number of tests, and click "Add Scenario"

2. **Run Tests**: Click "Run All Scenarios" to execute all tests sequentially

3. **Monitor Progress**: Watch the real-time charts and log output as tests run

4. **Compare Results**: After tests complete, click "Compare Scenarios" to see detailed comparisons including:
   - Average download/upload speeds per scenario
   - Speed trends across all runs
   - Min/max statistics
   - All individual results in a table

## Speedtest CLI Options

The app uses these speedtest CLI options:
- `-s SERVER_ID`: Specify a server from the server list
- `-I INTERFACE`: Bind to a specific network interface
- `-f json`: JSON output format for parsing

To find available servers:
```bash
speedtest -L
```

## Example Scenarios

1. **Compare Networks**:
   - Scenario 1: "Home WiFi" (no special settings)
   - Scenario 2: "Mobile Hotspot" (different interface)

2. **Compare Servers**:
   - Scenario 1: "Local Server" (server-id: 12345)
   - Scenario 2: "Remote Server" (server-id: 67890)

3. **Compare Interfaces**:
   - Scenario 1: "WiFi" (interface: en0)
   - Scenario 2: "Ethernet" (interface: en1)
