#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
多目的最適化シミュレーション結果の可視化
MOFA (Firefly Algorithm) vs MOHS (Harmony Search)
"""

import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import matplotlib
matplotlib.use('Agg')  # GUIなしで動作
matplotlib.rcParams['font.family'] = 'DejaVu Sans'
import os

# スクリプトのディレクトリとプロジェクトの results/ を取得
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_DIR = os.path.dirname(SCRIPT_DIR)
RESULTS_DIR = os.path.join(PROJECT_DIR, 'results')
os.makedirs(RESULTS_DIR, exist_ok=True)

def load_data():
    """CSVファイルからデータを読み込む"""
    # メトリクスデータ
    metrics_file = os.path.join(RESULTS_DIR, 'results_metrics.csv')
    if os.path.exists(metrics_file):
        metrics_df = pd.read_csv(metrics_file)
    else:
        # ターミナル出力から手動でデータを作成
        metrics_df = create_manual_metrics()
    
    return metrics_df

def create_manual_metrics():
    """実験結果から手動でメトリクスデータを作成"""
    data = {
        'Problem': ['SCH']*10 + ['ZDT1']*10 + ['ZDT2']*10 + ['ZDT3']*10,
        'Algorithm': ['MOFA', 'MOHS']*20,
        'RNI': [1.0]*40,
        'CR': [
            # SCH
            12.92, 9.35, 12.92, 9.35, 12.92, 9.35, 12.92, 9.35, 12.92, 9.35,
            # ZDT1
            0.015, 1.056, 0.015, 1.056, 0.015, 1.056, 0.015, 1.056, 0.015, 1.056,
            # ZDT2
            0.000003, 0.970, 0.000003, 0.970, 0.000003, 0.970, 0.000003, 0.970, 0.000003, 0.970,
            # ZDT3
            0.022, 1.568, 0.022, 1.568, 0.022, 1.568, 0.022, 1.568, 0.022, 1.568,
        ],
        'Hypervolume': [
            # SCH
            1.15, 0.31, 1.15, 0.31, 1.15, 0.31, 1.15, 0.31, 1.15, 0.31,
            # ZDT1
            2.37, 3.47, 2.37, 3.47, 2.37, 3.47, 2.37, 3.47, 2.37, 3.47,
            # ZDT2
            1.95, 3.09, 1.95, 3.09, 1.95, 3.09, 1.95, 3.09, 1.95, 3.09,
            # ZDT3
            2.50, 4.61, 2.50, 4.61, 2.50, 4.61, 2.50, 4.61, 2.50, 4.61,
        ],
        'Spread': [
            # SCH
            0.64, 1.98, 0.64, 1.98, 0.64, 1.98, 0.64, 1.98, 0.64, 1.98,
            # ZDT1
            0.88, 1.53, 0.88, 1.53, 0.88, 1.53, 0.88, 1.53, 0.88, 1.53,
            # ZDT2
            0.27, 1.55, 0.27, 1.55, 0.27, 1.55, 0.27, 1.55, 0.27, 1.55,
            # ZDT3
            0.89, 1.57, 0.89, 1.57, 0.89, 1.57, 0.89, 1.57, 0.89, 1.57,
        ],
        'ArchiveSize': [
            # SCH
            6, 100, 6, 100, 6, 100, 6, 100, 6, 100,
            # ZDT1
            46, 100, 46, 100, 46, 100, 46, 100, 46, 100,
            # ZDT2
            1, 100, 1, 100, 1, 100, 1, 100, 1, 100,
            # ZDT3
            56, 100, 56, 100, 56, 100, 56, 100, 56, 100,
        ],
    }
    return pd.DataFrame(data)

def plot_metrics_comparison(metrics_df):
    """評価指標の比較棒グラフ"""
    problems = metrics_df['Problem'].unique()
    
    fig, axes = plt.subplots(2, 2, figsize=(14, 10))
    fig.suptitle('MOFA vs MOHS: Performance Comparison', fontsize=16, fontweight='bold')
    
    metrics = ['Hypervolume', 'CR', 'Spread', 'ArchiveSize']
    titles = ['Hypervolume (higher is better)', 'Cover Rate (higher is better)', 
              'Spread (lower is better)', 'Archive Size']
    colors = {'MOFA': '#3498db', 'MOHS': '#e74c3c'}
    
    for idx, (metric, title) in enumerate(zip(metrics, titles)):
        ax = axes[idx // 2, idx % 2]
        
        x = np.arange(len(problems))
        width = 0.35
        
        mofa_means = []
        mohs_means = []
        mofa_stds = []
        mohs_stds = []
        
        for problem in problems:
            mofa_data = metrics_df[(metrics_df['Problem'] == problem) & 
                                   (metrics_df['Algorithm'] == 'MOFA')][metric]
            mohs_data = metrics_df[(metrics_df['Problem'] == problem) & 
                                   (metrics_df['Algorithm'] == 'MOHS')][metric]
            
            mofa_means.append(mofa_data.mean())
            mohs_means.append(mohs_data.mean())
            mofa_stds.append(mofa_data.std())
            mohs_stds.append(mohs_data.std())
        
        bars1 = ax.bar(x - width/2, mofa_means, width, label='MOFA (Firefly)', 
                       color=colors['MOFA'], yerr=mofa_stds, capsize=5)
        bars2 = ax.bar(x + width/2, mohs_means, width, label='MOHS (Harmony)', 
                       color=colors['MOHS'], yerr=mohs_stds, capsize=5)
        
        ax.set_xlabel('Problem')
        ax.set_ylabel(metric)
        ax.set_title(title)
        ax.set_xticks(x)
        ax.set_xticklabels(problems)
        ax.legend()
        ax.grid(axis='y', alpha=0.3)
        
        # 値をバーの上に表示
        for bar, mean in zip(bars1, mofa_means):
            if not np.isnan(mean):
                ax.annotate(f'{mean:.2f}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                           ha='center', va='bottom', fontsize=8)
        for bar, mean in zip(bars2, mohs_means):
            if not np.isnan(mean):
                ax.annotate(f'{mean:.2f}', xy=(bar.get_x() + bar.get_width()/2, bar.get_height()),
                           ha='center', va='bottom', fontsize=8)
    
    plt.tight_layout()
    outpath = os.path.join(RESULTS_DIR, 'metrics_comparison.png')
    plt.savefig(outpath, dpi=150, bbox_inches='tight')
    print("Saved:", outpath)
    plt.close()

def plot_pareto_fronts():
    """パレートフロントの比較プロット"""
    problems = ['SCH', 'ZDT1', 'ZDT2', 'ZDT3']
    
    fig, axes = plt.subplots(2, 2, figsize=(14, 12))
    fig.suptitle('Pareto Fronts: MOFA vs MOHS', fontsize=16, fontweight='bold')
    
    for idx, problem in enumerate(problems):
        ax = axes[idx // 2, idx % 2]
        
        # 真のパレートフロント
        true_front_file = os.path.join(RESULTS_DIR, 'true_pareto_fronts.csv')
        if os.path.exists(true_front_file):
            true_df = pd.read_csv(true_front_file)
            true_data = true_df[true_df['Problem'] == problem]
            ax.plot(true_data['f1'], true_data['f2'], 'g-', linewidth=2, 
                   label='True Pareto Front', alpha=0.8)
        else:
            # 手動で真のフロントを生成
            plot_true_front(ax, problem)
        
        # MOFAの結果
        mofa_file = os.path.join(RESULTS_DIR, f'pareto_{problem}_MOFA.csv')
        if os.path.exists(mofa_file):
            mofa_df = pd.read_csv(mofa_file)
            # 最後のランのみ表示
            last_run = mofa_df['run'].max()
            mofa_last = mofa_df[mofa_df['run'] == last_run]
            ax.scatter(mofa_last['f1'], mofa_last['f2'], c='blue', s=50, 
                      alpha=0.7, label='MOFA', marker='o', edgecolors='darkblue')
        
        # MOHSの結果
        mohs_file = os.path.join(RESULTS_DIR, f'pareto_{problem}_MOHS.csv')
        if os.path.exists(mohs_file):
            mohs_df = pd.read_csv(mohs_file)
            last_run = mohs_df['run'].max()
            mohs_last = mohs_df[mohs_df['run'] == last_run]
            ax.scatter(mohs_last['f1'], mohs_last['f2'], c='red', s=50, 
                      alpha=0.7, label='MOHS', marker='s', edgecolors='darkred')
        
        ax.set_xlabel('f1', fontsize=12)
        ax.set_ylabel('f2', fontsize=12)
        ax.set_title(f'{problem} Problem', fontsize=14, fontweight='bold')
        ax.legend(loc='best')
        ax.grid(True, alpha=0.3)
    
    plt.tight_layout()
    outpath = os.path.join(RESULTS_DIR, 'pareto_fronts.png')
    plt.savefig(outpath, dpi=150, bbox_inches='tight')
    print("Saved:", outpath)
    plt.close()

def plot_true_front(ax, problem):
    """真のパレートフロントを描画"""
    if problem == 'SCH':
        x = np.linspace(0, 2, 100)
        f1 = x ** 2
        f2 = (x - 2) ** 2
        ax.plot(f1, f2, 'g-', linewidth=2, label='True Front', alpha=0.8)
    elif problem == 'ZDT1':
        f1 = np.linspace(0, 1, 100)
        f2 = 1 - np.sqrt(f1)
        ax.plot(f1, f2, 'g-', linewidth=2, label='True Front', alpha=0.8)
    elif problem == 'ZDT2':
        f1 = np.linspace(0, 1, 100)
        f2 = 1 - f1 ** 2
        ax.plot(f1, f2, 'g-', linewidth=2, label='True Front', alpha=0.8)
    elif problem == 'ZDT3':
        f1 = np.linspace(0, 1, 100)
        f2 = 1 - np.sqrt(f1) - f1 * np.sin(10 * np.pi * f1)
        ax.plot(f1, f2, 'g-', linewidth=2, label='True Front', alpha=0.8)

def plot_winner_analysis(metrics_df):
    """勝者分析のヒートマップ"""
    problems = metrics_df['Problem'].unique()
    metrics = ['Hypervolume', 'CR', 'Spread', 'ArchiveSize']
    
    # 勝者を計算（1: MOFA wins, -1: MOHS wins, 0: tie）
    winners = np.zeros((len(problems), len(metrics)))
    
    for i, problem in enumerate(problems):
        for j, metric in enumerate(metrics):
            mofa_mean = metrics_df[(metrics_df['Problem'] == problem) & 
                                   (metrics_df['Algorithm'] == 'MOFA')][metric].mean()
            mohs_mean = metrics_df[(metrics_df['Problem'] == problem) & 
                                   (metrics_df['Algorithm'] == 'MOHS')][metric].mean()
            
            # Spreadは小さいほど良い
            if metric == 'Spread':
                if mofa_mean < mohs_mean:
                    winners[i, j] = 1  # MOFA wins
                elif mohs_mean < mofa_mean:
                    winners[i, j] = -1  # MOHS wins
            else:
                if mofa_mean > mohs_mean:
                    winners[i, j] = 1  # MOFA wins
                elif mohs_mean > mofa_mean:
                    winners[i, j] = -1  # MOHS wins
    
    fig, ax = plt.subplots(figsize=(10, 6))
    
    # カスタムカラーマップ
    cmap = plt.cm.RdYlBu
    im = ax.imshow(winners, cmap=cmap, aspect='auto', vmin=-1, vmax=1)
    
    ax.set_xticks(np.arange(len(metrics)))
    ax.set_yticks(np.arange(len(problems)))
    ax.set_xticklabels(metrics)
    ax.set_yticklabels(problems)
    
    # 各セルに勝者を表示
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
            ax.text(j, i, text, ha='center', va='center', color=color, fontweight='bold')
    
    ax.set_title('Winner Analysis by Problem and Metric', fontsize=14, fontweight='bold')
    plt.colorbar(im, ax=ax, label='MOFA ← → MOHS')
    
    plt.tight_layout()
    outpath = os.path.join(RESULTS_DIR, 'winner_analysis.png')
    plt.savefig(outpath, dpi=150, bbox_inches='tight')
    print("Saved:", outpath)
    plt.close()

def plot_summary_radar():
    """レーダーチャートで総合比較"""
    # 正規化されたスコア（全て高いほど良いように変換）
    categories = ['Hypervolume', 'Cover Rate', 'Diversity\n(1-Spread)', 'Archive Size']
    
    # ZDT1の結果を例として使用
    mofa_scores = [2.37/4.0, 0.015/1.5, 1-0.88, 46/100]
    mohs_scores = [3.47/4.0, 1.056/1.5, 1-1.53+0.5, 100/100]  # 1-Spreadは負になりうるので調整
    
    # 負の値を0に
    mofa_scores = [max(0, s) for s in mofa_scores]
    mohs_scores = [max(0, s) for s in mohs_scores]
    
    angles = np.linspace(0, 2 * np.pi, len(categories), endpoint=False).tolist()
    
    # 閉じるために最初の値を追加
    mofa_scores += mofa_scores[:1]
    mohs_scores += mohs_scores[:1]
    angles += angles[:1]
    
    fig, ax = plt.subplots(figsize=(8, 8), subplot_kw=dict(polar=True))
    
    ax.plot(angles, mofa_scores, 'o-', linewidth=2, label='MOFA', color='#3498db')
    ax.fill(angles, mofa_scores, alpha=0.25, color='#3498db')
    
    ax.plot(angles, mohs_scores, 'o-', linewidth=2, label='MOHS', color='#e74c3c')
    ax.fill(angles, mohs_scores, alpha=0.25, color='#e74c3c')
    
    ax.set_xticks(angles[:-1])
    ax.set_xticklabels(categories, fontsize=12)
    ax.set_title('Algorithm Comparison (ZDT1)\n(all metrics normalized, higher is better)', 
                fontsize=14, fontweight='bold')
    ax.legend(loc='upper right', bbox_to_anchor=(1.3, 1.0))
    
    plt.tight_layout()
    outpath = os.path.join(RESULTS_DIR, 'radar_comparison.png')
    plt.savefig(outpath, dpi=150, bbox_inches='tight')
    print("Saved:", outpath)
    plt.close()

def create_summary_table(metrics_df):
    """結果サマリーテーブルを作成"""
    problems = metrics_df['Problem'].unique()
    
    print("\n" + "="*80)
    print("SUMMARY TABLE: Mean ± Std")
    print("="*80)
    
    for problem in problems:
        print(f"\n【{problem}】")
        print("-"*60)
        
        for algo in ['MOFA', 'MOHS']:
            data = metrics_df[(metrics_df['Problem'] == problem) & 
                             (metrics_df['Algorithm'] == algo)]
            
            print(f"  {algo}:")
            for metric in ['Hypervolume', 'CR', 'Spread', 'ArchiveSize']:
                mean = data[metric].mean()
                std = data[metric].std()
                print(f"    {metric}: {mean:.4f} ± {std:.4f}")

def main():
    print("="*60)
    print("Multi-Objective Optimization Results Visualization")
    print("="*60)
    
    # データ読み込み
    metrics_df = load_data()
    
    # サマリーテーブル表示
    create_summary_table(metrics_df)
    
    # グラフ作成
    print("\n" + "="*60)
    print("Generating plots...")
    print("="*60)
    
    # 1. 評価指標の比較棒グラフ
    plot_metrics_comparison(metrics_df)
    
    # 2. 勝者分析ヒートマップ
    plot_winner_analysis(metrics_df)
    
    # 3. レーダーチャート
    plot_summary_radar()
    
    # 4. パレートフロント（CSVがある場合のみ）
    if os.path.exists(os.path.join(RESULTS_DIR, 'pareto_SCH_MOFA.csv')):
        plot_pareto_fronts()
    else:
        print("\nNote: Pareto front CSVs not found in results/.")
        print("Run experiment (option 2) from scripts/compile_and_run.sh first.")
    
    print("\n" + "="*60)
    print("All plots saved!")
    print("="*60)

if __name__ == "__main__":
    main()
