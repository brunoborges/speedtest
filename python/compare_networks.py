#!/usr/bin/env python3
"""
Compare speedtest results between two networks.
"""

import json
import argparse
import matplotlib.pyplot as plt
import numpy as np
from datetime import datetime

def bytes_to_mbps(bandwidth_bytes):
    """Convert bandwidth from bytes/sec to Mbps."""
    return (bandwidth_bytes * 8) / 1_000_000

def load_results(filepath):
    """Load results from JSON file."""
    with open(filepath, 'r') as f:
        data = json.load(f)
    
    # Handle both old format (list) and new format (dict with network_name)
    if isinstance(data, list):
        return {'network_name': 'Unknown', 'results': data}
    return data

def extract_stats(results):
    """Extract statistics from results."""
    downloads = [bytes_to_mbps(r['download']['bandwidth']) for r in results]
    uploads = [bytes_to_mbps(r['upload']['bandwidth']) for r in results]
    pings = [r['ping']['latency'] for r in results]
    
    return {
        'download': {
            'values': downloads,
            'avg': np.mean(downloads),
            'min': np.min(downloads),
            'max': np.max(downloads),
            'std': np.std(downloads)
        },
        'upload': {
            'values': uploads,
            'avg': np.mean(uploads),
            'min': np.min(uploads),
            'max': np.max(uploads),
            'std': np.std(uploads)
        },
        'ping': {
            'values': pings,
            'avg': np.mean(pings),
            'min': np.min(pings),
            'max': np.max(pings),
            'std': np.std(pings)
        }
    }

