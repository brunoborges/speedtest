#!/usr/bin/env python3
"""
Speedtest Runner - Runs speedtest 5 times and plots the results.
"""

import subprocess
import json
import argparse
import matplotlib.pyplot as plt
from datetime import datetime

def run_speedtest():
    """Run speedtest and return parsed JSON result."""
    print("Running speedtest...")
    result = subprocess.run(
        ["speedtest", "-f", "json"],
        capture_output=True,
        text=True
    )
    if result.returncode != 0:
        print(f"Error running speedtest: {result.stderr}")
        return None
    return json.loads(result.stdout)

def bytes_to_mbps(bandwidth_bytes):
    """Convert bandwidth from bytes/sec to Mbps."""
    return (bandwidth_bytes * 8) / 1_000_000

def main():
    parser = argparse.ArgumentParser(description='Run speedtest multiple times and plot results.')
    parser.add_argument('network_name', help='Name of the WiFi network being tested')
    parser.add_argument('-n', '--num-runs', type=int, default=5, help='Number of speedtest runs (default: 5)')
    args = parser.parse_args()
    
    network_name = args.network_name
    num_runs = args.num_runs
    
    results = []
    
    print(f"Running speedtest {num_runs} times on network: {network_name}\n")
    
    for i in range(num_runs):
        print(f"Test {i + 1}/{num_runs}")
        result = run_speedtest()
        if result:
            results.append(result)
            download_mbps = bytes_to_mbps(result['download']['bandwidth'])
            upload_mbps = bytes_to_mbps(result['upload']['bandwidth'])
            ping = result['ping']['latency']
            print(f"  Download: {download_mbps:.2f} Mbps")
            print(f"  Upload: {upload_mbps:.2f} Mbps")
            print(f"  Ping: {ping:.2f} ms\n")
    
    if not results:
        print("No results to plot.")
        return
    
    # Extract data for plotting
    test_numbers = list(range(1, len(results) + 1))
    download_speeds = [bytes_to_mbps(r['download']['bandwidth']) for r in results]
    upload_speeds = [bytes_to_mbps(r['upload']['bandwidth']) for r in results]
    ping_latencies = [r['ping']['latency'] for r in results]
    
    # Create figure with subplots
    fig, axes = plt.subplots(2, 1, figsize=(10, 8))
    fig.suptitle(f"Speedtest Results - {network_name}\n{results[0]['isp']} to {results[0]['server']['name']} ({results[0]['server']['location']})", 
                 fontsize=12, fontweight='bold')
    
    # Plot 1: Download and Upload speeds
    ax1 = axes[0]
    bar_width = 0.35
    x = range(len(test_numbers))
    
    bars1 = ax1.bar([i - bar_width/2 for i in x], download_speeds, bar_width, 
                    label='Download', color='#2ecc71', edgecolor='black')
    bars2 = ax1.bar([i + bar_width/2 for i in x], upload_speeds, bar_width, 
                    label='Upload', color='#3498db', edgecolor='black')
    
    ax1.set_xlabel('Test Number')
    ax1.set_ylabel('Speed (Mbps)')
    ax1.set_title('Download & Upload Speeds')
    ax1.set_xticks(x)
    ax1.set_xticklabels(test_numbers)
    ax1.legend()
    ax1.grid(axis='y', alpha=0.3)
    
    # Add value labels on bars
    for bar in bars1:
        height = bar.get_height()
        ax1.annotate(f'{height:.1f}',
                     xy=(bar.get_x() + bar.get_width() / 2, height),
                     xytext=(0, 3), textcoords="offset points",
                     ha='center', va='bottom', fontsize=8)
    for bar in bars2:
        height = bar.get_height()
        ax1.annotate(f'{height:.1f}',
                     xy=(bar.get_x() + bar.get_width() / 2, height),
                     xytext=(0, 3), textcoords="offset points",
                     ha='center', va='bottom', fontsize=8)
    
    # Plot 2: Ping latency
    ax2 = axes[1]
    ax2.plot(test_numbers, ping_latencies, marker='o', linewidth=2, markersize=8, 
             color='#e74c3c', label='Ping Latency')
    ax2.fill_between(test_numbers, ping_latencies, alpha=0.3, color='#e74c3c')
    ax2.set_xlabel('Test Number')
    ax2.set_ylabel('Latency (ms)')
    ax2.set_title('Ping Latency')
    ax2.set_xticks(test_numbers)
    ax2.grid(alpha=0.3)
    
    # Add value labels
    for i, ping in enumerate(ping_latencies):
        ax2.annotate(f'{ping:.1f}', (test_numbers[i], ping), 
                     textcoords="offset points", xytext=(0, 10), 
                     ha='center', fontsize=9)
    
    # Add summary statistics
    avg_download = sum(download_speeds) / len(download_speeds)
    avg_upload = sum(upload_speeds) / len(upload_speeds)
    avg_ping = sum(ping_latencies) / len(ping_latencies)
    
    summary = (f"Averages: Download: {avg_download:.2f} Mbps | "
               f"Upload: {avg_upload:.2f} Mbps | Ping: {avg_ping:.2f} ms")
    fig.text(0.5, 0.02, summary, ha='center', fontsize=10, 
             bbox=dict(boxstyle='round', facecolor='wheat', alpha=0.5))
    
    plt.tight_layout(rect=[0, 0.05, 1, 0.95])
    
    # Save the plot
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    safe_network_name = network_name.replace(' ', '_').replace('/', '-')
    filename = f"speedtest_{safe_network_name}_{timestamp}.png"
    plt.savefig(filename, dpi=150, bbox_inches='tight')
    print(f"Chart saved as: {filename}")
    
    # Also save raw results as JSON
    results_filename = f"speedtest_{safe_network_name}_{timestamp}.json"
    results_data = {
        'network_name': network_name,
        'timestamp': timestamp,
        'results': results
    }
    with open(results_filename, 'w') as f:
        json.dump(results_data, f, indent=2)
    print(f"Raw results saved as: {results_filename}")
    
    plt.show()

if __name__ == "__main__":
    main()
