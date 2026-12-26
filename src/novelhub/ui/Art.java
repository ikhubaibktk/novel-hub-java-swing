package novelhub.ui;

import novelhub.model.Novel;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.text.AttributedString;
import java.util.*;
import java.util.List;

/** Everything drawn in code: the logo, the navigation icons and the book covers. */
public final class Art {
    private static final Map<String, Image> CACHE = new HashMap<>();

    private Art() { }

    /** The NH logo, rebuilt from the original 1932 x 1932 artwork. */
    public static BufferedImage logo(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Widgets.smooth(img.getGraphics());
        double s = size / 1500.0;
        g.scale(s, s);
        g.translate(-216, -216);
        g.setColor(Color.WHITE);
        Path2D left = new Path2D.Double();
        left.moveTo(936, 222);
        left.lineTo(936, 1710);
        left.lineTo(807.5, 1483);
        left.lineTo(807.5, 1187);
        left.lineTo(566, 976);
        left.lineTo(566, 1230);
        left.lineTo(430, 1230);
        left.lineTo(430, 826);
        left.curveTo(430, 768, 498, 730, 546, 778);
        left.lineTo(807.5, 1007);
        left.lineTo(807.5, 449);
        left.closePath();
        g.fill(left);
        int[] x = {996, 1125, 1125, 1366, 1366, 1502, 1502, 1366, 1366, 1125, 1125, 996};
        int[] y = {222, 449, 921, 921, 758, 758, 1230, 1230, 1034, 1034, 1483, 1710};
        g.fillPolygon(x, y, x.length);
        g.dispose();
        return img;
    }

    public enum Glyph { HOME, STAR, SEARCH, USER, MENU }

    public static Icon icon(Glyph glyph, int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }

