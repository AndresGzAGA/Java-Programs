import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.LogarithmicAxis;
// import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
// import org.jfree.data.statistics.HistogramDataset;
// import org.jfree.data.statistics.HistogramType;
import org.jfree.data.xy.DefaultXYDataset;

// import org.jfree.data.category.DefaultCategoryDataset;
// import org.jfree.data.xy.IntervalXYDataset;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
// import java.util.Arrays;
import java.util.List;

public class PrimeFactor extends JFrame {

    public PrimeFactor(String title) {
        super(title);
        JFreeChart histogram = createHistogram();
        ChartPanel chartPanel = new ChartPanel(histogram);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        setContentPane(chartPanel);
    }

    private JFreeChart createHistogram() {
        int N_max = 10000;
        List<Integer> factors = new ArrayList<>();

        int[] N = new int[N_max - 1];
        int[] I = new int[N_max - 1];

        for (int i = 0; i < N_max - 1; i++) {
            N[i] = i + 2;
            I[i] = 2;
        }

        while (true) {
            boolean cont = false;
            for (int i = 0; i < N_max - 1; i++) {
                if (I[i] * I[i] <= N[i]) {
                    cont = true;
                    if (N[i] % I[i] == 0) {
                        N[i] /= I[i];
                        factors.add(I[i]);
                    } else {
                        I[i]++;
                    }
                }
            }
            if (!cont) break;
        }

        for (int n : N) {
            if (n > 1) {
                factors.add(n);
            }
        }

        // Calcular frecuencias de factores primos
        int[] histogram = new int[N_max];
        for (int factor : factors) {
            if (factor < N_max) {
                histogram[factor]++;
            }
        }

        // Quitar frecuencias cero
        List<Double> data = new ArrayList<>();
        List<Double> primes = new ArrayList<>();
        for (int i = 0; i < histogram.length; i++) {
            if (histogram[i] > 0) {
                data.add((double) histogram[i]);
                primes.add((double) i);
            }
        }

        double[][] dataArray = new double[2][data.size()];

        for (int i = 0; i < primes.size() && i < data.size(); i++) {
            dataArray[0][i] = primes.get(i);
            dataArray[1][i] = data.get(i);
        }


        DefaultXYDataset dataset1 = new DefaultXYDataset();
        dataset1.addSeries("Prime Factors", dataArray);
        JFreeChart scatterChart = ChartFactory.createScatterPlot(
                "Number of Prime Factors for All Numbers Between 2 and " + N_max,
                "p",
                "#p",
                dataset1
        );


        // double[] dataArray = data.stream().mapToDouble(Double::doubleValue).toArray();

        // DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        // for (int i = 0; i < histogram.length; i++) {
        //     if (histogram[i] > 0) {
        //         dataset.addValue(histogram[i], "Prime Factors", Integer.toString(i));
        //     }
        // }


        // HistogramDataset dataset = new HistogramDataset();
        // dataset.addSeries("Prime Factors", dataArray, dataArray.length);
        // JFreeChart histogramChart = ChartFactory.createHistogram(
        //        "Number of Prime Factors for All Numbers Between 2 and " + N_max,
        //        "p",
        //        "#p",
        //         (IntervalXYDataset) dataset,
        //        PlotOrientation.VERTICAL,
        //        true,
        //        true,
        //        false
        //         );
        // XYPlot plot = (XYPlot) histogramChart.getPlot();
        // LogarithmicAxis logAxis = new LogarithmicAxis("#p");
        // plot.setRangeAxis(logAxis);
        // return histogramChart;

        XYPlot plot = (XYPlot) scatterChart.getPlot();
        LogarithmicAxis logAxis = new LogarithmicAxis("#p");
        plot.setRangeAxis(logAxis);

        return scatterChart;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PrimeFactor demo = new PrimeFactor("Prime Factor Histogram");
            demo.setSize(800, 600);
            demo.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            demo.setLocationRelativeTo(null); // Center the frame on screen
            demo.setVisible(true);
        });
    }
}
