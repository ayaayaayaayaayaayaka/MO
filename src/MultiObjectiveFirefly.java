import java.util.*;

/**
 * Multi-Objective Firefly Algorithm (MOFA)
 * 多目的ホタルアルゴリズム
 * 
 * 参考論文: "Multi-objective optimization using the firefly algorithm"
 * 
 * ホタルの発光強度と距離に基づく引力モデルを用いた最適化
 * パレート支配に基づいて非劣解を探索
 */
public class MultiObjectiveFirefly {
    
    // アルゴリズムパラメータ
    private int populationSize = 50;      // ホタルの数
    private int maxGenerations = 200;      // 最大世代数
    private int archiveSize = 100;         // アーカイブサイズ
    private double alpha = 0.5;            // ランダム移動係数
    private double beta0 = 1.0;            // 初期引力係数
    private double gamma = 1.0;            // 光吸収係数
    private double alphaDecay = 0.99;      // alphaの減衰率
    
    // 問題設定
    private int problemType;
    private int numVariables;
    private int numObjectives = 2;
    
    // 解集合
    private List<MOSolution> population;
    private List<MOSolution> archive;
    
    // 乱数生成器
    private Random random;
    
    // 世代ごとの記録（視覚化用）
    private List<List<double[]>> generationHistory;
    
    /**
     * コンストラクタ
     */
    public MultiObjectiveFirefly(int problemType) {
        this.problemType = problemType;
        this.numVariables = MOTestFunctions.getRecommendedDimension(problemType);
        this.random = new Random();
        this.population = new ArrayList<>();
        this.archive = new ArrayList<>();
        this.generationHistory = new ArrayList<>();
    }
    
    /**
     * パラメータ設定
     */
    public void setParameters(int populationSize, int maxGenerations, 
                              double alpha, double beta0, double gamma) {
        this.populationSize = populationSize;
        this.maxGenerations = maxGenerations;
        this.alpha = alpha;
        this.beta0 = beta0;
        this.gamma = gamma;
    }
    
    public void setSeed(long seed) {
        this.random = new Random(seed);
    }
    
    /**
     * 初期化
     */
    private void initialize() {
        population.clear();
        archive.clear();
        generationHistory.clear();
        
        double[] lower = MOTestFunctions.getLowerBounds(problemType, numVariables);
        double[] upper = MOTestFunctions.getUpperBounds(problemType, numVariables);
        
        // 初期集団の生成
        for (int i = 0; i < populationSize; i++) {
            MOSolution firefly = new MOSolution(numVariables, numObjectives);
            firefly.setBounds(lower, upper);
            firefly.randomize(random);
            MOTestFunctions.evaluate(firefly, problemType);
            population.add(firefly);
        }
        
        // 初期アーカイブの更新
        updateArchive();
    }
    