            public void paintIcon(Component c, Graphics graphics, int x, int y) {
                Graphics2D g = Widgets.smooth(graphics);
                g.translate(x, y);
                g.scale(size / 24.0, size / 24.0);
                g.setColor(color);
                draw(g, glyph);
                g.dispose();
            }
        };
    }

    private static void draw(Graphics2D g, Glyph glyph) {
        switch (glyph) {
            case HOME:
                g.fillPolygon(new int[]{12, 23, 20, 20, 14, 14, 10, 10, 4, 4, 1},
                        new int[]{2, 12, 12, 22, 22, 15, 15, 22, 22, 12, 12}, 11);
                break;
            case STAR:
                g.fill(star(12, 13, 12, 4.8));
                break;
            case SEARCH:
                g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawOval(3, 3, 13, 13);
                g.drawLine(15, 15, 21, 21);
                break;
            case USER:
                Area head = new Area(new Ellipse2D.Double(1, 1, 22, 22));
                head.subtract(new Area(new Ellipse2D.Double(8.5, 5, 7, 7)));
                Area body = new Area(new Ellipse2D.Double(5.5, 13, 13, 10));
                body.intersect(new Area(new Rectangle2D.Double(0, 0, 24, 18.5)));
                head.subtract(body);
                g.fill(head);
                break;
            default:
                for (int y = 4; y <= 18; y += 7) g.fillRoundRect(2, y, 20, 3, 3, 3);
        }
    }

    private static Shape star(double cx, double cy, double outer, double inner) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? outer : inner;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double px = cx + r * Math.cos(a), py = cy + r * Math.sin(a);
            if (i == 0) p.moveTo(px, py);
            else p.lineTo(px, py);
        }
        p.closePath();
        return p;
    }

    /** Uses cover.png / cover.jpg when the novel folder has one, otherwise draws a cover. */
    public static Image cover(Novel novel, Path picture, int w, int h) {
        String key = novel.getId() + "|" + novel.getTitle() + "|" + novel.getAuthor() + "|" + novel.getTags() + w;
        return CACHE.computeIfAbsent(key, k -> {
            if (picture != null) {
                try {
                    BufferedImage file = ImageIO.read(picture.toFile());
                    if (file != null) return fit(file, w * 2, h * 2);
                } catch (IOException e) {
                    System.err.println("Cannot read cover " + picture);
                }
            }
            return drawCover(novel, w, h);
        });
    }

    /** Scales a picture into the cover area without stretching it. */
    private static BufferedImage fit(BufferedImage picture, int w, int h) {
        double scale = Math.min((double) w / picture.getWidth(), (double) h / picture.getHeight());
        int width = (int) Math.round(picture.getWidth() * scale);
        int height = (int) Math.round(picture.getHeight() * scale);
        BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.drawImage(picture.getScaledInstance(width, height, Image.SCALE_SMOOTH),
                (w - width) / 2, (h - height) / 2, null);
        g.dispose();
        return canvas;
    }

    private static BufferedImage drawCover(Novel novel, int w, int h) {
        BufferedImage img = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = Widgets.smooth(img.getGraphics());
        g.scale(w * 2 / 200.0, h * 2 / 290.0); // design on a 200 x 290 canvas

        float hue = ((novel.getTitle().hashCode() & 0x7fffffff) % 360) / 360f;
        g.setPaint(new GradientPaint(0, 0, Color.getHSBColor(hue, 0.60f, 0.45f),
                0, 290, Color.getHSBColor(hue + 0.08f, 0.75f, 0.12f)));
        g.fillRect(0, 0, 200, 290);
        motif(g, novel.getTags(), new Random(novel.getTitle().hashCode()));

        Color gold = new Color(240, 218, 160);
        g.setColor(gold);
        g.drawRect(8, 8, 183, 273);
        g.drawRect(11, 11, 177, 267);
        g.setColor(Color.WHITE);
        centred(g, novel.getTitle(), new Font(Font.SERIF, Font.BOLD, 23), 22);
        g.setColor(gold);
        centred(g, novel.getAuthor().toUpperCase(Locale.ROOT), new Font(Font.SERIF, Font.PLAIN, 11), 250);
        g.dispose();
        return img;
    }

    private static void motif(Graphics2D g, List<String> tags, Random random) {
        g.setColor(new Color(255, 255, 255, 60));
        g.setStroke(new BasicStroke(2.5f));
        if (tags.contains("sea") || tags.contains("island")) {
            g.fillOval(75, 140, 50, 50);
            for (int y = 190; y < 240; y += 14)
                for (int x = 20; x < 180; x += 32) g.drawArc(x, y, 32, 14, 0, 180);
        } else if (tags.contains("scifi")) {
            for (int i = 0; i < 45; i++) g.fillOval(15 + random.nextInt(170), 110 + random.nextInt(130), 3, 3);
            g.fillOval(68, 145, 64, 64);
            g.drawOval(40, 164, 120, 26);
        } else if (tags.contains("supernatural") || tags.contains("mystery")) {
            Area moon = new Area(new Ellipse2D.Double(65, 140, 70, 70));
            moon.subtract(new Area(new Ellipse2D.Double(85, 130, 70, 70)));
            g.fill(moon);
            for (int y = 215; y < 245; y += 9) g.drawLine(30 + random.nextInt(30), y, 140 + random.nextInt(30), y);
        } else if (tags.contains("animals")) {
            g.fillOval(75, 180, 50, 40);
            for (int i = 0; i < 4; i++) g.fillOval(58 + i * 23, i == 0 || i == 3 ? 165 : 148, 18, 25);
        } else {
            for (int i = 0; i < 9; i++) {
                int r = 6 + random.nextInt(14);
                g.fill(star(30 + random.nextInt(140), 125 + random.nextInt(105), r, r * 0.4));
            }
        }
    }

    private static void centred(Graphics2D g, String text, Font font, float top) {
        if (text.isEmpty()) return;
        AttributedString s = new AttributedString(text);
        s.addAttribute(TextAttribute.FONT, font);
        LineBreakMeasurer m = new LineBreakMeasurer(s.getIterator(), g.getFontRenderContext());
        float y = top;
        for (int line = 0; line < 4 && m.getPosition() < text.length(); line++) {
            TextLayout layout = m.nextLayout(164);
            y += layout.getAscent();
            layout.draw(g, 100 - layout.getAdvance() / 2, y);
            y += layout.getDescent() + layout.getLeading();
        }
    }
}
