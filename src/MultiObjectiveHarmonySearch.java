import java.util.*;

/**
 * Multi-Objective Harmony Search (MOHS)
 * 多目的ハーモニーサーチ
 * 
 * 参考論文: "Multi-objective optimization using harmony search algorithm"
 * 
 * 音楽のハーモニーに着想を得たメタヒューリスティクス
 * ハーモニーメモリとパレート支配に基づく探索
 */
public class MultiObjectiveHarmonySearch {
    
    // アルゴリズムパラメータ
    private int harmonyMemorySize = 50;    // ハーモニーメモリサイズ（HMS）
    private int maxIterations = 200;        // 最大反復回数
    private int archiveSize = 100;          // アーカイブサイズ
    private double HMCR = 0.9;              // ハーモニーメモリ考慮率
    private double PAR = 0.3;               // ピッチ調整率
    private double bandwidth = 0.01;        // 帯域幅（ピッチ調整の幅）
    private double bandwidthMin = 0.0001;   // 最小帯域幅
    private double bandwidthDecay = 0.995;  // 帯域幅の減衰率
    
    // 問題設定
    private int problemType;
    private int numVariables;
    private int numObjectives = 2;
    
    // 解集合
    private List<MOSolution> harmonyMemory;  // ハーモニーメモリ
    private List<MOSolution> archive;        // パレートアーカイブ
    
    // 乱数生成器
    private Random random;
    
    // 世代ごとの記録（視覚化用）
    private List<List<double[]>> generationHistory;
    
    /**
     * コンストラクタ
     */
    public MultiObjectiveHarmonySearch(int problemType) {
        this.problemType = problemType;
        this.numVariables = MOTestFunctions.getRecommendedDimension(problemType);
        this.random = new Random();
        this.harmonyMemory = new ArrayList<>();
        this.archive = new ArrayList<>();
        this.generationHistory = new ArrayList<>();
    }
    
    /**
     * パラメータ設定
     */
    public void setParameters(int harmonyMemorySize, int maxIterations, 
                              double HMCR, double PAR, double bandwidth) {
        this.harmonyMemorySize = harmonyMemorySize;
        this.maxIterations = maxIterations;
        this.HMCR = HMCR;
        this.PAR = PAR;
        this.bandwidth = bandwidth;
    }
    
    public void setSeed(long seed) {
        this.random = new Random(seed);
    }
    
    /**
     * 初期化
     */
    private void initialize() {
        harmonyMemory.clear();
        archive.clear();
        generationHistory.clear();
        
        double[] lower = MOTestFunctions.getLowerBounds(problemType, numVariables);
        double[] upper = MOTestFunctions.getUpperBounds(problemType, numVariables);
        
        // 初期ハーモニーメモリの生成
        for (int i = 0; i < harmonyMemorySize; i++) {
            MOSolution harmony = new MOSolution(numVariables, numObjectives);
            harmony.setBounds(lower, upper);
            harmony.randomize(random);
            MOTestFunctions.evaluate(harmony, problemType);
            harmonyMemory.add(harmony);
        }
        
        // 初期アーカイブの更新
        updateArchive();
    }
    
    /**
     * 新しいハーモニーの即興（生成）
     */
    private MOSolution improviseNewHarmony() {
        double[] lower = MOTestFunctions.getLowerBounds(problemType, numVariables);
        double[] upper = MOTestFunctions.getUpperBounds(problemType, numVariables);
        
        MOSolution newHarmony = new MOSolution(numVariables, numObjectives);
        newHarmony.setBounds(lower, upper);
        
        for (int i = 0; i < numVariables; i++) {
            double newValue;
            
            if (random.nextDouble() < HMCR) {
                // ハーモニーメモリから選択
                int randomIndex = random.nextInt(harmonyMemory.size());
                newValue = harmonyMemory.get(randomIndex).getVariable(i);
                
                // ピッチ調整
                if (random.nextDouble() < PAR) {
                    double adjustment = bandwidth * (upper[i] - lower[i]) * (random.nextDouble() - 0.5) * 2;
                    newValue += adjustment;
                }
            } else {
                // ランダム生成
                newValue = lower[i] + random.nextDouble() * (upper[i] - lower[i]);
            }
            
            // 境界チェック
            newValue = Math.max(lower[i], Math.min(upper[i], newValue));
            newHarmony.setVariable(i, newValue);
        }
        
        // 評価
        MOTestFunctions.evaluate(newHarmony, problemType);
        
        return newHarmony;
    }
    
