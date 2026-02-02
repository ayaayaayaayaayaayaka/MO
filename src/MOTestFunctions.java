/**
 * 多目的最適化のベンチマーク問題集
 * 様々な形状のパレートフロントを持つ問題
 */
public class MOTestFunctions {
    
    // 問題タイプ
    public static final int SCH = 0;    // Schaffer's function (凸型)
    public static final int ZDT1 = 1;   // ZDT1 (凸型)
    public static final int ZDT2 = 2;   // ZDT2 (凹型)
    public static final int ZDT3 = 3;   // ZDT3 (不連続)
    public static final int FON = 4;    // Fonseca-Fleming (凹型)
    public static final int KUR = 5;    // Kursawe (非凸・不連続)
    
    public static final String[] PROBLEM_NAMES = {
        "SCH (Convex)", "ZDT1 (Convex)", "ZDT2 (Concave)", 
        "ZDT3 (Discontinuous)", "FON (Concave)", "KUR (Non-convex)"
    };
    
    /**
     * 問題に応じた推奨変数次元数
     */
    public static int getRecommendedDimension(int problemType) {
        switch (problemType) {
            case SCH: return 1;
            case ZDT1:
            case ZDT2:
            case ZDT3: return 30;
            case FON: return 3;
            case KUR: return 3;
            default: return 10;
        }
    }
    
    /**
     * 問題に応じた変数の下限
     */
    public static double[] getLowerBounds(int problemType, int dimension) {
        double[] lower = new double[dimension];
        
        switch (problemType) {
            case SCH:
                for (int i = 0; i < dimension; i++) lower[i] = -1000.0;
                break;
            case ZDT1:
            case ZDT2:
            case ZDT3:
                for (int i = 0; i < dimension; i++) lower[i] = 0.0;
                break;
            case FON:
                for (int i = 0; i < dimension; i++) lower[i] = -4.0;
                break;
            case KUR:
                for (int i = 0; i < dimension; i++) lower[i] = -5.0;
                break;
            default:
                for (int i = 0; i < dimension; i++) lower[i] = 0.0;
        }
        return lower;
    }
    
    /**
     * 問題に応じた変数の上限
     */
    public static double[] getUpperBounds(int problemType, int dimension) {
        double[] upper = new double[dimension];
        
        switch (problemType) {
            case SCH:
                for (int i = 0; i < dimension; i++) upper[i] = 1000.0;
                break;
            case ZDT1:
            case ZDT2:
            case ZDT3:
                for (int i = 0; i < dimension; i++) upper[i] = 1.0;
                break;
            case FON:
                for (int i = 0; i < dimension; i++) upper[i] = 4.0;
                break;
            case KUR:
                for (int i = 0; i < dimension; i++) upper[i] = 5.0;
                break;
            default:
                for (int i = 0; i < dimension; i++) upper[i] = 1.0;
        }
        return upper;
    }
    
    /**
     * 目的関数の評価
     * @param solution 解
     * @param problemType 問題タイプ
     */
    public static void evaluate(MOSolution solution, int problemType) {
        double[] x = solution.getVariables();
        double[] objectives;
        
        switch (problemType) {
            case SCH:
                objectives = evaluateSCH(x);
                break;
            case ZDT1:
                objectives = evaluateZDT1(x);
                break;
            case ZDT2:
                objectives = evaluateZDT2(x);
                break;
            case ZDT3:
                objectives = evaluateZDT3(x);
                break;
            case FON:
                objectives = evaluateFON(x);
                break;
            case KUR:
                objectives = evaluateKUR(x);
                break;
            default:
                objectives = evaluateSCH(x);
        }
        
        solution.setObjectives(objectives);
    }
    
    /**
     * SCH (Schaffer's Function)
     * 凸型パレートフロント
     * f1(x) = x^2
     * f2(x) = (x-2)^2
     * x ∈ [-1000, 1000]
     * 最適解: x ∈ [0, 2]
     */
    private static double[] evaluateSCH(double[] x) {
        double f1 = x[0] * x[0];
        double f2 = (x[0] - 2.0) * (x[0] - 2.0);
        return new double[]{f1, f2};
    }
    