def main():
    parser = argparse.ArgumentParser(description='Compare speedtest results between two networks.')
    parser.add_argument('file1', help='First JSON results file')
    parser.add_argument('file2', help='Second JSON results file')
    parser.add_argument('-o', '--output', help='Output filename (without extension)', default=None)
    args = parser.parse_args()
    
    # Load results
    data1 = load_results(args.file1)
    data2 = load_results(args.file2)
    
    network1 = data1.get('network_name', 'Network 1')
    network2 = data2.get('network_name', 'Network 2')
    
    stats1 = extract_stats(data1['results'])
    stats2 = extract_stats(data2['results'])
    
    # Create comparison figure
    fig, axes = plt.subplots(2, 2, figsize=(14, 10))
    fig.suptitle(f'Network Comparison: {network1} vs {network2}', fontsize=14, fontweight='bold')
    
    colors = {'net1': '#3498db', 'net2': '#e74c3c'}
    
    # Plot 1: Average speeds comparison (bar chart)
    ax1 = axes[0, 0]
    x = np.arange(2)
    width = 0.35
    
    bars1 = ax1.bar(x - width/2, [stats1['download']['avg'], stats1['upload']['avg']], 
                    width, label=network1, color=colors['net1'], edgecolor='black')
    bars2 = ax1.bar(x + width/2, [stats2['download']['avg'], stats2['upload']['avg']], 
                    width, label=network2, color=colors['net2'], edgecolor='black')
    
    # Add error bars for standard deviation
    ax1.errorbar(x - width/2, [stats1['download']['avg'], stats1['upload']['avg']], 
                 yerr=[stats1['download']['std'], stats1['upload']['std']], 
                 fmt='none', color='black', capsize=5)
    ax1.errorbar(x + width/2, [stats2['download']['avg'], stats2['upload']['avg']], 
                 yerr=[stats2['download']['std'], stats2['upload']['std']], 
                 fmt='none', color='black', capsize=5)
    
    ax1.set_ylabel('Speed (Mbps)')
    ax1.set_title('Average Speeds (with std dev)')
    ax1.set_xticks(x)
    ax1.set_xticklabels(['Download', 'Upload'])
    ax1.legend()
    ax1.grid(axis='y', alpha=0.3)
    
    # Add value labels
    for bar in bars1:
        height = bar.get_height()
        ax1.annotate(f'{height:.1f}', xy=(bar.get_x() + bar.get_width()/2, height),
                     xytext=(0, 3), textcoords="offset points", ha='center', fontsize=9)
    for bar in bars2:
        height = bar.get_height()
        ax1.annotate(f'{height:.1f}', xy=(bar.get_x() + bar.get_width()/2, height),
                     xytext=(0, 3), textcoords="offset points", ha='center', fontsize=9)
    
    # Plot 2: Ping comparison (bar chart)
    ax2 = axes[0, 1]
    x = np.arange(1)
    
    bar1 = ax2.bar(x - width/2, [stats1['ping']['avg']], width, 
                   label=network1, color=colors['net1'], edgecolor='black')
    bar2 = ax2.bar(x + width/2, [stats2['ping']['avg']], width, 
                   label=network2, color=colors['net2'], edgecolor='black')
    
    ax2.errorbar(x - width/2, [stats1['ping']['avg']], yerr=[stats1['ping']['std']], 
                 fmt='none', color='black', capsize=5)
    ax2.errorbar(x + width/2, [stats2['ping']['avg']], yerr=[stats2['ping']['std']], 
                 fmt='none', color='black', capsize=5)
    
    ax2.set_ylabel('Latency (ms)')
    ax2.set_title('Average Ping Latency (with std dev)')
    ax2.set_xticks(x)
    ax2.set_xticklabels(['Ping'])
    ax2.legend()
    ax2.grid(axis='y', alpha=0.3)
    
    ax2.annotate(f'{stats1["ping"]["avg"]:.1f}', xy=(x[0] - width/2, stats1['ping']['avg']),
                 xytext=(0, 3), textcoords="offset points", ha='center', fontsize=9)
    ax2.annotate(f'{stats2["ping"]["avg"]:.1f}', xy=(x[0] + width/2, stats2['ping']['avg']),
                 xytext=(0, 3), textcoords="offset points", ha='center', fontsize=9)
    
    # Plot 3: Download speed distribution (box plot)
    ax3 = axes[1, 0]
    bp = ax3.boxplot([stats1['download']['values'], stats2['download']['values']], 
                      labels=[network1, network2], patch_artist=True)
    bp['boxes'][0].set_facecolor(colors['net1'])
    bp['boxes'][1].set_facecolor(colors['net2'])
    ax3.set_ylabel('Speed (Mbps)')
    ax3.set_title('Download Speed Distribution')
    ax3.grid(axis='y', alpha=0.3)
    
    # Plot 4: Upload speed distribution (box plot)
    ax4 = axes[1, 1]
    bp = ax4.boxplot([stats1['upload']['values'], stats2['upload']['values']], 
                      labels=[network1, network2], patch_artist=True)
    bp['boxes'][0].set_facecolor(colors['net1'])
    bp['boxes'][1].set_facecolor(colors['net2'])
    ax4.set_ylabel('Speed (Mbps)')
    ax4.set_title('Upload Speed Distribution')
    ax4.grid(axis='y', alpha=0.3)
    
    # Add summary table at bottom
    summary_text = (
        f"┌{'─'*50}┬{'─'*50}┐\n"
        f"│ {network1:^48} │ {network2:^48} │\n"
        f"├{'─'*50}┼{'─'*50}┤\n"
        f"│ Download: {stats1['download']['avg']:6.1f} Mbps (±{stats1['download']['std']:.1f})          │ Download: {stats2['download']['avg']:6.1f} Mbps (±{stats2['download']['std']:.1f})          │\n"
        f"│ Upload:   {stats1['upload']['avg']:6.1f} Mbps (±{stats1['upload']['std']:.1f})          │ Upload:   {stats2['upload']['avg']:6.1f} Mbps (±{stats2['upload']['std']:.1f})          │\n"
        f"│ Ping:     {stats1['ping']['avg']:6.1f} ms   (±{stats1['ping']['std']:.1f})            │ Ping:     {stats2['ping']['avg']:6.1f} ms   (±{stats2['ping']['std']:.1f})            │\n"
        f"└{'─'*50}┴{'─'*50}┘"
    )
    
    plt.tight_layout(rect=[0, 0.08, 1, 0.95])
    
    # Determine winner for each category
    dl_winner = network1 if stats1['download']['avg'] > stats2['download']['avg'] else network2
    ul_winner = network1 if stats1['upload']['avg'] > stats2['upload']['avg'] else network2
    ping_winner = network1 if stats1['ping']['avg'] < stats2['ping']['avg'] else network2
    
    summary = f"Winners → Download: {dl_winner} | Upload: {ul_winner} | Ping: {ping_winner}"
    fig.text(0.5, 0.02, summary, ha='center', fontsize=11, 
             bbox=dict(boxstyle='round', facecolor='lightgreen', alpha=0.7))
    
    # Save the plot
    if args.output:
        filename = f"{args.output}.png"
    else:
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        safe_name1 = network1.replace(' ', '_').replace('/', '-')
        safe_name2 = network2.replace(' ', '_').replace('/', '-')
        filename = f"compare_{safe_name1}_vs_{safe_name2}_{timestamp}.png"
    
    plt.savefig(filename, dpi=150, bbox_inches='tight')
    print(f"Comparison chart saved as: {filename}")
    
    # Print text summary
    print(f"\n{'='*60}")
    print(f"COMPARISON: {network1} vs {network2}")
    print(f"{'='*60}")
    print(f"\n{network1}:")
    print(f"  Download: {stats1['download']['avg']:.1f} Mbps (min: {stats1['download']['min']:.1f}, max: {stats1['download']['max']:.1f})")
    print(f"  Upload:   {stats1['upload']['avg']:.1f} Mbps (min: {stats1['upload']['min']:.1f}, max: {stats1['upload']['max']:.1f})")
    print(f"  Ping:     {stats1['ping']['avg']:.1f} ms (min: {stats1['ping']['min']:.1f}, max: {stats1['ping']['max']:.1f})")
    print(f"\n{network2}:")
    print(f"  Download: {stats2['download']['avg']:.1f} Mbps (min: {stats2['download']['min']:.1f}, max: {stats2['download']['max']:.1f})")
    print(f"  Upload:   {stats2['upload']['avg']:.1f} Mbps (min: {stats2['upload']['min']:.1f}, max: {stats2['upload']['max']:.1f})")
    print(f"  Ping:     {stats2['ping']['avg']:.1f} ms (min: {stats2['ping']['min']:.1f}, max: {stats2['ping']['max']:.1f})")
    print(f"\n{'='*60}")
    print(f"WINNERS:")
    print(f"  Download: {dl_winner} ({abs(stats1['download']['avg'] - stats2['download']['avg']):.1f} Mbps faster)")
    print(f"  Upload:   {ul_winner} ({abs(stats1['upload']['avg'] - stats2['upload']['avg']):.1f} Mbps faster)")
    print(f"  Ping:     {ping_winner} ({abs(stats1['ping']['avg'] - stats2['ping']['avg']):.1f} ms lower)")
    print(f"{'='*60}\n")
    
    plt.show()

if __name__ == "__main__":
    main()
