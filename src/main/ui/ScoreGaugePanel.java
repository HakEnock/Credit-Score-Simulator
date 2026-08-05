package ui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;
import javax.swing.Timer;

// Visual component that draws and animates a credit score from 300 to 850.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class ScoreGaugePanel extends JPanel {
    private static final int MINIMUM_SCORE = 300;
    private static final int MAXIMUM_SCORE = 850;
    private static final int ARC_START = 180;
    private static final int ARC_EXTENT = -180;

    private int displayedScore;
    private int targetScore;
    private Timer animationTimer;

    // EFFECTS: creates a gauge displaying the minimum simulated score
    public ScoreGaugePanel() {
        displayedScore = MINIMUM_SCORE;
        targetScore = MINIMUM_SCORE;
        setPreferredSize(new Dimension(310, 250));
    }

    // MODIFIES: this
    // EFFECTS: animates the gauge from its current value to the given score
    public void setScore(int score) {
        targetScore = Math.max(MINIMUM_SCORE, Math.min(MAXIMUM_SCORE, score));
        if (animationTimer != null) {
            animationTimer.stop();
        }
        animationTimer = new Timer(15, event -> advanceAnimation());
        animationTimer.start();
    }

    // MODIFIES: this
    // EFFECTS: resets the gauge immediately to the minimum score
    public void resetScore() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
        displayedScore = MINIMUM_SCORE;
        targetScore = MINIMUM_SCORE;
        repaint();
    }

    // MODIFIES: this
    // EFFECTS: advances the displayed score toward its target and repaints
    private void advanceAnimation() {
        int difference = targetScore - displayedScore;
        if (difference == 0) {
            animationTimer.stop();
            return;
        }
        int step = Math.max(1, Math.abs(difference) / 18);
        int direction = difference > 0 ? 1 : -1;
        displayedScore += direction * step;
        preventOvershoot(direction);
        repaint();
    }

    // MODIFIES: this
    // EFFECTS: prevents the animated value from passing its target score
    private void preventOvershoot(int direction) {
        if ((direction > 0 && displayedScore > targetScore)
                || (direction < 0 && displayedScore < targetScore)) {
            displayedScore = targetScore;
        }
    }

    // MODIFIES: g
    // EFFECTS: draws the gauge arcs, needle, score, and range labels
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D graphics = (Graphics2D) g.create();
        configureGraphics(graphics);
        int radius = calculateRadius();
        int centerX = getWidth() / 2;
        int centerY = Math.min(getHeight() - 55, radius + 38);
        drawArc(graphics, centerX, centerY, radius);
        drawNeedle(graphics, centerX, centerY, radius);
        drawScoreText(graphics, centerX, centerY, radius);
        graphics.dispose();
    }

    // MODIFIES: graphics
    // EFFECTS: enables smooth drawing and rounded gauge strokes
    private void configureGraphics(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setStroke(new BasicStroke(18, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
    }

    // EFFECTS: returns the largest gauge radius that fits in this panel
    private int calculateRadius() {
        return Math.max(70, Math.min((getWidth() - 56) / 2, getHeight() - 92));
    }

    // MODIFIES: graphics
    // EFFECTS: draws the score range arc
    private void drawArc(Graphics2D graphics, int centerX, int centerY, int radius) {
        int diameter = radius * 2;
        int x = centerX - radius;
        int y = centerY - radius;
        graphics.setColor(getForeground());
        graphics.drawArc(x, y, diameter, diameter, ARC_START, ARC_EXTENT);
    }

    // MODIFIES: graphics
    // EFFECTS: draws the gauge needle at the displayed score position
    private void drawNeedle(Graphics2D graphics, int centerX, int centerY, int radius) {
        double ratio = (displayedScore - MINIMUM_SCORE)
                / (double) (MAXIMUM_SCORE - MINIMUM_SCORE);
        double angle = Math.PI - ratio * Math.PI;
        int length = radius - 10;
        int endX = centerX + (int) (Math.cos(angle) * length);
        int endY = centerY - (int) (Math.sin(angle) * length);
        graphics.setColor(getForeground());
        graphics.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        graphics.drawLine(centerX, centerY, endX, endY);
        graphics.fillOval(centerX - 7, centerY - 7, 14, 14);
    }

    // MODIFIES: graphics
    // EFFECTS: draws the current score and the minimum and maximum labels
    private void drawScoreText(Graphics2D graphics, int centerX, int centerY, int radius) {
        graphics.setColor(getForeground());
        graphics.setFont(getFont().deriveFont(36.0F));
        drawCentered(graphics, Integer.toString(displayedScore), centerX, centerY - 18);
        graphics.setFont(getFont().deriveFont(12.0F));
        drawCentered(graphics, "300 - 850", centerX, centerY + 15);
        graphics.drawString("300", centerX - radius - 8, centerY + 30);
        graphics.drawString("850", centerX + radius - 22, centerY + 30);
    }

    // MODIFIES: graphics
    // EFFECTS: draws the given text horizontally centered at the given position
    private void drawCentered(Graphics2D graphics, String text, int centerX, int y) {
        int width = graphics.getFontMetrics().stringWidth(text);
        graphics.drawString(text, centerX - width / 2, y);
    }
}
