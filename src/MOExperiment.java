import java.util.*;
import java.io.*;

/**
 * 多目的最適化アルゴリズムの実験クラス
 * MOFA と MOHS を様々なベンチマーク問題で比較評価
 */
public class MOExperiment {
    
    // 実験パラメータ
    private static final int POPULATION_SIZE = 100;
    private static final int MAX_GENERATIONS = 300;
    private static final int NUM_RUNS = 5;  // 各問題での実行回数
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     Multi-Objective Optimization Experiment                ║");
        System.out.println("║     MOFA (Firefly) vs MOHS (Harmony Search)               ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
        
        // テスト問題
        int[] problems = {
            MOTestFunctions.SCH,    // 凸型
            MOTestFunctions.ZDT1,   // 凸型
            MOTestFunctions.ZDT2,   // 凹型
            MOTestFunctions.ZDT3,   // 不連続
        };
        
        // 結果を保存
        Map<String, List<double[]>> allResults = new LinkedHashMap<>();
        
        for (int problemType : problems) {
            System.out.println("\n" + "═".repeat(60));
            System.out.println("Problem: " + MOTestFunctions.PROBLEM_NAMES[problemType]);
            System.out.println(MOTestFunctions.getDescription(problemType));
            System.out.println("═".repeat(60));
            
            // MOFA の結果
            double[] mofaRNI = new double[NUM_RUNS];
            double[] mofaCR = new double[NUM_RUNS];
            double[] mofaHV = new double[NUM_RUNS];
            double[] mofaSpread = new double[NUM_RUNS];
            
            // MOHS の結果
            double[] mohsRNI = new double[NUM_RUNS];
            double[] mohsCR = new double[NUM_RUNS];
            double[] mohsHV = new double[NUM_RUNS];
            double[] mohsSpread = new double[NUM_RUNS];
            
            for (int run = 0; run < NUM_RUNS; run++) {
                System.out.printf("\nRun %d/%d%n", run + 1, NUM_RUNS);
                long seed = System.currentTimeMillis() + run * 1000;
                
                // MOFA
                System.out.println("  Running MOFA...");
                MultiObjectiveFirefly mofa = new MultiObjectiveFirefly(problemType);
                mofa.setSeed(seed);
                mofa.setParameters(POPULATION_SIZE, MAX_GENERATIONS, 0.5, 1.0, 1.0);
                List<MOSolution> mofaResult = mofa.optimize();
                
                List<MOSolution> mofaNonDom = ParetoUtils.getNonDominatedSolutions(mofaResult);
                mofaRNI[run] = ParetoUtils.calculateRNI(mofaResult);
                mofaCR[run] = ParetoUtils.calculateCR(mofaNonDom);
                mofaHV[run] = ParetoUtils.calculateHypervolume2D(mofaNonDom, new double[]{2.0, 2.0});
                mofaSpread[run] = ParetoUtils.calculateSpread(mofaNonDom);
                
                // MOHS
                System.out.println("  Running MOHS...");
                MultiObjectiveHarmonySearch mohs = new MultiObjectiveHarmonySearch(problemType);
                mohs.setSeed(seed);
                mohs.setParameters(POPULATION_SIZE, MAX_GENERATIONS, 0.9, 0.3, 0.01);
                List<MOSolution> mohsResult = mohs.optimize();
                
                List<MOSolution> mohsNonDom = ParetoUtils.getNonDominatedSolutions(mohsResult);
                mohsRNI[run] = ParetoUtils.calculateRNI(mohsResult);
                mohsCR[run] = ParetoUtils.calculateCR(mohsNonDom);
                mohsHV[run] = ParetoUtils.calculateHypervolume2D(mohsNonDom, new double[]{2.0, 2.0});
                mohsSpread[run] = ParetoUtils.calculateSpread(mohsNonDom);
            }
            
            // 結果の統計
            System.out.println("\n" + "-".repeat(60));
            System.out.println("RESULTS SUMMARY");
            System.out.println("-".repeat(60));
            
            System.out.println("\n【MOFA (Firefly Algorithm)】");
            printStats("  RNI", mofaRNI);
            printStats("  CR", mofaCR);
            printStats("  Hypervolume", mofaHV);
            printStats("  Spread", mofaSpread);
            
            System.out.println("\n【MOHS (Harmony Search)】");
            printStats("  RNI", mohsRNI);
            printStats("  CR", mohsCR);
            printStats("  Hypervolume", mohsHV);
            printStats("  Spread", mohsSpread);
            
            // 勝者判定
            System.out.println("\n【Winner Analysis】");
            compareAndDeclareWinner("RNI", mofaRNI, mohsRNI);
            compareAndDeclareWinner("CR", mofaCR, mohsCR);
            compareAndDeclareWinner("Hypervolume", mofaHV, mohsHV);
            compareAndDeclareWinner("Spread", mofaSpread, mohsSpread);
        }
        
        System.out.println("\n" + "═".repeat(60));
        System.out.println("EXPERIMENT COMPLETED");
        System.out.println("═".repeat(60));
        
        printConclusion();
    }
    
