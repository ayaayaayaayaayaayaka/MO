# 多目的最適化シミュレータ (Multi-Objective Optimization Simulator)

## 概要

メタヒューリスティクスを用いた多目的最適化シミュレータです。
2次元のパレートフロントを可視化し、評価指標（RNI, CR）を計算します。

### 実装アルゴリズム

1. **MOFA (Multi-Objective Firefly Algorithm)** - 多目的ホタルアルゴリズム
   - ホタルの発光強度と距離に基づく引力モデル
   - パレート支配に基づいて非劣解を探索

2. **MOHS (Multi-Objective Harmony Search)** - 多目的ハーモニーサーチ
   - 音楽のハーモニーに着想を得たメタヒューリスティクス
   - ハーモニーメモリとパレート支配に基づく探索

### テスト問題

| 問題名 | フロント形状 | 特徴 |
|--------|------------|------|
| SCH | 凸型 | f1 = x², f2 = (x-2)² |
| ZDT1 | 凸型 | 標準的なベンチマーク |
| ZDT2 | 凹型 | 非凸パレートフロント |
| ZDT3 | 不連続 | 複数の分離したフロント |
| FON | 凹型 | Fonseca-Fleming問題 |
| KUR | 非凸 | Kursawe問題 |

### 評価指標

- **RNI (Ratio of Non-dominated Individuals)**: 優越個体割合（大きいほど良い）
- **CR (Cover Rate)**: 被覆率 - パレートフロントの広がり（大きいほど良い）
- **Spread**: 解の分布の均一性（小さいほど良い）
- **Hypervolume**: ハイパーボリューム指標（大きいほど良い）

## ファイル構成

```
MO_src/
├── src/                         # Java ソース
│   ├── MOSolution.java          # 解クラス
│   ├── ParetoUtils.java         # パレート関連ユーティリティ
│   ├── MOTestFunctions.java     # ベンチマーク問題
│   ├── MultiObjectiveFirefly.java   # MOFA実装
│   ├── MultiObjectiveHarmonySearch.java # MOHS実装
│   ├── MOSimulator.java         # GUIシミュレータ
│   ├── MOExperiment.java       # 実験用クラス
│   └── MOExperimentWithOutput.java  # 実験（CSV出力版）
├── bin/                         # コンパイル済み .class
├── scripts/
│   ├── compile_and_run.sh      # コンパイル・実行スクリプト
│   ├── plot_results.py         # 結果可視化
│   └── visualize_results.py    # 結果可視化（軽量版）
├── docs/                        # ドキュメント
├── results/                     # 実験結果（CSV、PNG）
└── other/                       # 他プロジェクトのファイル
```

## コンパイル方法

### 方法1: シェルスクリプト（推奨）

```bash
cd MO_src
chmod +x scripts/compile_and_run.sh
./scripts/compile_and_run.sh
```

### 方法2: 手動コンパイル

```bash
cd MO_src
javac -encoding UTF-8 -d bin src/*.java
```

## 実行方法

### 1. GUIシミュレータ

```bash
cd MO_src
java -cp bin MOSimulator
```

GUIでは以下の操作が可能です：
- アルゴリズムの選択（MOFA, MOHS, 両方比較）
- 問題の選択（SCH, ZDT1, ZDT2, ZDT3など）
- パラメータの設定（集団サイズ、世代数）
- パレートフロントの視覚化
- 評価指標の表示

### 2. コマンドライン実験

```bash
(cd results && java -cp ../bin MOExperiment)
```

各問題に対してMOFAとMOHSを複数回実行し、統計的な比較を行います。

### 3. 個別アルゴリズムのテスト

```bash
# MOFAのみ
java -cp bin MultiObjectiveFirefly

# MOHSのみ
java -cp bin MultiObjectiveHarmonySearch
```

## パラメータ設定

### MOFA パラメータ

| パラメータ | デフォルト値 | 説明 |
|-----------|-------------|------|
| populationSize | 50 | ホタルの数 |
| maxGenerations | 200 | 最大世代数 |
| alpha | 0.5 | ランダム移動係数 |
| beta0 | 1.0 | 初期引力係数 |
| gamma | 1.0 | 光吸収係数 |

### MOHS パラメータ

| パラメータ | デフォルト値 | 説明 |
|-----------|-------------|------|
| harmonyMemorySize | 50 | ハーモニーメモリサイズ |
| maxIterations | 200 | 最大反復回数 |
| HMCR | 0.9 | ハーモニーメモリ考慮率 |
| PAR | 0.3 | ピッチ調整率 |
| bandwidth | 0.01 | 帯域幅 |

## 使用例

```java
// MOFA の使用例
MultiObjectiveFirefly mofa = new MultiObjectiveFirefly(MOTestFunctions.ZDT1);
mofa.setParameters(100, 300, 0.5, 1.0, 1.0);
List<MOSolution> result = mofa.optimize();

// 評価指標の表示
ParetoUtils.printMetrics(result, "MOFA");
```

## 参考文献

1. Yang, X.-S. (2008). Nature-Inspired Metaheuristic Algorithms. Luniver Press.
2. Geem, Z. W., Kim, J. H., & Loganathan, G. V. (2001). A new heuristic optimization algorithm: harmony search. Simulation, 76(2), 60-68.
3. Deb, K. (2001). Multi-Objective Optimization using Evolutionary Algorithms. Wiley.
4. Zitzler, E., Deb, K., & Thiele, L. (2000). Comparison of multiobjective evolutionary algorithms: Empirical results. Evolutionary computation, 8(2), 173-195.