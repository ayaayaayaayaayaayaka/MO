# 多目的最適化シミュレータ (MO_src)

メタヒューリスティクス（MOFA・MOHS）を用いた2次元パレートフロント探索のシミュレータです。

## フォルダ構成

```
MO_src/
├── src/           … Java ソース（多目的最適化用）
├── bin/           … コンパイル済み .class ファイル
├── scripts/       … コンパイル・実行スクリプト、可視化用 Python
├── docs/          … ドキュメント（README、REPORT、INSTALL_JAVA）
├── results/       … 実験結果（CSV、グラフ PNG）
└── other/         … 他プロジェクトのファイル（遺伝的アルゴリズム等）
```

| フォルダ | 内容 |
|----------|------|
| **src/** | MOSolution, ParetoUtils, MOTestFunctions, MultiObjectiveFirefly, MultiObjectiveHarmonySearch, MOSimulator, MOExperiment, MOExperimentWithOutput |
| **bin/** | 上記のコンパイル結果（`javac -d bin src/*.java` で生成） |
| **scripts/** | `compile_and_run.sh`, `plot_results.py`, `visualize_results.py` |
| **docs/** | 詳細な README、実験レポート（REPORT.md） |
| **results/** | 実験で出力される CSV とグラフ画像 |
| **other/** | EvolutionaryAlgorithm.jar など本プロジェクト外のファイル |


## ドキュメント

- **docs/README.md** … アルゴリズム・問題・評価指標の説明
- **docs/REPORT.md** … 実験結果と考察（論文調）