    /**
     * 新しいハーモニーをアーカイブから選択して即興
     * (多様性向上のため)
     */
    private MOSolution improviseFromArchive() {
        if (archive.isEmpty()) {
            return improviseNewHarmony();
        }
        
        double[] lower = MOTestFunctions.getLowerBounds(problemType, numVariables);
        double[] upper = MOTestFunctions.getUpperBounds(problemType, numVariables);
        
        MOSolution newHarmony = new MOSolution(numVariables, numObjectives);
        newHarmony.setBounds(lower, upper);
        
        // 混雑距離に基づいてアーカイブから選択（多様性維持）
        ParetoUtils.calculateCrowdingDistance(archive);
        List<MOSolution> sortedArchive = new ArrayList<>(archive);
        sortedArchive.sort((a, b) -> Double.compare(b.getCrowdingDistance(), a.getCrowdingDistance()));
        
        // 上位からバイナリトーナメントで選択
        int idx1 = random.nextInt(Math.min(10, sortedArchive.size()));
        int idx2 = random.nextInt(Math.min(10, sortedArchive.size()));
        MOSolution parent = sortedArchive.get(Math.min(idx1, idx2));
        
        for (int i = 0; i < numVariables; i++) {
            double newValue = parent.getVariable(i);
            
            // ピッチ調整
            if (random.nextDouble() < PAR) {
                double adjustment = bandwidth * (upper[i] - lower[i]) * (random.nextDouble() - 0.5) * 2;
                newValue += adjustment;
            }
            
            // 境界チェック
            newValue = Math.max(lower[i], Math.min(upper[i], newValue));
            newHarmony.setVariable(i, newValue);
        }
        
        MOTestFunctions.evaluate(newHarmony, problemType);
        
        return newHarmony;
    }
    
    /**
     * ハーモニーメモリの更新
     * 新しいハーモニーがメモリ内の解を支配する場合、置き換え
     */
    private void updateHarmonyMemory(MOSolution newHarmony) {
        // 最悪の解（最も多く支配されている解）を見つける
        int worstIndex = -1;
        int maxDominated = -1;
        
        for (int i = 0; i < harmonyMemory.size(); i++) {
            MOSolution sol = harmonyMemory.get(i);
            int dominatedCount = 0;
            
            for (MOSolution other : harmonyMemory) {
                if (other.dominates(sol)) {
                    dominatedCount++;
                }
            }
            
            // 新しいハーモニーに支配されているかチェック
            if (newHarmony.dominates(sol)) {
                dominatedCount++;
            }
            
            if (dominatedCount > maxDominated) {
                maxDominated = dominatedCount;
                worstIndex = i;
            }
        }
        
        // 新しいハーモニーが最悪の解より良いか、ランダムに置き換え
        if (worstIndex >= 0) {
            MOSolution worst = harmonyMemory.get(worstIndex);
            if (newHarmony.dominates(worst) || 
                (!worst.dominates(newHarmony) && random.nextDouble() < 0.5)) {
                harmonyMemory.set(worstIndex, newHarmony);
            }
        }
    }
    
    /**
     * アーカイブの更新
     */
    private void updateArchive() {
        List<MOSolution> combined = new ArrayList<>();
        combined.addAll(archive);
        combined.addAll(harmonyMemory);
        
        archive = ParetoUtils.updateArchive(new ArrayList<>(), combined, archiveSize);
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
        System.out.println("Starting Multi-Objective Harmony Search...");
        System.out.println("Problem: " + MOTestFunctions.PROBLEM_NAMES[problemType]);
        System.out.println("Variables: " + numVariables + ", HMS: " + harmonyMemorySize);
        System.out.println("Parameters: HMCR=" + HMCR + ", PAR=" + PAR + ", BW=" + bandwidth);
        
        initialize();
        recordGeneration();
        
        for (int iter = 0; iter < maxIterations; iter++) {
            // 新しいハーモニーを生成
            int numNewHarmonies = harmonyMemorySize;
            
            for (int n = 0; n < numNewHarmonies; n++) {
                MOSolution newHarmony;
                
                // 50%の確率でアーカイブから即興
                if (random.nextDouble() < 0.5 && !archive.isEmpty()) {
                    newHarmony = improviseFromArchive();
                } else {
                    newHarmony = improviseNewHarmony();
                }
                
                // ハーモニーメモリの更新
                updateHarmonyMemory(newHarmony);
            }
            
            // アーカイブの更新
            updateArchive();
            
            // 帯域幅の減衰
            bandwidth = Math.max(bandwidthMin, bandwidth * bandwidthDecay);
            
            // 進捗表示
            if ((iter + 1) % 50 == 0 || iter == maxIterations - 1) {
                System.out.printf("Iteration %d: Archive size = %d, RNI = %.4f%n", 
                                iter + 1, archive.size(),
                                ParetoUtils.calculateRNI(harmonyMemory));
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
    
    public List<MOSolution> getHarmonyMemory() {
        return harmonyMemory;
    }
    
    public List<List<double[]>> getGenerationHistory() {
        return generationHistory;
    }
    
    /**
     * テスト実行
     */
    public static void main(String[] args) {
        System.out.println("=== Multi-Objective Harmony Search Demo ===\n");
        
        // 各問題タイプでテスト
        int[] problems = {MOTestFunctions.SCH, MOTestFunctions.ZDT1, 
                         MOTestFunctions.ZDT2, MOTestFunctions.ZDT3};
        
        for (int problemType : problems) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println(MOTestFunctions.getDescription(problemType));
            System.out.println("=".repeat(50));
            
            MultiObjectiveHarmonySearch mohs = new MultiObjectiveHarmonySearch(problemType);
            mohs.setSeed(12345);
            mohs.setParameters(50, 200, 0.9, 0.3, 0.01);
            
            List<MOSolution> result = mohs.optimize();
            
            // 評価指標の表示
            ParetoUtils.printMetrics(mohs.getHarmonyMemory(), "MOHS");
        }
    }
}
