package HomeTheatre;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;

class Projector {

//    private static final int COLS = 720;
//    private static final int ROWS = 270;

    private final JFrame frame;
    private final AsciiPanel area;

    Projector(String title, int cols, int rows, float font_size) {
        frame = new JFrame(title);

        frame.setIconImage(loadImage());

        Font font = loadFont(font_size);
        area = new AsciiPanel(font, cols, rows);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(area, BorderLayout.CENTER);

        frame.setResizable(false);
        frame.setAlwaysOnTop(true);
        frame.setLocationByPlatform(true);

        frame.pack();
        frame.setVisible(true);

        SwingUtilities.invokeLater(this::fixContentSize);
    }

    private Image loadImage() {
        try {
            InputStream in = Projector.class.getResourceAsStream("/icons/icon.jpg");
            if (in == null) return null;

            try (in) {
                return javax.imageio.ImageIO.read(in);
            }
        } catch (Exception e) {
            System.err.println("Не удалось загрузить иконку: " + "/icons/icon.png");
            return null;
        }
    }

    /**
     * Принимает кадр как сплошную строку ASCII-символов
     * без переводов строк. Сам режет её на строки по COLS символов.
     */
    void frame(String text) {
        SwingUtilities.invokeLater(() -> area.setFrame(text));
    }

    void close() {
        SwingUtilities.invokeLater(frame::dispose);
    }

    private Font loadFont(float font_size) {
        InputStream in = Projector.class.getResourceAsStream("/fonts/JetBrainsMonoNL-Regular.ttf");

        if (in != null) {
            try (in) {
                Font font = Font.createFont(Font.TRUETYPE_FONT, in);
                return font.deriveFont(Font.PLAIN, font_size);
            } catch (Exception e) {
                System.err.println("Не удалось загрузить программный шрифт: " + e.getMessage());
            }
        }

        return new Font(Font.MONOSPACED, Font.PLAIN, 8);
    }

    private void fixContentSize() {
        Dimension target = area.getPreferredSize();

        for (int i = 0; i < 5; i++) {
            Dimension actual = area.getSize();

            int dx = target.width - actual.width;
            int dy = target.height - actual.height;

            if (dx == 0 && dy == 0) {
                break;
            }

            frame.setSize(frame.getWidth() + dx, frame.getHeight() + dy);
            frame.validate();
        }
    }

    private static class AsciiPanel extends JPanel {

        private final int cols;
        private final int rows;
        private final String sample;
        private final String[] lines;

        private int cellHeight;
        private int ascent;

        private Font measuredFont;
        private double measuredScaleX = Double.NaN;
        private double measuredScaleY = Double.NaN;

        private boolean resizeScheduled = false;

        AsciiPanel(Font font, int cols, int rows) {
            this.cols = cols;
            this.rows = rows;
            this.sample = "@".repeat(cols);

            this.lines = new String[rows];
            for (int i = 0; i < rows; i++) {
                lines[i] = "";
            }

            setFont(font);
            setOpaque(true);
            setBackground(Color.WHITE);
            setForeground(Color.BLACK);
            setFocusable(false);
            setDoubleBuffered(true);

            // Стартовый приблизительный размер.
            // Он будет уточнён после первой реальной отрисовки.
            FontMetrics fm = roughFontMetrics(font);

            int w = fm.stringWidth(sample);
            int h = fm.getHeight();

            if (w <= 0) {
                w = cols * Math.max(1, fm.charWidth('@'));
            }

            if (h <= 0) {
                h = 16;
            }

            cellHeight = h;
            ascent = fm.getAscent();

            Dimension preferred = new Dimension(w, rows * h);
            setPreferredSize(preferred);
            setMinimumSize(preferred);
        }

        private static FontMetrics roughFontMetrics(Font font) {
            BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setFont(font);
            FontMetrics fm = g.getFontMetrics();
            g.dispose();
            return fm;
        }

        void setFrame(String frame) {
            if (frame == null) {
                frame = "";
            }

            String clean = frame.replace("\r", "").replace("\n", "");

            int total = cols * rows;

            if (clean.length() > total) {
                clean = clean.substring(0, total);
            }

            int pos = 0;

            for (int r = 0; r < rows; r++) {
                int end = Math.min(pos + cols, clean.length());

                String line = (pos < clean.length())
                        ? clean.substring(pos, end)
                        : "";

                if (line.length() < cols) {
                    StringBuilder sb = new StringBuilder(cols);
                    sb.append(line);

                    while (sb.length() < cols) {
                        sb.append(' ');
                    }

                    line = sb.toString();
                }

                lines[r] = line;
                pos = end;
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_FRACTIONALMETRICS,
                    RenderingHints.VALUE_FRACTIONALMETRICS_OFF
            );

            g2.setFont(getFont());

            updateRealMetricsIfNeeded(g2);

            g2.setColor(getForeground());

            int y = ascent;

            for (int r = 0; r < rows; r++) {
                g2.drawString(lines[r], 0, y);
                y += cellHeight;
            }
        }

        private void updateRealMetricsIfNeeded(Graphics2D g2) {
            Font font = getFont();

            double sx = g2.getTransform().getScaleX();
            double sy = g2.getTransform().getScaleY();

            boolean changed =
                    measuredFont == null ||
                            !measuredFont.equals(font) ||
                            Double.isNaN(measuredScaleX) ||
                            Double.isNaN(measuredScaleY) ||
                            Math.abs(sx - measuredScaleX) > 0.001 ||
                            Math.abs(sy - measuredScaleY) > 0.001;

            if (!changed) {
                return;
            }

            FontMetrics fm = g2.getFontMetrics(font);

            int w = fm.stringWidth(sample);
            int h = fm.getHeight();

            if (w <= 0 || h <= 0) {
                return;
            }

            measuredFont = font;
            measuredScaleX = sx;
            measuredScaleY = sy;

            ascent = fm.getAscent();
            cellHeight = h;

            Dimension desired = new Dimension(w, rows * h);

            if (!desired.equals(getPreferredSize()) && !resizeScheduled) {
                resizeScheduled = true;

                SwingUtilities.invokeLater(() -> {
                    resizeScheduled = false;

                    setPreferredSize(desired);
                    setMinimumSize(desired);
                    revalidate();

                    Window window = SwingUtilities.getWindowAncestor(this);
                    if (window != null) {
                        window.pack();
                    }
                });
            }
        }
    }
}