    /**
     * ZDT1
     * 凸型パレートフロント
     * f1(x) = x1
     * f2(x) = g(x) * [1 - sqrt(x1/g(x))]
     * g(x) = 1 + 9 * sum(xi, i=2..n) / (n-1)
     * xi ∈ [0, 1]
     */
    private static double[] evaluateZDT1(double[] x) {
        int n = x.length;
        double f1 = x[0];
        
        double sum = 0.0;
        for (int i = 1; i < n; i++) {
            sum += x[i];
        }
        double g = 1.0 + 9.0 * sum / (n - 1);
        double h = 1.0 - Math.sqrt(f1 / g);
        double f2 = g * h;
        
        return new double[]{f1, f2};
    }
    
    /**
     * ZDT2
     * 凹型パレートフロント
     * f1(x) = x1
     * f2(x) = g(x) * [1 - (x1/g(x))^2]
     * g(x) = 1 + 9 * sum(xi, i=2..n) / (n-1)
     * xi ∈ [0, 1]
     */
    private static double[] evaluateZDT2(double[] x) {
        int n = x.length;
        double f1 = x[0];
        
        double sum = 0.0;
        for (int i = 1; i < n; i++) {
            sum += x[i];
        }
        double g = 1.0 + 9.0 * sum / (n - 1);
        double h = 1.0 - Math.pow(f1 / g, 2);
        double f2 = g * h;
        
        return new double[]{f1, f2};
    }
    
    /**
     * ZDT3
     * 不連続パレートフロント
     * f1(x) = x1
     * f2(x) = g(x) * [1 - sqrt(x1/g(x)) - (x1/g(x))*sin(10*pi*x1)]
     * g(x) = 1 + 9 * sum(xi, i=2..n) / (n-1)
     * xi ∈ [0, 1]
     */
    private static double[] evaluateZDT3(double[] x) {
        int n = x.length;
        double f1 = x[0];
        
        double sum = 0.0;
        for (int i = 1; i < n; i++) {
            sum += x[i];
        }
        double g = 1.0 + 9.0 * sum / (n - 1);
        double h = 1.0 - Math.sqrt(f1 / g) - (f1 / g) * Math.sin(10.0 * Math.PI * f1);
        double f2 = g * h;
        
        return new double[]{f1, f2};
    }
    
    /**
     * FON (Fonseca-Fleming)
     * 凹型パレートフロント
     * f1(x) = 1 - exp(-sum((xi - 1/sqrt(n))^2))
     * f2(x) = 1 - exp(-sum((xi + 1/sqrt(n))^2))
     * xi ∈ [-4, 4]
     */
    private static double[] evaluateFON(double[] x) {
        int n = x.length;
        double sqrtN = Math.sqrt(n);
        
        double sum1 = 0.0;
        double sum2 = 0.0;
        for (int i = 0; i < n; i++) {
            sum1 += Math.pow(x[i] - 1.0 / sqrtN, 2);
            sum2 += Math.pow(x[i] + 1.0 / sqrtN, 2);
        }
        
        double f1 = 1.0 - Math.exp(-sum1);
        double f2 = 1.0 - Math.exp(-sum2);
        
        return new double[]{f1, f2};
    }
    
    /**
     * KUR (Kursawe)
     * 非凸・不連続パレートフロント
     * f1(x) = sum(-10 * exp(-0.2 * sqrt(xi^2 + x(i+1)^2)))
     * f2(x) = sum(|xi|^0.8 + 5*sin(xi^3))
     * xi ∈ [-5, 5]
     */
    private static double[] evaluateKUR(double[] x) {
        int n = x.length;
        
        double f1 = 0.0;
        for (int i = 0; i < n - 1; i++) {
            f1 += -10.0 * Math.exp(-0.2 * Math.sqrt(x[i] * x[i] + x[i + 1] * x[i + 1]));
        }
        
        double f2 = 0.0;
        for (int i = 0; i < n; i++) {
            f2 += Math.pow(Math.abs(x[i]), 0.8) + 5.0 * Math.sin(Math.pow(x[i], 3));
        }
        
        return new double[]{f1, f2};
    }
    
