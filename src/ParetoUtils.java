import java.util.*;

/**
 * パレート関連のユーティリティクラス
 * - 非劣解ソーティング
 * - 混雑距離計算
 * - 評価指標（RNI, CR）
 */
public class ParetoUtils {
    
    /**
     * 非劣解ソーティング（Fast Non-dominated Sorting）
     * 解集合をパレートフロントごとにランク付け
     * @param population 解集合
     * @return フロントごとの解のリスト
     */
    public static List<List<MOSolution>> fastNonDominatedSort(List<MOSolution> population) {
        List<List<MOSolution>> fronts = new ArrayList<>();
        int n = population.size();
        
        // 各解の支配関係を計算
        for (int i = 0; i < n; i++) {
            MOSolution p = population.get(i);
            p.setDominationCount(0);
            p.clearDominatedSolutions();
            
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                MOSolution q = population.get(j);
                
                if (p.dominates(q)) {
                    p.addDominatedSolution(j);
                } else if (q.dominates(p)) {
                    p.incrementDominationCount();
                }
            }
        }
        
        // 最初のフロント（ランク0）を構築
        List<MOSolution> currentFront = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            MOSolution p = population.get(i);
            if (p.getDominationCount() == 0) {
                p.setRank(0);
                currentFront.add(p);
            }
        }
        fronts.add(currentFront);
        
        // 残りのフロントを構築
        int frontIndex = 0;
        while (!fronts.get(frontIndex).isEmpty()) {
            List<MOSolution> nextFront = new ArrayList<>();
            
            for (MOSolution p : fronts.get(frontIndex)) {
                for (int qIndex : p.getDominatedSolutions()) {
                    MOSolution q = population.get(qIndex);
                    q.decrementDominationCount();
                    
                    if (q.getDominationCount() == 0) {
                        q.setRank(frontIndex + 1);
                        nextFront.add(q);
                    }
                }
            }
            
            frontIndex++;
            if (nextFront.isEmpty()) break;
            fronts.add(nextFront);
        }
        
        return fronts;
    }
    
    /**
     * 非劣解（パレート最適解）のみを抽出
     * @param population 解集合
     * @return 非劣解のリスト
     */
    public static List<MOSolution> getNonDominatedSolutions(List<MOSolution> population) {
        List<MOSolution> nonDominated = new ArrayList<>();
        
        for (int i = 0; i < population.size(); i++) {
            MOSolution p = population.get(i);
            boolean isDominated = false;
            
            for (int j = 0; j < population.size(); j++) {
                if (i == j) continue;
                if (population.get(j).dominates(p)) {
                    isDominated = true;
                    break;
                }
            }
            
            if (!isDominated) {
                nonDominated.add(p);
            }
        }
        
        return nonDominated;
    }
    
    /**
     * 混雑距離の計算
     * @param front 同一フロントの解集合
     */
    public static void calculateCrowdingDistance(List<MOSolution> front) {
        int n = front.size();
        if (n == 0) return;
        
        int numObjectives = front.get(0).getNumObjectives();
        
        // 全ての解の混雑距離を0に初期化
        for (MOSolution sol : front) {
            sol.setCrowdingDistance(0.0);
        }
        
        // 各目的関数について
        for (int m = 0; m < numObjectives; m++) {
            final int objIndex = m;
            
            // 目的関数mでソート
            front.sort((a, b) -> Double.compare(a.getObjective(objIndex), b.getObjective(objIndex)));
            
            // 境界解は無限大
            front.get(0).setCrowdingDistance(Double.POSITIVE_INFINITY);
            front.get(n - 1).setCrowdingDistance(Double.POSITIVE_INFINITY);
            
            // 目的関数の範囲
            double fMin = front.get(0).getObjective(m);
            double fMax = front.get(n - 1).getObjective(m);
            double range = fMax - fMin;
            
            if (range == 0) continue;
            
            // 中間の解の混雑距離を計算
            for (int i = 1; i < n - 1; i++) {
                double distance = front.get(i).getCrowdingDistance();
                distance += (front.get(i + 1).getObjective(m) - front.get(i - 1).getObjective(m)) / range;
                front.get(i).setCrowdingDistance(distance);
            }
        }
    }
    
    /**
     * RNI (Ratio of Non-dominated Individuals) - 優越個体割合
     * 得られた解集合のうち、非劣解の割合
     * @param population 解集合
     * @return RNI値（0.0 ~ 1.0）
     */
    public static double calculateRNI(List<MOSolution> population) {
        if (population.isEmpty()) return 0.0;
        
        List<MOSolution> nonDominated = getNonDominatedSolutions(population);
        return (double) nonDominated.size() / population.size();
    }
    
    /**
     * CR (Cover Rate) - 被覆率
     * パレートフロントの広がりを評価
     * 各目的関数の範囲を正規化して計算
     * @param nonDominatedSolutions 非劣解集合
     * @return CR値
     */
    public static double calculateCR(List<MOSolution> nonDominatedSolutions) {
        if (nonDominatedSolutions.isEmpty()) return 0.0;
        
        int numObjectives = nonDominatedSolutions.get(0).getNumObjectives();
        double coverRate = 1.0;
        
        for (int m = 0; m < numObjectives; m++) {
            double min = Double.POSITIVE_INFINITY;
            double max = Double.NEGATIVE_INFINITY;
            
            for (MOSolution sol : nonDominatedSolutions) {
                double val = sol.getObjective(m);
                if (val < min) min = val;
                if (val > max) max = val;
            }
            
            // 目的関数mの範囲（spread）
            double spread = max - min;
            coverRate *= spread;
        }
        
        return coverRate;
    }
    
    /**
     * Spread (多様性指標)
     * 解の分布の均一性を評価
     * @param nonDominatedSolutions 非劣解集合
     * @return Spread値（小さいほど均一）
     */
    public static double calculateSpread(List<MOSolution> nonDominatedSolutions) {
        if (nonDominatedSolutions.size() < 2) return 0.0;
        
        // 目的関数0でソート
        List<MOSolution> sorted = new ArrayList<>(nonDominatedSolutions);
        sorted.sort((a, b) -> Double.compare(a.getObjective(0), b.getObjective(0)));
        
        int n = sorted.size();
        double[] distances = new double[n - 1];
        double sumDistances = 0.0;
        
        // 隣接解間の距離を計算
        for (int i = 0; i < n - 1; i++) {
            distances[i] = sorted.get(i).objectiveDistanceTo(sorted.get(i + 1));
            sumDistances += distances[i];
        }
        
        double avgDistance = sumDistances / (n - 1);
        
        // 距離の分散を計算
        double sumDeviation = 0.0;
        for (int i = 0; i < n - 1; i++) {
            sumDeviation += Math.abs(distances[i] - avgDistance);
        }
        
        // 端点の距離
        double dFirst = distances[0];
        double dLast = distances[n - 2];
        
        return (dFirst + dLast + sumDeviation) / (dFirst + dLast + (n - 1) * avgDistance);
    }
    
    /**
     * ハイパーボリューム指標（2目的用の簡易版）
     * 参照点からのハイパーボリュームを計算
     * @param nonDominatedSolutions 非劣解集合
     * @param referencePoint 参照点
     * @return ハイパーボリューム値
     */
    public static double calculateHypervolume2D(List<MOSolution> nonDominatedSolutions, double[] referencePoint) {
        if (nonDominatedSolutions.isEmpty()) return 0.0;
        
        // 目的関数0でソート
        List<MOSolution> sorted = new ArrayList<>(nonDominatedSolutions);
        sorted.sort((a, b) -> Double.compare(a.getObjective(0), b.getObjective(0)));
        
        double hv = 0.0;
        double prevY = referencePoint[1];
        
        for (MOSolution sol : sorted) {
            double x = sol.getObjective(0);
            double y = sol.getObjective(1);
            
            if (x < referencePoint[0] && y < referencePoint[1]) {
                hv += (referencePoint[0] - x) * (prevY - y);
                prevY = y;
            }
        }
        
        return hv;
    }
    
    /**
     * 2つの解集合間のカバレッジ指標
     * C(A, B) = |{b ∈ B | ∃a ∈ A : a dominates b}| / |B|
     * @param setA 解集合A
     * @param setB 解集合B
     * @return カバレッジ値
     */
    public static double calculateCoverage(List<MOSolution> setA, List<MOSolution> setB) {
        if (setB.isEmpty()) return 0.0;
        
        int dominated = 0;
        for (MOSolution b : setB) {
            for (MOSolution a : setA) {
                if (a.dominates(b)) {
                    dominated++;
                    break;
                }
            }
        }
        
        return (double) dominated / setB.size();
    }
    
    /**
     * アーカイブの更新（非劣解の保持）
     * @param archive 現在のアーカイブ
     * @param newSolutions 新しい解
     * @param maxSize アーカイブの最大サイズ
     * @return 更新されたアーカイブ
     */
    public static List<MOSolution> updateArchive(List<MOSolution> archive, 
                                                  List<MOSolution> newSolutions, 
                                                  int maxSize) {
        List<MOSolution> combined = new ArrayList<>();
        combined.addAll(archive);
        combined.addAll(newSolutions);
        
        // 非劣解のみを抽出
        List<MOSolution> nonDominated = getNonDominatedSolutions(combined);
        
        // サイズ制限
        if (nonDominated.size() > maxSize) {
            // 混雑距離でソートして、混雑している解を削除
            calculateCrowdingDistance(nonDominated);
            nonDominated.sort((a, b) -> Double.compare(b.getCrowdingDistance(), a.getCrowdingDistance()));
            nonDominated = nonDominated.subList(0, maxSize);
        }
        
        return nonDominated;
    }
    
    /**
     * 評価結果を表示
     */
    public static void printMetrics(List<MOSolution> population, String algorithmName) {
        List<MOSolution> nonDominated = getNonDominatedSolutions(population);
        
        System.out.println("\n===== " + algorithmName + " Results =====");
        System.out.println("Total Solutions: " + population.size());
        System.out.println("Non-dominated Solutions: " + nonDominated.size());
        System.out.printf("RNI (Ratio of Non-dominated Individuals): %.4f%n", calculateRNI(population));
        System.out.printf("CR (Cover Rate): %.6f%n", calculateCR(nonDominated));
        System.out.printf("Spread: %.4f%n", calculateSpread(nonDominated));
        
        // 参照点を設定してハイパーボリュームを計算（2目的の場合）
        if (!nonDominated.isEmpty() && nonDominated.get(0).getNumObjectives() == 2) {
            double[] refPoint = {1.5, 1.5}; // 問題に応じて調整
            System.out.printf("Hypervolume (ref=[1.5, 1.5]): %.6f%n", 
                            calculateHypervolume2D(nonDominated, refPoint));
        }
        
        System.out.println("\nPareto Front (first 10 solutions):");
        int count = 0;
        for (MOSolution sol : nonDominated) {
            if (count++ >= 10) {
                System.out.println("...");
                break;
            }
            System.out.printf("  f1=%.4f, f2=%.4f%n", 
                            sol.getObjective(0), sol.getObjective(1));
        }
    }
}