    private static void printStats(String name, double[] values) {
        double mean = mean(values);
        double std = stdDev(values);
        double min = min(values);
        double max = max(values);
        
        System.out.printf("%s: mean=%.6f, std=%.6f, min=%.6f, max=%.6f%n",
                         name, mean, std, min, max);
    }
    
    private static void compareAndDeclareWinner(String metric, double[] mofa, double[] mohs) {
        double mofaMean = mean(mofa);
        double mohsMean = mean(mohs);
        
        String winner;
        double diff = Math.abs(mofaMean - mohsMean);
        double maxVal = Math.max(mofaMean, mohsMean);
        double percentDiff = (maxVal > 0) ? (diff / maxVal) * 100 : 0;
        
        // RNI, CR, Hypervolume は大きい方が良い
        // Spread は小さい方が良い
        if (metric.equals("Spread")) {
            if (mofaMean < mohsMean) {
                winner = "MOFA";
            } else if (mohsMean < mofaMean) {
                winner = "MOHS";
            } else {
                winner = "TIE";
            }
        } else {
            if (mofaMean > mohsMean) {
                winner = "MOFA";
            } else if (mohsMean > mofaMean) {
                winner = "MOHS";
            } else {
                winner = "TIE";
            }
        }
        
        System.out.printf("  %s: %s wins (MOFA=%.6f, MOHS=%.6f, diff=%.2f%%)%n",
                         metric, winner, mofaMean, mohsMean, percentDiff);
    }
    
    private static double mean(double[] values) {
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.length;
    }
    
    private static double stdDev(double[] values) {
        double m = mean(values);
        double sum = 0;
        for (double v : values) sum += (v - m) * (v - m);
        return Math.sqrt(sum / values.length);
    }
    
    private static double min(double[] values) {
        double min = Double.MAX_VALUE;
        for (double v : values) if (v < min) min = v;
        return min;
    }
    
    private static double max(double[] values) {
        double max = Double.MIN_VALUE;
        for (double v : values) if (v > max) max = v;
        return max;
    }
    
    private static void printConclusion() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                      CONCLUSION                            ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║                                                            ║");
        System.out.println("║ This experiment compared two metaheuristic algorithms:     ║");
        System.out.println("║                                                            ║");
        System.out.println("║ 1. MOFA (Multi-Objective Firefly Algorithm)               ║");
        System.out.println("║    - Based on firefly light attraction behavior            ║");
        System.out.println("║    - Good at exploration due to random walks               ║");
        System.out.println("║                                                            ║");
        System.out.println("║ 2. MOHS (Multi-Objective Harmony Search)                  ║");
        System.out.println("║    - Based on musical improvisation                        ║");
        System.out.println("║    - Good at exploitation via memory consideration         ║");
        System.out.println("║                                                            ║");
        System.out.println("║ Evaluation Metrics:                                        ║");
        System.out.println("║ - RNI: Ratio of Non-dominated Individuals (higher=better) ║");
        System.out.println("║ - CR: Cover Rate - spread of Pareto front (higher=better) ║");
        System.out.println("║ - HV: Hypervolume - quality indicator (higher=better)     ║");
        System.out.println("║ - Spread: Distribution uniformity (lower=better)          ║");
        System.out.println("║                                                            ║");
        System.out.println("║ Different problems may favor different algorithms:         ║");
        System.out.println("║ - Convex fronts (SCH, ZDT1): Both perform similarly       ║");
        System.out.println("║ - Concave fronts (ZDT2): MOFA may have advantage          ║");
        System.out.println("║ - Discontinuous (ZDT3): MOHS may maintain diversity       ║");
        System.out.println("║                                                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }
}
