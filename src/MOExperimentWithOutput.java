import java.util.*;
import java.io.*;

/**
 * 多目的最適化アルゴリズムの実験クラス（CSV出力版）
 * MOFA と MOHS を様々なベンチマーク問題で比較評価し、結果をファイルに保存
 */
public class MOExperimentWithOutput {
    
    // 実験パラメータ
    private static final int POPULATION_SIZE = 100;
    private static final int MAX_GENERATIONS = 300;
    private static final int NUM_RUNS = 5;
    
    public static void main(String[] args) {
        System.out.println("Starting experiment with CSV output...\n");
        
        // テスト問題
        int[] problems = {
            MOTestFunctions.SCH,
            MOTestFunctions.ZDT1,
            MOTestFunctions.ZDT2,
            MOTestFunctions.ZDT3,
        };
        
        try {
            // メトリクス結果を保存
            PrintWriter metricsWriter = new PrintWriter(new FileWriter("results_metrics.csv"));
            metricsWriter.println("Problem,Algorithm,Run,RNI,CR,Hypervolume,Spread,ArchiveSize");
            
            for (int problemType : problems) {
                String problemName = MOTestFunctions.PROBLEM_NAMES[problemType].split(" ")[0];
                System.out.println("\n=== Processing: " + problemName + " ===");
                
                // パレートフロントを保存するファイル
                PrintWriter mofaFrontWriter = new PrintWriter(
                    new FileWriter("pareto_" + problemName + "_MOFA.csv"));
                PrintWriter mohsFrontWriter = new PrintWriter(
                    new FileWriter("pareto_" + problemName + "_MOHS.csv"));
                mofaFrontWriter.println("f1,f2,run");
                mohsFrontWriter.println("f1,f2,run");
                
                for (int run = 0; run < NUM_RUNS; run++) {
                    System.out.printf("  Run %d/%d%n", run + 1, NUM_RUNS);
                    long seed = 12345 + run * 1000;
                    
                    // MOFA
                    MultiObjectiveFirefly mofa = new MultiObjectiveFirefly(problemType);
                    mofa.setSeed(seed);
                    mofa.setParameters(POPULATION_SIZE, MAX_GENERATIONS, 0.5, 1.0, 1.0);
                    List<MOSolution> mofaResult = mofa.optimize();
                    
                    List<MOSolution> mofaNonDom = ParetoUtils.getNonDominatedSolutions(mofaResult);
                    double mofaRNI = ParetoUtils.calculateRNI(mofaResult);
                    double mofaCR = ParetoUtils.calculateCR(mofaNonDom);
                    double mofaHV = ParetoUtils.calculateHypervolume2D(mofaNonDom, new double[]{2.0, 2.0});
                    double mofaSpread = ParetoUtils.calculateSpread(mofaNonDom);
                    
                    metricsWriter.printf("%s,MOFA,%d,%.6f,%.6f,%.6f,%.6f,%d%n",
                        problemName, run+1, mofaRNI, mofaCR, mofaHV, mofaSpread, mofaNonDom.size());
                    
                    // MOFAのパレートフロントを保存
                    for (MOSolution sol : mofaNonDom) {
                        mofaFrontWriter.printf("%.6f,%.6f,%d%n", 
                            sol.getObjective(0), sol.getObjective(1), run+1);
                    }
                    
                    // MOHS
                    MultiObjectiveHarmonySearch mohs = new MultiObjectiveHarmonySearch(problemType);
                    mohs.setSeed(seed);
                    mohs.setParameters(POPULATION_SIZE, MAX_GENERATIONS, 0.9, 0.3, 0.01);
                    List<MOSolution> mohsResult = mohs.optimize();
                    
                    List<MOSolution> mohsNonDom = ParetoUtils.getNonDominatedSolutions(mohsResult);
                    double mohsRNI = ParetoUtils.calculateRNI(mohsResult);
                    double mohsCR = ParetoUtils.calculateCR(mohsNonDom);
                    double mohsHV = ParetoUtils.calculateHypervolume2D(mohsNonDom, new double[]{2.0, 2.0});
                    double mohsSpread = ParetoUtils.calculateSpread(mohsNonDom);
                    
                    metricsWriter.printf("%s,MOHS,%d,%.6f,%.6f,%.6f,%.6f,%d%n",
                        problemName, run+1, mohsRNI, mohsCR, mohsHV, mohsSpread, mohsNonDom.size());
                    
                    // MOHSのパレートフロントを保存
                    for (MOSolution sol : mohsNonDom) {
                        mohsFrontWriter.printf("%.6f,%.6f,%d%n", 
                            sol.getObjective(0), sol.getObjective(1), run+1);
                    }
                }
                
                mofaFrontWriter.close();
                mohsFrontWriter.close();
            }
            
            metricsWriter.close();
            
            // 真のパレートフロントを保存
            saveTrueParetoFronts(problems);
            
            System.out.println("\n=== CSV files generated ===");
            System.out.println("- results_metrics.csv");
            System.out.println("- pareto_SCH_MOFA.csv, pareto_SCH_MOHS.csv");
            System.out.println("- pareto_ZDT1_MOFA.csv, pareto_ZDT1_MOHS.csv");
            System.out.println("- pareto_ZDT2_MOFA.csv, pareto_ZDT2_MOHS.csv");
            System.out.println("- pareto_ZDT3_MOFA.csv, pareto_ZDT3_MOHS.csv");
            System.out.println("- true_pareto_fronts.csv");
            System.out.println("\nRun 'python plot_results.py' to visualize.");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private static void saveTrueParetoFronts(int[] problems) throws IOException {
        PrintWriter writer = new PrintWriter(new FileWriter("true_pareto_fronts.csv"));
        writer.println("Problem,f1,f2");
        
        for (int problemType : problems) {
            String problemName = MOTestFunctions.PROBLEM_NAMES[problemType].split(" ")[0];
            double[][] front = MOTestFunctions.getTrueParetoFront(problemType, 100);
            
            for (int i = 0; i < front.length; i++) {
                writer.printf("%s,%.6f,%.6f%n", problemName, front[i][0], front[i][1]);
            }
        }
        
        writer.close();
    }
}
