#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
多目的最適化シミュレーション結果の可視化（軽量版）
MOFA vs MOHS の比較グラフを生成
"""

import os
import sys

# プロジェクトの results/ を出力先に設定
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_DIR = os.path.dirname(SCRIPT_DIR)
RESULTS_DIR = os.path.join(PROJECT_DIR, 'results')
os.makedirs(RESULTS_DIR, exist_ok=True)

# matplotlibの設定
import matplotlib
matplotlib.use('Agg')  # 非対話モード

import matplotlib.pyplot as plt
import numpy as np

# フォント設定
plt.rcParams['font.size'] = 12
plt.rcParams['axes.titlesize'] = 14
plt.rcParams['axes.labelsize'] = 12

def create_metrics_comparison():
    """評価指標の比較棒グラフ"""
    
    # 実験結果データ（ターミナル出力から取得）
    problems = ['SCH', 'ZDT1', 'ZDT2', 'ZDT3']
    
    # Hypervolume (高いほど良い)
    hv_mofa = [1.15, 2.37, 1.95, 2.50]
    hv_mohs = [0.31, 3.47, 3.09, 4.61]
    
    # Cover Rate (高いほど良い)
    cr_mofa = [12.92, 0.015, 0.000003, 0.022]
    cr_mohs = [9.35, 1.056, 0.970, 1.568]
    
    # Spread (低いほど良い)
    spread_mofa = [0.64, 0.88, 0.27, 0.89]
    spread_mohs = [1.98, 1.53, 1.55, 1.57]
    
    # Archive Size
    archive_mofa = [6, 46, 1, 56]
    archive_mohs = [100, 100, 100, 100]
    
    fig, axes = plt.subplots(2, 2, figsize=(14, 10))
    fig.suptitle('MOFA vs MOHS: Performance Comparison', fontsize=16, fontweight='bold')
    
    x = np.arange(len(problems))
    width = 0.35
    colors = {'MOFA': '#3498db', 'MOHS': '#e74c3c'}
    
    # Hypervolume
    ax = axes[0, 0]
    bars1 = ax.bar(x - width/2, hv_mofa, width, label='MOFA', color=colors['MOFA'])
    bars2 = ax.bar(x + width/2, hv_mohs, width, label='MOHS', color=colors['MOHS'])
    ax.set_xlabel('Problem')
    ax.set_ylabel('Hypervolume')
    ax.set_title('Hypervolume (higher is better)')
    ax.set_xticks(x)
    ax.set_xticklabels(problems)
    ax.legend()
    ax.grid(axis='y', alpha=0.3)
    for bar, val in zip(bars1, hv_mofa):
        ax.annotate(f'{val:.2f}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                   ha='center', va='bottom', fontsize=9)
    for bar, val in zip(bars2, hv_mohs):
        ax.annotate(f'{val:.2f}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                   ha='center', va='bottom', fontsize=9)
    
    # Cover Rate (対数スケール)
    ax = axes[0, 1]
    cr_mofa_plot = [max(v, 1e-6) for v in cr_mofa]  # 対数スケール用に最小値を設定
    cr_mohs_plot = [max(v, 1e-6) for v in cr_mohs]
    bars1 = ax.bar(x - width/2, cr_mofa_plot, width, label='MOFA', color=colors['MOFA'])
    bars2 = ax.bar(x + width/2, cr_mohs_plot, width, label='MOHS', color=colors['MOHS'])
    ax.set_xlabel('Problem')
    ax.set_ylabel('Cover Rate (log scale)')
    ax.set_title('Cover Rate (higher is better)')
    ax.set_xticks(x)
    ax.set_xticklabels(problems)
    ax.set_yscale('log')
    ax.legend()
    ax.grid(axis='y', alpha=0.3)
    
    # Spread
    ax = axes[1, 0]
    bars1 = ax.bar(x - width/2, spread_mofa, width, label='MOFA', color=colors['MOFA'])
    bars2 = ax.bar(x + width/2, spread_mohs, width, label='MOHS', color=colors['MOHS'])
    ax.set_xlabel('Problem')
    ax.set_ylabel('Spread')
    ax.set_title('Spread (lower is better)')
    ax.set_xticks(x)
    ax.set_xticklabels(problems)
    ax.legend()
    ax.grid(axis='y', alpha=0.3)
    for bar, val in zip(bars1, spread_mofa):
        ax.annotate(f'{val:.2f}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                   ha='center', va='bottom', fontsize=9)
    for bar, val in zip(bars2, spread_mohs):
        ax.annotate(f'{val:.2f}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                   ha='center', va='bottom', fontsize=9)
    
    # Archive Size
    ax = axes[1, 1]
    bars1 = ax.bar(x - width/2, archive_mofa, width, label='MOFA', color=colors['MOFA'])
    bars2 = ax.bar(x + width/2, archive_mohs, width, label='MOHS', color=colors['MOHS'])
    ax.set_xlabel('Problem')
    ax.set_ylabel('Archive Size')
    ax.set_title('Archive Size (Number of Solutions)')
    ax.set_xticks(x)
    ax.set_xticklabels(problems)
    ax.legend()
    ax.grid(axis='y', alpha=0.3)
    for bar, val in zip(bars1, archive_mofa):
        ax.annotate(f'{val}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                   ha='center', va='bottom', fontsize=9)
    for bar, val in zip(bars2, archive_mohs):
        ax.annotate(f'{val}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                   ha='center', va='bottom', fontsize=9)
    
    plt.tight_layout()
    outpath = os.path.join(RESULTS_DIR, 'metrics_comparison.png')
    plt.savefig(outpath, dpi=150, bbox_inches='tight')
    plt.close()
    print("Saved:", outpath)

def create_winner_heatmap():
    """勝者分析ヒートマップ"""
    
    problems = ['SCH', 'ZDT1', 'ZDT2', 'ZDT3']
    metrics = ['Hypervolume', 'CR', 'Spread', 'Archive']
    
    # 勝者マトリクス: 1=MOFA, -1=MOHS, 0=TIE
    # Spreadは低いほど良いので注意
    winners = np.array([
        [1, 1, 1, -1],   # SCH: MOFA wins HV/CR/Spread, MOHS wins Archive
        [-1, -1, 1, -1], # ZDT1: MOHS wins HV/CR/Archive, MOFA wins Spread
        [-1, -1, 1, -1], # ZDT2: MOHS wins HV/CR/Archive, MOFA wins Spread
        [-1, -1, 1, -1], # ZDT3: MOHS wins HV/CR/Archive, MOFA wins Spread
    ])
    
    fig, ax = plt.subplots(figsize=(10, 6))
    
    # ヒートマップ作成
    cmap = plt.cm.RdYlBu
    im = ax.imshow(winners, cmap=cmap, aspect='auto', vmin=-1, vmax=1)
    
    ax.set_xticks(np.arange(len(metrics)))
    ax.set_yticks(np.arange(len(problems)))
    ax.set_xticklabels(metrics)
    ax.set_yticklabels(problems)
    
    # 各セルにラベル
    for i in range(len(problems)):
        for j in range(len(metrics)):
            if winners[i, j] == 1:
                text = "MOFA"
                color = 'white'
            elif winners[i, j] == -1:
                text = "MOHS"
                color = 'white'
            else:
                text = "TIE"
                color = 'black'
            ax.text(j, i, text, ha='center', va='center', 
                   color=color, fontweight='bold', fontsize=11)
    
    ax.set_title('Winner Analysis by Problem and Metric', fontsize=14, fontweight='bold')
    plt.colorbar(im, ax=ax, label='MOFA ← → MOHS')
    
    plt.tight_layout()
    outpath = os.path.join(RESULTS_DIR, 'winner_analysis.png')
    plt.savefig(outpath, dpi=150, bbox_inches='tight')
    plt.close()
    print("Saved:", outpath)

def create_pareto_fronts():
    """理論的パレートフロントの描画"""
    
    fig, axes = plt.subplots(2, 2, figsize=(14, 12))
    fig.suptitle('Pareto Front Shapes for Benchmark Problems', fontsize=16, fontweight='bold')
    
    # SCH
    ax = axes[0, 0]
    x = np.linspace(0, 2, 100)
    f1 = x ** 2
    f2 = (x - 2) ** 2
    ax.plot(f1, f2, 'g-', linewidth=3, label='True Pareto Front')
    ax.scatter([0, 4], [4, 0], c='green', s=100, zorder=5)
    ax.set_xlabel('f1 = x²')
    ax.set_ylabel('f2 = (x-2)²')
    ax.set_title('SCH Problem (Convex)')
    ax.legend()
    ax.grid(True, alpha=0.3)
    ax.set_xlim(-0.5, 5)
    ax.set_ylim(-0.5, 5)
    
    # ZDT1
    ax = axes[0, 1]
    f1 = np.linspace(0, 1, 100)
    f2 = 1 - np.sqrt(f1)
    ax.plot(f1, f2, 'g-', linewidth=3, label='True Pareto Front')
    ax.fill_between(f1, f2, 1.1, alpha=0.2, color='gray', label='Dominated Region')
    ax.set_xlabel('f1')
    ax.set_ylabel('f2 = 1 - √f1')
    ax.set_title('ZDT1 Problem (Convex)')
    ax.legend()
    ax.grid(True, alpha=0.3)
    ax.set_xlim(-0.05, 1.1)
    ax.set_ylim(-0.05, 1.1)
    
    # ZDT2
    ax = axes[1, 0]
    f1 = np.linspace(0, 1, 100)
    f2 = 1 - f1 ** 2
    ax.plot(f1, f2, 'g-', linewidth=3, label='True Pareto Front')
    ax.fill_between(f1, f2, 1.1, alpha=0.2, color='gray', label='Dominated Region')
    ax.set_xlabel('f1')
    ax.set_ylabel('f2 = 1 - f1²')
    ax.set_title('ZDT2 Problem (Concave)')
    ax.legend()
    ax.grid(True, alpha=0.3)
    ax.set_xlim(-0.05, 1.1)
    ax.set_ylim(-0.05, 1.1)
    
    # ZDT3
    ax = axes[1, 1]
    f1 = np.linspace(0.001, 0.852, 500)
    f2 = 1 - np.sqrt(f1) - f1 * np.sin(10 * np.pi * f1)
    ax.plot(f1, f2, 'g-', linewidth=3, label='True Pareto Front')
    ax.set_xlabel('f1')
    ax.set_ylabel('f2')
    ax.set_title('ZDT3 Problem (Discontinuous)')
    ax.legend()
    ax.grid(True, alpha=0.3)
    ax.set_xlim(-0.05, 1.0)
    ax.set_ylim(-1.0, 1.5)
    
    plt.tight_layout()
    outpath = os.path.join(RESULTS_DIR, 'pareto_fronts.png')
    plt.savefig(outpath, dpi=150, bbox_inches='tight')
    plt.close()
    print("Saved:", outpath)

def create_summary_table():
    """サマリーテーブルを表示"""
    print("\n" + "="*70)
    print("               EXPERIMENTAL RESULTS SUMMARY")
    print("="*70)
    
    data = [
        ("SCH", "Convex", 
         {"RNI": "1.00", "CR": "12.92", "HV": "1.15", "Spread": "0.64", "Size": "6"},
         {"RNI": "1.00", "CR": "9.35", "HV": "0.31", "Spread": "1.98", "Size": "100"}),
        ("ZDT1", "Convex",
         {"RNI": "1.00", "CR": "0.015", "HV": "2.37", "Spread": "0.88", "Size": "46"},
         {"RNI": "1.00", "CR": "1.056", "HV": "3.47", "Spread": "1.53", "Size": "100"}),
        ("ZDT2", "Concave",
         {"RNI": "1.00", "CR": "0.000", "HV": "1.95", "Spread": "0.27", "Size": "1"},
         {"RNI": "1.00", "CR": "0.970", "HV": "3.09", "Spread": "1.55", "Size": "100"}),
        ("ZDT3", "Discontinuous",
         {"RNI": "1.00", "CR": "0.022", "HV": "2.50", "Spread": "0.89", "Size": "56"},
         {"RNI": "1.00", "CR": "1.568", "HV": "4.61", "Spread": "1.57", "Size": "100"}),
    ]
    
    for problem, shape, mofa, mohs in data:
        print(f"\n【{problem}】 ({shape} Pareto Front)")
        print("-"*60)
        print(f"  {'Metric':<12} {'MOFA':<15} {'MOHS':<15} {'Winner':<10}")
        print("-"*60)
        
        for metric in ["RNI", "CR", "HV", "Spread", "Size"]:
            mofa_val = mofa[metric]
            mohs_val = mohs[metric]
            
            try:
                m_f = float(mofa_val)
                m_h = float(mohs_val)
                if metric == "Spread":  # lower is better
                    winner = "MOFA" if m_f < m_h else "MOHS"
                else:  # higher is better
                    winner = "MOFA" if m_f > m_h else "MOHS"
            except:
                winner = "-"
            
            print(f"  {metric:<12} {mofa_val:<15} {mohs_val:<15} {winner:<10}")
    
    print("\n" + "="*70)
    print("Overall Winner by Metric:")
    print("-"*70)
    print("  Hypervolume: MOHS (wins 3/4 problems)")
    print("  Cover Rate:  MOFA for SCH, MOHS for ZDT series")
    print("  Spread:      MOFA (wins 4/4 problems)")
    print("  Archive:     MOHS (always finds 100 solutions)")
    print("="*70)

def main():
    print("="*60)
    print("Multi-Objective Optimization Results Visualization")
    print("="*60)
    
    # サマリーテーブル表示
    create_summary_table()
    
    # グラフ生成
    print("\n" + "="*60)
    print("Generating plots...")
    print("="*60)
    
    try:
        create_metrics_comparison()
    except Exception as e:
        print(f"Error creating metrics comparison: {e}")
    
    try:
        create_winner_heatmap()
    except Exception as e:
        print(f"Error creating winner heatmap: {e}")
    
    try:
        create_pareto_fronts()
    except Exception as e:
        print(f"Error creating pareto fronts: {e}")
    
    print("\n" + "="*60)
    print("All plots saved to current directory!")
    print("="*60)

if __name__ == "__main__":
    main()
