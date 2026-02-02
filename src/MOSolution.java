import java.util.Arrays;
import java.util.Random;

/**
 * 多目的最適化における解（個体）を表すクラス
 * Multi-Objective Solution representation
 */
public class MOSolution implements Cloneable, Comparable<MOSolution> {
    
    // 決定変数（設計変数）
    private double[] variables;
    
    // 目的関数値
    private double[] objectives;
    
    // 変数の下限・上限
    private double[] lowerBounds;
    private double[] upperBounds;
    
    // パレートランク（非劣解ソーティング用）
    private int rank;
    
    // 混雑距離（多様性維持用）
    private double crowdingDistance;
    
    // 支配されている解の数
    private int dominationCount;
    
    // この解が支配している解のリスト用インデックス
    private java.util.List<Integer> dominatedSolutions;
    
    /**
     * コンストラクタ
     * @param numVariables 決定変数の数
     * @param numObjectives 目的関数の数
     */
    public MOSolution(int numVariables, int numObjectives) {
        this.variables = new double[numVariables];
        this.objectives = new double[numObjectives];
        this.lowerBounds = new double[numVariables];
        this.upperBounds = new double[numVariables];
        this.dominatedSolutions = new java.util.ArrayList<>();
        this.rank = 0;
        this.crowdingDistance = 0.0;
        this.dominationCount = 0;
        
        // デフォルトの変数範囲 [0, 1]
        Arrays.fill(lowerBounds, 0.0);
        Arrays.fill(upperBounds, 1.0);
    }
    
    /**
     * 変数範囲を設定
     */
    public void setBounds(double[] lower, double[] upper) {
        this.lowerBounds = lower.clone();
        this.upperBounds = upper.clone();
    }
    
    /**
     * ランダムに初期化
     */
    public void randomize(Random random) {
        for (int i = 0; i < variables.length; i++) {
            variables[i] = lowerBounds[i] + random.nextDouble() * (upperBounds[i] - lowerBounds[i]);
        }
    }
    
    /**
     * 変数値を範囲内に制限
     */
    public void clampToBounds() {
        for (int i = 0; i < variables.length; i++) {
            if (variables[i] < lowerBounds[i]) {
                variables[i] = lowerBounds[i];
            }
            if (variables[i] > upperBounds[i]) {
                variables[i] = upperBounds[i];
            }
        }
    }
    
    /**
     * この解が他の解を支配するかどうか（最小化問題）
     * @param other 比較対象の解
     * @return この解がotherを支配する場合true
     */
    public boolean dominates(MOSolution other) {
        boolean atLeastOneBetter = false;
        
        for (int i = 0; i < objectives.length; i++) {
            if (this.objectives[i] > other.objectives[i]) {
                return false; // 一つでも劣っていれば支配しない
            }
            if (this.objectives[i] < other.objectives[i]) {
                atLeastOneBetter = true;
            }
        }
        
        return atLeastOneBetter;
    }
    
    /**
     * 2つの解のユークリッド距離（変数空間）
     */
    public double distanceTo(MOSolution other) {
        double sum = 0.0;
        for (int i = 0; i < variables.length; i++) {
            double diff = this.variables[i] - other.variables[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
    
    /**
     * 2つの解のユークリッド距離（目的関数空間）
     */
    public double objectiveDistanceTo(MOSolution other) {
        double sum = 0.0;
        for (int i = 0; i < objectives.length; i++) {
            double diff = this.objectives[i] - other.objectives[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
    
    // ゲッター・セッター
    
    public double[] getVariables() {
        return variables;
    }
    
    public void setVariables(double[] variables) {
        this.variables = variables.clone();
    }
    
    public double getVariable(int index) {
        return variables[index];
    }
    
    public void setVariable(int index, double value) {
        variables[index] = value;
    }
    
    public double[] getObjectives() {
        return objectives;
    }
    
    public void setObjectives(double[] objectives) {
        this.objectives = objectives.clone();
    }
    
    public double getObjective(int index) {
        return objectives[index];
    }
    
    public void setObjective(int index, double value) {
        objectives[index] = value;
    }
    
    public int getNumVariables() {
        return variables.length;
    }
    
    public int getNumObjectives() {
        return objectives.length;
    }
    
    public double[] getLowerBounds() {
        return lowerBounds;
    }
    
    public double[] getUpperBounds() {
        return upperBounds;
    }
    
    public double getLowerBound(int index) {
        return lowerBounds[index];
    }
    
    public double getUpperBound(int index) {
        return upperBounds[index];
    }
    
    public int getRank() {
        return rank;
    }
    
    public void setRank(int rank) {
        this.rank = rank;
    }
    
    public double getCrowdingDistance() {
        return crowdingDistance;
    }
    
    public void setCrowdingDistance(double crowdingDistance) {
        this.crowdingDistance = crowdingDistance;
    }
    
    public int getDominationCount() {
        return dominationCount;
    }
    
    public void setDominationCount(int dominationCount) {
        this.dominationCount = dominationCount;
    }
    
    public void incrementDominationCount() {
        this.dominationCount++;
    }
    
    public void decrementDominationCount() {
        this.dominationCount--;
    }
    
    public java.util.List<Integer> getDominatedSolutions() {
        return dominatedSolutions;
    }
    
    public void addDominatedSolution(int index) {
        dominatedSolutions.add(index);
    }
    
    public void clearDominatedSolutions() {
        dominatedSolutions.clear();
    }
    
    @Override
    public MOSolution clone() {
        MOSolution copy = new MOSolution(variables.length, objectives.length);
        copy.variables = this.variables.clone();
        copy.objectives = this.objectives.clone();
        copy.lowerBounds = this.lowerBounds.clone();
        copy.upperBounds = this.upperBounds.clone();
        copy.rank = this.rank;
        copy.crowdingDistance = this.crowdingDistance;
        copy.dominationCount = this.dominationCount;
        copy.dominatedSolutions = new java.util.ArrayList<>(this.dominatedSolutions);
        return copy;
    }
    
    @Override
    public int compareTo(MOSolution other) {
        // ランクで比較、同じなら混雑距離で比較（大きい方が良い）
        if (this.rank != other.rank) {
            return Integer.compare(this.rank, other.rank);
        }
        return Double.compare(other.crowdingDistance, this.crowdingDistance);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Variables: ").append(Arrays.toString(variables));
        sb.append(" | Objectives: ").append(Arrays.toString(objectives));
        sb.append(" | Rank: ").append(rank);
        return sb.toString();
    }
}