    /**
     * 真のパレートフロントを生成（視覚化用）
     * @param problemType 問題タイプ
     * @param numPoints 点の数
     * @return パレートフロント上の点の配列 [numPoints][2]
     */
    public static double[][] getTrueParetoFront(int problemType, int numPoints) {
        double[][] front = new double[numPoints][2];
        
        switch (problemType) {
            case SCH:
                // x ∈ [0, 2] で f1 = x^2, f2 = (x-2)^2
                for (int i = 0; i < numPoints; i++) {
                    double x = 2.0 * i / (numPoints - 1);
                    front[i][0] = x * x;
                    front[i][1] = (x - 2) * (x - 2);
                }
                break;
                
            case ZDT1:
                // f2 = 1 - sqrt(f1), f1 ∈ [0, 1]
                for (int i = 0; i < numPoints; i++) {
                    double f1 = (double) i / (numPoints - 1);
                    front[i][0] = f1;
                    front[i][1] = 1.0 - Math.sqrt(f1);
                }
                break;
                
            case ZDT2:
                // f2 = 1 - f1^2, f1 ∈ [0, 1]
                for (int i = 0; i < numPoints; i++) {
                    double f1 = (double) i / (numPoints - 1);
                    front[i][0] = f1;
                    front[i][1] = 1.0 - f1 * f1;
                }
                break;
                
            case ZDT3:
                // 不連続なので、複数のセグメント
                for (int i = 0; i < numPoints; i++) {
                    double f1 = (double) i / (numPoints - 1);
                    front[i][0] = f1;
                    front[i][1] = 1.0 - Math.sqrt(f1) - f1 * Math.sin(10.0 * Math.PI * f1);
                }
                break;
                
            case FON:
                // 凹型パレートフロント
                for (int i = 0; i < numPoints; i++) {
                    double t = (double) i / (numPoints - 1);
                    front[i][0] = 1.0 - Math.exp(-4.0 * t);
                    front[i][1] = 1.0 - Math.exp(-4.0 * (1.0 - t));
                }
                break;
                
            default:
                for (int i = 0; i < numPoints; i++) {
                    double f1 = (double) i / (numPoints - 1);
                    front[i][0] = f1;
                    front[i][1] = 1.0 - f1;
                }
        }
        
        return front;
    }
    
    /**
     * 問題の説明を取得
     */
    public static String getDescription(int problemType) {
        switch (problemType) {
            case SCH:
                return "SCH (Schaffer): Convex Pareto front\n" +
                       "f1(x) = x^2, f2(x) = (x-2)^2\n" +
                       "Optimal: x ∈ [0, 2]";
            case ZDT1:
                return "ZDT1: Convex Pareto front\n" +
                       "30-dimensional problem\n" +
                       "True front: f2 = 1 - sqrt(f1)";
            case ZDT2:
                return "ZDT2: Concave Pareto front\n" +
                       "30-dimensional problem\n" +
                       "True front: f2 = 1 - f1^2";
            case ZDT3:
                return "ZDT3: Discontinuous Pareto front\n" +
                       "30-dimensional problem\n" +
                       "Multiple disconnected segments";
            case FON:
                return "FON (Fonseca-Fleming): Concave Pareto front\n" +
                       "3-dimensional problem\n" +
                       "Non-linear objectives";
            case KUR:
                return "KUR (Kursawe): Non-convex, discontinuous front\n" +
                       "3-dimensional problem\n" +
                       "Complex landscape";
            default:
                return "Unknown problem type";
        }
    }
}
