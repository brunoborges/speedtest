# SpeedTest Tools

A collection of tools for running and analyzing network speed tests using the [Ookla Speedtest CLI](https://www.speedtest.net/apps/cli). Includes both a **Python CLI** for quick command-line testing and a **JavaFX GUI** for interactive scenario-based testing.

## Prerequisites

### Install Speedtest CLI

Both tools require the official Ookla Speedtest CLI to be installed on your system.

#### macOS (Homebrew)

```bash
brew tap teamookla/speedtest
brew install speedtest
```

#### Linux (Debian/Ubuntu)

```bash
sudo apt-get install curl
curl -s https://packagecloud.io/install/repositories/ookla/speedtest-cli/script.deb.sh | sudo bash
sudo apt-get install speedtest
```

#### Linux (Fedora/CentOS/RHEL)

```bash
curl -s https://packagecloud.io/install/repositories/ookla/speedtest-cli/script.rpm.sh | sudo bash
sudo yum install speedtest
```

#### Windows

Download the installer from: https://www.speedtest.net/apps/cli

#### Verify Installation

```bash
speedtest --version
```

On first run, you'll need to accept the license:

```bash
speedtest
```

---

## Option 1: Python CLI Tools

Command-line tools for running speed tests and comparing network results with visualization.

### Features

- Run multiple speed tests and generate charts
- Compare results between different networks
- Export results to JSON for later analysis
- Generate PNG charts with download/upload speeds and ping latency

### Setup

```bash
cd python

# Create and activate virtual environment
python3 -m venv ../.venv
source ../.venv/bin/activate

# Install dependencies
pip install -r requirements.txt
```

Or if the virtual environment is already configured:

```bash
source .venv/bin/activate
```

### Usage

#### Run Speed Tests

Run multiple speed tests on a network and generate a chart:

```bash
python speedtest_runner.py "My WiFi Network"
```

Options:
- `-n, --num-runs` - Number of tests to run (default: 5)

Example with custom run count:

```bash
python speedtest_runner.py "Home 5GHz" -n 10
```

This will:
1. Run the specified number of speed tests
2. Display results in real-time
3. Generate a PNG chart with download/upload speeds and ping latency
4. Save raw results to a JSON file

Output files are saved with timestamps:
- `speedtest_My_WiFi_Network_20260119_143022.png` - Chart image
- `speedtest_My_WiFi_Network_20260119_143022.json` - Raw results

#### Compare Networks

Compare speed test results between two networks:

```bash
python compare_networks.py results_network1.json results_network2.json
```

Options:
- `-o, --output` - Custom output filename (without extension)

Example:

```bash
python compare_networks.py speedtest_Home_5GHz.json speedtest_Coffee_Shop.json -o comparison
```

This generates a comparison chart showing:
- Average download/upload speeds with standard deviation
- Ping latency comparison
- Speed distribution box plots

---

## Option 2: JavaFX GUI Application

A graphical application for running and comparing multiple test scenarios.

### Features

- **Multiple Scenarios**: Create different test scenarios (WiFi, Ethernet, different servers)
- **Configurable Parameters**: Server ID, network interface, test count
- **Real-time Charts**: Watch speeds as tests run
- **Scenario Comparison**: Compare results with detailed statistics

### Requirements

- Java 21 or later
- Maven 3.8+

### Running the Application

#### Using Maven

```bash
cd speedtest-fx
mvn javafx:run
```

#### Using the Run Script

```bash
cd speedtest-fx
./run.sh
```

### How to Use

1. **Add Scenarios**: Enter a scenario name (e.g., "Home WiFi 5GHz"), optionally specify a server ID or interface, set the test count, and click "Add Scenario"

2. **Run Tests**: Click "Run All Scenarios" to execute all tests sequentially

3. **Monitor Progress**: Watch real-time charts and log output as tests run

4. **Compare Results**: Click "Compare Scenarios" to see detailed comparisons

### Finding Server IDs

To specify a particular speed test server, first list available servers:

```bash
speedtest -L
```

Then use the server ID when creating a scenario.

### Example Scenarios

| Scenario | Description | Settings |
|----------|-------------|----------|
| Home WiFi | Default WiFi connection | No special settings |
| Ethernet | Wired connection | Interface: `en1` |
| Local Server | Nearby test server | Server ID from `speedtest -L` |
| Remote Server | Distant server for comparison | Different server ID |

---

## Comparing the Options

| Feature | Python CLI | JavaFX GUI |
|---------|------------|------------|
| Interface | Command-line | Graphical |
| Real-time charts | After completion | During tests |
| Multiple scenarios | Run separately, compare later | Manage in one session |
| Best for | Automation, scripting | Interactive exploration |
| Output | PNG + JSON files | In-app visualization |

---

## Troubleshooting

### "speedtest: command not found"

Make sure the Speedtest CLI is installed and in your PATH. See the installation instructions above.

### Python: "No module named 'matplotlib'"

Make sure you've activated the virtual environment and installed dependencies:

```bash
source .venv/bin/activate
pip install -r python/requirements.txt
```

### Java: "Error: JavaFX runtime components are missing"

Make sure you're running with Maven or the provided run script, which handle JavaFX module configuration.

### Permission denied on first run

The Speedtest CLI requires you to accept the license on first use. Run `speedtest` once manually to accept.

---

## License

This project uses the Ookla Speedtest CLI. Please review Ookla's terms of service at https://www.speedtest.net/about/terms
