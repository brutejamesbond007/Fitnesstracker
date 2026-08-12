import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ProgressChartPanel extends JPanel {

    public enum ChartType {
        BAR,
        LINE
    }

    private List<String[]> data;
    private ChartType chartType;

    public ProgressChartPanel(ChartType chartType) {

        this.chartType = chartType;
        this.data = new ArrayList<>();

        setPreferredSize(
                new Dimension(850, 320)
        );

        setBackground(Color.WHITE);
    }

    public void setData(List<String[]> data) {

        this.data = data;

        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g =
                (Graphics2D) graphics;

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        int left = 70;
        int right = 40;
        int top = 45;
        int bottom = 75;

        int graphWidth =
                width - left - right;

        int graphHeight =
                height - top - bottom;

        int xAxisY =
                top + graphHeight;

        // ---------------------------------------------
        // TITLE
        // ---------------------------------------------

        g.setColor(Color.BLACK);

        String title;

        if (chartType == ChartType.BAR) {

            title =
                    "Daily Calories Burned";

        } else {

            title =
                    "Cardio Progression";
        }

        g.drawString(
                title,
                left,
                20
        );

        // ---------------------------------------------
        // NO DATA
        // ---------------------------------------------

        if (data == null || data.isEmpty()) {

            g.drawString(
                    "No workout data available.",
                    left,
                    top + 30
            );

            return;
        }

        // ---------------------------------------------
        // FIND MAX CALORIES
        // ---------------------------------------------

        int maxCalories = 0;

        for (String[] row : data) {

            int calories =
                    Integer.parseInt(
                            row[1]
                    );

            if (calories > maxCalories) {

                maxCalories = calories;
            }
        }

        if (maxCalories <= 0) {

            maxCalories = 1;
        }

        // Leave headroom above highest point
        maxCalories =
                (int) Math.ceil(
                        maxCalories * 1.20
                );

        // ---------------------------------------------
        // DRAW AXES
        // ---------------------------------------------

        g.setColor(Color.DARK_GRAY);
        g.setStroke(new BasicStroke(2));

        g.drawLine(
                left,
                top,
                left,
                xAxisY
        );

        g.drawLine(
                left,
                xAxisY,
                left + graphWidth,
                xAxisY
        );

        // Axis labels
        g.drawString(
                "Calories",
                10,
                top - 10
        );

        g.drawString(
                "Workout Date",
                left + graphWidth / 2 - 35,
                height - 10
        );

        // ---------------------------------------------
        // Y AXIS GRID + VALUES
        // ---------------------------------------------

        int divisions = 5;

        for (int i = 0; i <= divisions; i++) {

            int calories =
                    maxCalories * i / divisions;

            int y =
                    xAxisY
                            - graphHeight * i / divisions;

            g.setColor(Color.LIGHT_GRAY);

            g.drawLine(
                    left,
                    y,
                    left + graphWidth,
                    y
            );

            g.setColor(Color.BLACK);

            g.drawString(
                    String.valueOf(calories),
                    25,
                    y + 5
            );
        }

        // ---------------------------------------------
        // DRAW SELECTED CHART
        // ---------------------------------------------

        if (chartType == ChartType.BAR) {

            drawBarGraph(
                    g,
                    left,
                    xAxisY,
                    graphWidth,
                    graphHeight,
                    maxCalories
            );

        } else {

            drawLineGraph(
                    g,
                    left,
                    xAxisY,
                    graphWidth,
                    graphHeight,
                    maxCalories
            );
        }
    }

    // ---------------------------------------------------------
    // BAR GRAPH
    // ---------------------------------------------------------

    private void drawBarGraph(
            Graphics2D g,
            int left,
            int xAxisY,
            int graphWidth,
            int graphHeight,
            int maxCalories) {

        int count = data.size();

        if (count == 0) {
            return;
        }

        int sectionWidth =
                graphWidth / count;

        int barWidth =
                Math.max(
                        10,
                        sectionWidth / 2
                );

        for (int i = 0; i < count; i++) {

            String date =
                    data.get(i)[0];

            int calories =
                    Integer.parseInt(
                            data.get(i)[1]
                    );

            int barHeight =
                    (int) (
                            ((double) calories
                                    / maxCalories)
                                    * graphHeight
                    );

            int x =
                    left
                            + i * sectionWidth
                            + (sectionWidth - barWidth) / 2;

            int y =
                    xAxisY - barHeight;

            g.setColor(
                    new Color(
                            70,
                            130,
                            180
                    )
            );

            g.fillRect(
                    x,
                    y,
                    barWidth,
                    barHeight
            );

            g.setColor(Color.BLACK);

            g.drawString(
                    String.valueOf(calories),
                    x,
                    y - 5
            );

            g.drawString(
                    formatDate(date),
                    x - 8,
                    xAxisY + 20
            );
        }
    }

    // ---------------------------------------------------------
    // NORMAL SLOPED LINE GRAPH
    // ---------------------------------------------------------

    private void drawLineGraph(
            Graphics2D g,
            int left,
            int xAxisY,
            int graphWidth,
            int graphHeight,
            int maxCalories) {

        int count = data.size();

        if (count == 0) {
            return;
        }

        int previousX = -1;
        int previousY = -1;

        g.setStroke(
                new BasicStroke(
                        3,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                )
        );

        for (int i = 0; i < count; i++) {

            String date =
                    data.get(i)[0];

            int calories =
                    Integer.parseInt(
                            data.get(i)[1]
                    );

            int x;

            if (count == 1) {

                x =
                        left + graphWidth / 2;

            } else {

                x =
                        left
                                + i * graphWidth
                                / (count - 1);
            }

            int y =
                    xAxisY
                            - (int) (
                            ((double) calories
                                    / maxCalories)
                                    * graphHeight
                    );

            // Direct line from previous point to current point
            if (previousX != -1) {

                g.setColor(Color.RED);

                g.drawLine(
                        previousX,
                        previousY,
                        x,
                        y
                );
            }

            // Data point
            g.setColor(Color.RED);

            g.fillOval(
                    x - 5,
                    y - 5,
                    10,
                    10
            );

            // Calories above point
            g.setColor(Color.BLACK);

            g.drawString(
                    String.valueOf(calories),
                    x - 10,
                    y - 10
            );

            // Date under point
            g.drawString(
                    formatDate(date),
                    x - 18,
                    xAxisY + 20
            );

            previousX = x;
            previousY = y;
        }
    }

    // ---------------------------------------------------------
    // SHORTEN DATE FOR GRAPH
    // 2026-08-09 -> 08-09
    // ---------------------------------------------------------

  private String formatDate(String date) {

    return date;
}

}