    /**
     * 2つのホタル間の距離（ユークリッド距離）
     */
    private double distance(MOSolution a, MOSolution b) {
        double sum = 0.0;
        for (int i = 0; i < numVariables; i++) {
            double diff = a.getVariable(i) - b.getVariable(i);
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
    
    /**
     * 引力係数の計算
     * β(r) = β0 * exp(-γ * r^2)
     */
    private double attractiveness(double distance) {
        return beta0 * Math.exp(-gamma * distance * distance);
    }
    
    /**
     * ホタルの明るさ比較（パレート支配に基づく）
     * 解aが解bより明るい（より良い）かどうか
     */
    private boolean isBrighter(MOSolution a, MOSolution b) {
        return a.dominates(b);
    }
    
    /**
     * ホタルの移動
     * xi = xi + β * (xj - xi) + α * (rand - 0.5)
     */
    private void moveFirefly(MOSolution firefly, MOSolution brighter) {
        double r = distance(firefly, brighter);
        double beta = attractiveness(r);
        
        double[] lower = firefly.getLowerBounds();
        double[] upper = firefly.getUpperBounds();
        
        for (int i = 0; i < numVariables; i++) {
            double xi = firefly.getVariable(i);
            double xj = brighter.getVariable(i);
            
            // 引力による移動 + ランダム移動
            double newValue = xi + beta * (xj - xi) 
                            + alpha * (random.nextDouble() - 0.5) * (upper[i] - lower[i]);
            
            firefly.setVariable(i, newValue);
        }
        
        // 境界制約
        firefly.clampToBounds();
        
        // 再評価
        MOTestFunctions.evaluate(firefly, problemType);
    }
    
    /**
     * ランダム移動（非劣解の場合）
     */
    private void randomWalk(MOSolution firefly) {
        double[] lower = firefly.getLowerBounds();
        double[] upper = firefly.getUpperBounds();
        
        for (int i = 0; i < numVariables; i++) {
            double xi = firefly.getVariable(i);
            double newValue = xi + alpha * (random.nextDouble() - 0.5) * (upper[i] - lower[i]);
            firefly.setVariable(i, newValue);
        }
        
        firefly.clampToBounds();
        MOTestFunctions.evaluate(firefly, problemType);
    }
    
    /**
     * アーカイブの更新
     */
    private void updateArchive() {
        archive = ParetoUtils.updateArchive(archive, population, archiveSize);
    }
    
    /**
     * 世代の記録
     */
    private void recordGeneration() {
        List<double[]> currentFront = new ArrayList<>();
        for (MOSolution sol : archive) {
            currentFront.add(sol.getObjectives().clone());
        }
        generationHistory.add(currentFront);
    }
    
    /**
     * メイン最適化ループ
     */
    public List<MOSolution> optimize() {
        System.out.println("Starting Multi-Objective Firefly Algorithm...");
        System.out.println("Problem: " + MOTestFunctions.PROBLEM_NAMES[problemType]);
        System.out.println("Variables: " + numVariables + ", Population: " + populationSize);
        System.out.println("Parameters: alpha=" + alpha + ", beta0=" + beta0 + ", gamma=" + gamma);
        
        initialize();
        recordGeneration();
        
        for (int gen = 0; gen < maxGenerations; gen++) {
            // 各ホタルについて
            for (int i = 0; i < populationSize; i++) {
                MOSolution firefly_i = population.get(i);
                boolean moved = false;
                
                // 他のホタルとの比較
                for (int j = 0; j < populationSize; j++) {
                    if (i == j) continue;
                    
                    MOSolution firefly_j = population.get(j);
                    
                    // jがiより明るい（iを支配する）場合、iはjに向かって移動
                    if (isBrighter(firefly_j, firefly_i)) {
                        moveFirefly(firefly_i, firefly_j);
                        moved = true;
                    }
                }
                
                // アーカイブからの引力も考慮
                if (!moved && !archive.isEmpty()) {
                    // アーカイブからランダムに選択
                    MOSolution archiveSolution = archive.get(random.nextInt(archive.size()));
                    if (isBrighter(archiveSolution, firefly_i)) {
                        moveFirefly(firefly_i, archiveSolution);
                        moved = true;
                    }
                }
                
                // 非劣解の場合はランダムウォーク
                if (!moved) {
                    randomWalk(firefly_i);
                }
            }
            
            // アーカイブの更新
            updateArchive();
            
            // alphaの減衰
            alpha *= alphaDecay;
            
            // 進捗表示
            if ((gen + 1) % 50 == 0 || gen == maxGenerations - 1) {
                System.out.printf("Generation %d: Archive size = %d, RNI = %.4f%n", 
                                gen + 1, archive.size(), 
                                ParetoUtils.calculateRNI(population));
                recordGeneration();
            }
        }
        
        System.out.println("Optimization completed.");
        return new ArrayList<>(archive);
    }
    
    /**
     * 結果の取得
     */
    public List<MOSolution> getArchive() {
        return archive;
    }
    
    public List<MOSolution> getPopulation() {
        return population;
    }
    
    public List<List<double[]>> getGenerationHistory() {
        return generationHistory;
    }
    
    /**
     * テスト実行
     */
    public static void main(String[] args) {
        System.out.println("=== Multi-Objective Firefly Algorithm Demo ===\n");
        
        // 各問題タイプでテスト
        int[] problems = {MOTestFunctions.SCH, MOTestFunctions.ZDT1, 
                         MOTestFunctions.ZDT2, MOTestFunctions.ZDT3};
        
        for (int problemType : problems) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println(MOTestFunctions.getDescription(problemType));
            System.out.println("=".repeat(50));
            
            MultiObjectiveFirefly mofa = new MultiObjectiveFirefly(problemType);
            mofa.setSeed(12345);
            mofa.setParameters(50, 200, 0.5, 1.0, 1.0);
            
            List<MOSolution> result = mofa.optimize();
            
            // 評価指標の表示
            ParetoUtils.printMetrics(mofa.getPopulation(), "MOFA");
        }
    }
}
