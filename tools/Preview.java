import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Desktop preview of the widget, for checking the design without a phone.
 *
 * It draws the four layouts with Java2D from the real vector drawables and the real number font.
 * The geometry mirrors res/layout/widget_*.xml and WidgetRenderer by hand, so it is an
 * approximation: the phone is the final judge.
 *
 * Usage: java Preview.java <app/src/main/res> <out.png> [count [--one <width dp> <height dp>]]
 *        java Preview.java <app/src/main/res> <out.png> --row <width>x<height>:<state>:<count>[:<time>] ...
 *        java Preview.java <app/src/main/res> <out.png> --social
 */
public class Preview {

    static final float S = 3f; // pixels per dp
    static final Color PURPLE = new Color(0x2B0A3D), PURPLE_LIGHT = new Color(0x44135F);
    static final Color ORANGE = new Color(0xFF8F00), YELLOW = new Color(0xFFC107);
    static final Color PINK = new Color(0xE91E63), TURQUOISE = new Color(0x00BFA5);
    static final Color BONE = new Color(0xFFF8E1);
    static final Color[] FLAGS = {PINK, YELLOW, TURQUOISE, ORANGE, BONE};
    static final float RADIUS = 28f;

    record VPath(Path2D shape, Color fill, Color stroke, float strokeWidth) {}

    record Vector(float vw, float vh, List<VPath> paths) {}

    static Vector calavera, marigold, flag, flowersCorner, ofrendaCorner, candle, butterfly, sparkles;
    static Font countFont, textFont, pillFont;

    /** State of the timer being drawn: 0 running, 1 frozen, 2 switched off (Timer.State). */
    static int state;

    /** Contact sheet of vector drawables: java Preview.java --sheet out.png a.xml b.xml ... */
    static void sheet(String[] args) throws Exception {
        int n = args.length - 2, cell = 150, cols = Math.min(n, 6), rows = (n + cols - 1) / cols;
        BufferedImage img = new BufferedImage(Math.round(cols * cell * S), Math.round(rows * cell * S),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.scale(S, S);
        g.setColor(PURPLE);
        g.fillRect(0, 0, cols * cell, rows * cell);
        for (int i = 0; i < n; i++) {
            File f = new File(args[i + 2]);
            float x = (i % cols) * cell, y = (i / cols) * cell;
            draw(g, load(f), x + 10, y + 8, cell - 20, cell - 34, false);
            // The same drawable at the small size it has inside the widget.
            draw(g, load(f), x + 4, y + cell - 44, 28, 28, false);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
            g.setColor(BONE);
            g.drawString(f.getName(), x + 36, y + cell - 8);
        }
        g.dispose();
        ImageIO.write(img, "png", new File(args[1]));
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        if (args[0].equals("--sheet")) {
            sheet(args);
            return;
        }
        File res = new File(args[0]);
        long count = args.length > 2 && !args[2].startsWith("--") ? Long.parseLong(args[2]) : 12345L;
        calavera = load(new File(res, "drawable/calavera.xml"));
        marigold = load(new File(res, "drawable/marigold.xml"));
        flag = load(new File(res, "drawable/papel_flag.xml"));
        flowersCorner = load(new File(res, "drawable/flowers_corner.xml"));
        ofrendaCorner = load(new File(res, "drawable/ofrenda_corner.xml"));
        candle = load(new File(res, "drawable/candle.xml"));
        butterfly = load(new File(res, "drawable/butterfly.xml"));
        sparkles = load(new File(res, "drawable/sparkles.xml"));
        countFont = Font.createFont(Font.TRUETYPE_FONT, new File(res, "font/lilita_one.ttf"));
        textFont = new Font("Segoe UI Semibold", Font.PLAIN, 12);
        pillFont = new Font("Segoe UI Black", Font.PLAIN, 12);

        initCountMetrics();
        if (args.length > 2 && args[2].equals("--row")) {
            row(args);
            return;
        }
        if (args.length > 2 && args[2].equals("--social")) {
            social(args);
            return;
        }
        if (args.length > 3 && args[3].equals("--one")) {
            // One widget on a transparent ground: the picture shown in the widget picker.
            float w = Float.parseFloat(args[4]), h = Float.parseFloat(args[5]);
            BufferedImage one = new BufferedImage(Math.round(w * S), Math.round(h * S), BufferedImage.TYPE_INT_ARGB);
            Graphics2D o = hints(one.createGraphics());
            o.scale(S, S);
            widget(o, w, h, count, 0);
            o.dispose();
            ImageIO.write(one, "png", new File(args[1]));
            return;
        }

        // width, height in dp: the phone's 2x2 in the three states first, then other sizes
        float[][] sizes = {{222, 228}, {222, 228}, {222, 228}, {170, 100}, {170, 100}, {185, 270},
                {160, 160}, {110, 215}, {360, 190}, {340, 100}};
        int[] states = {0, 1, 2, 0, 2, 1, 2, 0, 0, 1};
        long[] counts = {count, count, count, count, count, count, 7, 987654, count * 100 + 67, 63637314L};
        float gap = 14, x = gap, maxH = 0, total = gap;
        for (float[] s : sizes) {
            total += s[0] + gap;
            maxH = Math.max(maxH, s[1]);
        }
        BufferedImage img = new BufferedImage(Math.round(total * S), Math.round((maxH + 2 * gap) * S),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = hints(img.createGraphics());
        g.setColor(new Color(0x30363C)); // stand-in for a wallpaper
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.scale(S, S);
        for (int i = 0; i < sizes.length; i++) {
            Graphics2D w = (Graphics2D) g.create();
            w.translate(x, gap);
            widget(w, sizes[i][0], sizes[i][1], counts[i], states[i]);
            w.dispose();
            x += sizes[i][0] + gap;
        }
        g.dispose();
        ImageIO.write(img, "png", new File(args[1]));
    }

    /**
     * A row of widgets on a transparent ground, for the pictures of the README. Every widget is
     * given as width x height in dp, state (0 running, 1 frozen, 2 off), count and optionally the
     * elapsed time with dots for colons: 222x228:0:10133:01.23.45.
     */
    static void row(String[] args) throws Exception {
        int n = args.length - 3;
        float[] w = new float[n], h = new float[n];
        int[] states = new int[n];
        long[] counts = new long[n];
        String[] times = new String[n];
        float gap = 14, total = gap, maxH = 0;
        for (int i = 0; i < n; i++) {
            String[] part = args[i + 3].split("[x:]");
            w[i] = Float.parseFloat(part[0]);
            h[i] = Float.parseFloat(part[1]);
            states[i] = Integer.parseInt(part[2]);
            counts[i] = Long.parseLong(part[3]);
            times[i] = part.length > 4 ? part[4].replace('.', ':') : elapsed;
            total += w[i] + gap;
            maxH = Math.max(maxH, h[i]);
        }
        BufferedImage img = new BufferedImage(Math.round(total * S), Math.round((maxH + 2 * gap) * S),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = hints(img.createGraphics());
        g.scale(S, S);
        float x = gap;
        for (int i = 0; i < n; i++) {
            Graphics2D one = (Graphics2D) g.create();
            one.translate(x, gap + (maxH - h[i]) / 2);
            elapsed = times[i];
            widget(one, w[i], h[i], counts[i], states[i]);
            one.dispose();
            x += w[i] + gap;
        }
        g.dispose();
        ImageIO.write(img, "png", new File(args[1]));
    }

    // ---- the social preview card of the repository ----

    /**
     * The picture GitHub shows when the repository is shared, 1280 x 640 px:
     * java Preview.java <app/src/main/res> <out.png> --social
     *
     * GitHub may crop up to 80 px from every side, so the text and the widget stay inside that
     * border and only decoration crosses it.
     */
    static void social(String[] args) throws Exception {
        final int w = 1280, h = 640, safe = 80;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = hints(img.createGraphics());
        g.setPaint(new GradientPaint(0, 0, PURPLE_LIGHT, 0, h, new Color(0x1B0627)));
        g.fillRect(0, 0, w, h);

        // The widget stands on the right, as tall as the safe area.
        float widgetW = 185, widgetH = 270, k = (h - 2f * safe) / widgetH;
        float left = w - safe - widgetW * k, top = safe;
        g.setPaint(new RadialGradientPaint(left + widgetW * k / 2, h / 2f, 440, new float[] {0f, 1f},
                new Color[] {new Color(0xE9, 0x1E, 0x63, 0x70), new Color(0xE9, 0x1E, 0x63, 0)}));
        g.fillRect(0, 0, w, h);

        for (int i = 6; i >= 1; i--) { // a soft shadow under the widget
            float grow = i * 4f, corner = 2 * RADIUS * k + 2 * grow;
            g.setColor(new Color(0x10, 0x00, 0x1A, 0x18));
            g.fill(new RoundRectangle2D.Float(left - grow, top - grow + 12, widgetW * k + 2 * grow,
                    widgetH * k + 2 * grow, corner, corner));
        }

        // Decoration that may be cropped: a garland along the top, marigolds along the bottom.
        Graphics2D garland = (Graphics2D) g.create();
        garland.scale(2.6, 2.6);
        garland(garland, w / 2.6f, 24, 27);
        garland.dispose();
        for (int i = 0; i * 68 < w + 68; i++) {
            float size = i % 2 == 0 ? 62 : 46;
            draw(g, marigold, i * 68 - size / 2, h - 30 - size / 2, size, size, false);
        }

        Graphics2D one = (Graphics2D) g.create();
        one.translate(left, top);
        one.scale(k, k);
        elapsed = "1:00:00";
        widget(one, widgetW, widgetH, 7259, 0); // an hour and the deaths of an hour
        one.dispose();

        float column = left - 48 - safe;
        float height = socialText(g, safe, 0, column, false);
        socialText(g, safe, safe + (h - 2 * safe - height) / 2, column, true);
        g.dispose();
        ImageIO.write(img, "png", new File(args[1]));
    }

    /** Lays out the text of the card from y downwards and returns its bottom; draws it if asked to. */
    static float socialText(Graphics2D g, float x, float y, float width, boolean paint) {
        Font kicker = pillFont.deriveFont(21f)
                .deriveFont(java.util.Map.of(java.awt.font.TextAttribute.TRACKING, 0.14f));
        Font body = textFont.deriveFont(31f);
        float titleSize = 118f, pitch = 42f;

        y += 16;
        if (paint) {
            g.setFont(kicker);
            g.setColor(TURQUOISE);
            g.drawString("ANDROID HOME-SCREEN WIDGET", x, y);
        }
        y += 34 - digitTop * titleSize; // digitTop is negative: the height of the capitals, roughly
        for (String line : new String[] {"Death", "Counter"}) {
            if (paint) title(g, line, titleSize, x, y);
            y += 0.93f * titleSize;
        }
        y += DEPTH * titleSize - 0.93f * titleSize + 58;

        g.setFont(body);
        FontMetrics fm = g.getFontMetrics();
        String[] texts = {"Counts how many people have died worldwide since you last tapped it.",
                "See the time you spend from another perspective."};
        Color[] colors = {BONE, YELLOW};
        for (int i = 0; i < texts.length; i++) {
            for (String line : wrap(texts[i], fm, width)) {
                if (paint) {
                    g.setColor(colors[i]);
                    g.drawString(line, x, y);
                }
                y += pitch;
            }
            y += 16;
        }
        return y - 16 - pitch + fm.getDescent();
    }

    /** A line of the title in the number's font, raised like the number. */
    static void title(Graphics2D g, String s, float size, float x, float baseline) {
        Font font = countFont.deriveFont(size).deriveFont(java.util.Map.of(
                java.awt.font.TextAttribute.KERNING, java.awt.font.TextAttribute.KERNING_ON));
        java.awt.Shape face = new java.awt.font.TextLayout(s, font, g.getFontRenderContext())
                .getOutline(AffineTransform.getTranslateInstance(x, baseline));
        float depth = DEPTH * size;
        Graphics2D d = (Graphics2D) g.create();
        for (int i = 3; i >= 1; i--) {
            d.setColor(new Color(0x14, 0x00, 0x21, 0x24));
            d.setStroke(new BasicStroke(i * SHADOW_BLUR * size * 0.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            d.draw(AffineTransform.getTranslateInstance(0, depth + SHADOW_DROP * size).createTransformedShape(face));
        }
        d.setColor(PINK);
        for (float o = depth; o > 0; o -= 0.5f) d.fill(AffineTransform.getTranslateInstance(0, o).createTransformedShape(face));
        d.setColor(ORANGE);
        d.fill(AffineTransform.getTranslateInstance(0, LIP * size).createTransformedShape(face));
        d.setPaint(new GradientPaint(0, baseline + digitTop * size, Color.WHITE, 0, baseline, new Color(0xFFE7A8)));
        d.fill(face);
        d.dispose();
    }

    static List<String> wrap(String s, FontMetrics fm, float width) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : s.split(" ")) {
            String longer = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && fm.stringWidth(longer) > width) {
                lines.add(line);
                line = word;
            } else {
                line = longer;
            }
        }
        lines.add(line);
        return lines;
    }

    static Graphics2D hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g;
    }

    // ---- the four layouts (mirrors of res/layout/widget_*.xml) ----

    static void widget(Graphics2D g, float w, float h, long count, int timerState) {
        state = timerState;
        RoundRectangle2D.Float outline = new RoundRectangle2D.Float(0, 0, w, h, 2 * RADIUS, 2 * RADIUS);
        g.setClip(outline);
        // drawable/widget_background.xml: gradient, pink glow, frame
        g.setPaint(new GradientPaint(0, 0, PURPLE_LIGHT, 0, h, PURPLE));
        g.fill(outline);
        float r = 0.6f * Math.min(w, h);
        g.setPaint(new RadialGradientPaint(w * 0.5f, h * 0.55f, r, new float[] {0f, 1f},
                new Color[] {new Color(0xE9, 0x1E, 0x63, 0x59), new Color(0xE9, 0x1E, 0x63, 0)}));
        g.fill(outline);
        g.setColor(new Color(0xFF, 0xC1, 0x07, 0xB3));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 1.5f, h - 1.5f, 2 * RADIUS - 1.5f, 2 * RADIUS - 1.5f));

        String number = String.format("%,d", count).replace(',', ' ');
        String noun = noun(count);
        if (h < 130) shortLayout(g, w, h, number, noun);
        else if (w >= 200) wideLayout(g, w, h, number, noun);
        else if (h >= 215) stackTallLayout(g, w, h, number, noun);
        else stackLayout(g, w, h, number, noun);
    }

    static void stackTallLayout(Graphics2D g, float w, float h, String number, String noun) {
        draw(g, ofrendaCorner, -3, h - 64 + 3, 64, 64, false);
        draw(g, ofrendaCorner, w - 64 + 3, h - 64 + 3, 64, 64, true);
        drawRotated(g, butterfly, 9, 30, 24, -18);
        draw(g, sparkles, w - 10 - 18, 30, 18, 18, false);
        garland(g, w, 21, 24);
        float top = 21 + 2, inner = w - 20, bottom = h - 10;
        float chronoRow = 22, labelRow = 14, skull = 92, gap = 6;
        float boxH = h - 21 - 2 - 10 - labelRow - chronoRow - skull - gap;
        float size = countSize(number, inner, boxH), countH = countHeight(size, boxH);
        float y = top + (bottom - top - (skull + gap + countH + labelRow + chronoRow)) / 2;
        draw(g, calavera, 10, y, inner, skull, false);
        count(g, number, size, 10, y + skull + gap, inner);
        text(g, label(noun, 11.5f, inner), 11.5f, BONE, w / 2, y + skull + gap + countH + labelRow / 2);
        pill(g, w / 2, y + skull + gap + countH + labelRow + chronoRow - 19, 19);
    }

    static void shortLayout(Graphics2D g, float w, float h, String number, String noun) {
        garland(g, w, 16, 17);
        float left = 8, top = 16 + 1, inner = w - 16, bottom = h - 6, infoRow = 14;
        float rowH = bottom - infoRow - top;
        draw(g, calavera, left, top, inner * 0.26f, rowH, false);
        float boxW = inner * 0.74f - 4, boxH = h - 16 - 1 - 6 - 14;
        float size = countSize(number, boxW, boxH), countH = countHeight(size, boxH);
        count(g, number, size, left + inner * 0.26f + 4, top + (rowH - countH) / 2, boxW);
        // info row: marigold, noun, separator, elapsed time, marigold
        g.setFont(textFont.deriveFont(10.5f));
        FontMetrics fm = g.getFontMetrics();
        String a = label(noun, 10.5f, 0), sep = "  ·  ", c = time();
        float textW = fm.stringWidth(a + sep + c), total = textW + 2 * 17;
        float tx = left + (inner - total) / 2 + 17;
        float mid = bottom - infoRow / 2, base = mid + fm.getAscent() / 2f - 1;
        draw(g, marigold, tx - 17, mid - 6, 12, 12, false);
        draw(g, marigold, tx + textW + 5, mid - 6, 12, 12, false);
        g.setColor(BONE);
        g.drawString(a + sep, tx, base);
        g.setColor(TURQUOISE);
        g.drawString(c, tx + fm.stringWidth(a + sep), base);
    }

    static void stackLayout(Graphics2D g, float w, float h, String number, String noun) {
        draw(g, flowersCorner, -5, h - 44 + 5, 44, 44, false);
        draw(g, flowersCorner, w - 44 + 5, h - 44 + 5, 44, 44, true);
        garland(g, w, 21, 24);
        float left = 10, top = 21 + 2, inner = w - 20, bottom = h - 10;
        float chronoRow = 22, labelRow = 14;
        float boxH = h - 21 - 2 - 10 - labelRow - chronoRow - 36;
        float size = countSize(number, inner, boxH), countH = countHeight(size, boxH);
        float skullH = bottom - chronoRow - labelRow - countH - top;
        draw(g, calavera, left, top, inner, skullH, false);
        count(g, number, size, left, top + skullH, inner);
        text(g, label(noun, 11.5f, inner), 11.5f, BONE, w / 2, bottom - chronoRow - labelRow / 2);
        pill(g, w / 2, bottom - 19, 19);
    }

    static void wideLayout(Graphics2D g, float w, float h, String number, String noun) {
        draw(g, ofrendaCorner, w - 62 + 3, h - 62 + 3, 62, 62, true);
        draw(g, sparkles, w - 9 - 18, 30, 18, 18, false);
        garland(g, w, 26, 30);
        float left = 12, top = 26 + 2, inner = w - 24, bottom = h - 10;
        float skullW = inner * 0.30f;
        draw(g, calavera, left, top, skullW, bottom - top, false);
        float boxW = inner * 0.70f - 6, labelRow = 17, chronoRow = 24;
        float boxH = h - 26 - 2 - 10 - labelRow - chronoRow;
        float size = countSize(number, boxW, boxH), countH = countHeight(size, boxH);
        float groupH = countH + labelRow + chronoRow;
        float boxX = left + skullW + 6, cx = boxX + boxW / 2, y = top + (bottom - top - groupH) / 2;
        count(g, number, size, boxX, y, boxW);
        text(g, label(noun, 12.5f, boxW), 12.5f, BONE, cx, y + countH + labelRow / 2);
        pill(g, cx, y + groupH - 20, 20);
        draw(g, flowersCorner, -6, h - 62 + 6, 62, 62, false);
        drawRotated(g, butterfly, 8, 31, 24, -18);
    }

    /** layout/garland_*.xml: paper sheets side by side, hanging from a string. */
    static void garland(Graphics2D g, float w, float height, float flagW) {
        float offset = 4f, flagH = height - offset, pitch = flagW + 2;
        int n = (int) Math.ceil(w / pitch) + 2;
        if (n % 2 == 0) n++;
        float start = (w - n * pitch) / 2;
        for (int i = 0; i < n; i++) {
            drawStretched(g, flag, start + i * pitch + 1, offset, flagW, flagH, FLAGS[i % FLAGS.length]);
        }
        g.setColor(new Color(0xFF, 0xF8, 0xE1, 0xCC));
        g.fill(new java.awt.geom.Rectangle2D.Float(0, offset, w, 1.5f));
    }

    /** The turquoise pill with a candle and the elapsed time; (cx, y) is its top centre. */
    /** The elapsed time shown by a running or frozen timer. */
    static String elapsed = "01:23:45";

    static String time() {
        return state == 2 ? "--:--" : elapsed;
    }

    static void pill(Graphics2D g, float cx, float y, float height) {
        String time = time();
        g.setFont(pillFont.deriveFont(13f));
        FontMetrics fm = g.getFontMetrics();
        float tw = fm.stringWidth(time), width = 8 + 12 + 4 + tw + 8, x = cx - width / 2;
        g.setColor(TURQUOISE);
        g.fill(new RoundRectangle2D.Float(x, y, width, height, height, height));
        draw(g, candle, x + 8, y + (height - 12) / 2, 12, 12, false);
        g.setColor(PURPLE);
        g.drawString(time, x + 8 + 12 + 4, y + height / 2 + (fm.getAscent() - fm.getDescent()) / 2f);
    }

    // ---- the number (mirror of CountPainter.kt) ----

    static final float GROUP_GAP = 0.26f, DEPTH = 0.075f, LIP = 0.022f, SHADOW_BLUR = 0.06f,
            SHADOW_DROP = 0.04f, TOP_MARGIN = 0.03f, FILL = 0.96f, MIN_SIZE = 12f, MAX_SIZE = 78f;
    static final float STRIKE_WIDTH = 0.085f, STRIKE_EDGE = 0.045f, STRIKE_OVERHANG = 0.10f, STRIKE_SLANT = 0.07f;
    /** Per state: face top, face bottom, lip, depth (res/values/colors.xml, count_*). */
    static final Color[][] COUNT_COLORS = {
        {new Color(0xFFDD4B), new Color(0xFFB300), ORANGE, PINK},
        {new Color(0xFFFFFF), new Color(0x9FEDE2), TURQUOISE, new Color(0x00796B)},
        {new Color(0x8F72A6), new Color(0x6C4F82), new Color(0x3A1A4F), new Color(0x3A1A4F)},
    };
    static final float[] advance = new float[10];
    static float cell, digitTop, digitBottom;

    static void initCountMetrics() {
        Font probe = countFont.deriveFont(1000f);
        java.awt.font.FontRenderContext frc = new java.awt.font.FontRenderContext(null, true, true);
        for (int i = 0; i < 10; i++) {
            advance[i] = (float) probe.getStringBounds(String.valueOf(i), frc).getWidth() / 1000f;
            cell = Math.max(cell, advance[i]);
        }
        java.awt.geom.Rectangle2D box = probe.createGlyphVector(frc, "0123456789").getVisualBounds();
        digitTop = (float) box.getMinY() / 1000f;
        digitBottom = (float) box.getMaxY() / 1000f;
    }

    static float widthEm(String number) {
        float w = 0;
        for (char c : number.toCharArray()) w += Character.isDigit(c) ? cell : GROUP_GAP;
        return w;
    }

    static float heightEm() {
        return TOP_MARGIN + (digitBottom - digitTop) + DEPTH + SHADOW_DROP + SHADOW_BLUR;
    }

    /** Text size for a box, the same rule as CountPainter.paint(). */
    static float countSize(String number, float boxW, float boxH) {
        float fit = Math.min(boxW * FILL / widthEm(number), boxH / heightEm());
        return Math.max(MIN_SIZE, Math.min(MAX_SIZE, fit));
    }

    /** Height of the picture of the number (the ImageView wraps it). */
    static float countHeight(float size, float boxH) {
        return Math.min(boxH, heightEm() * size);
    }

    /** Draws the picture of the number into a box boxW wide whose top is y; x is the box left. */
    static void count(Graphics2D g, String number, float size, float x, float y, float boxW) {
        Font font = countFont.deriveFont(size);
        float left = x + (boxW - widthEm(number) * size) / 2, baseline = y + (TOP_MARGIN - digitTop) * size;
        float depth = Math.max(1 / S, DEPTH * size);
        Path2D.Float face = new Path2D.Float();
        float cx = left;
        for (char c : number.toCharArray()) {
            if (!Character.isDigit(c)) { cx += GROUP_GAP * size; continue; }
            float dx = cx + (cell - advance[c - '0']) / 2 * size;
            face.append(font.createGlyphVector(g.getFontRenderContext(), String.valueOf(c)).getOutline(dx, baseline), false);
            cx += cell * size;
        }
        Graphics2D d = (Graphics2D) g.create();
        // soft shadow (approximated with a few translucent outlines)
        for (int i = 3; i >= 1; i--) {
            d.setColor(new Color(0x14, 0x00, 0x21, 0x24));
            d.setStroke(new BasicStroke(i * SHADOW_BLUR * size * 0.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            d.draw(AffineTransform.getTranslateInstance(0, depth + SHADOW_DROP * size).createTransformedShape(face));
        }
        Color[] c = COUNT_COLORS[state]; // face top, face bottom, lip, depth
        d.setColor(c[3]);
        for (float o = depth; o > 0; o -= 1 / S) d.fill(AffineTransform.getTranslateInstance(0, o).createTransformedShape(face));
        d.setColor(c[2]);
        d.fill(AffineTransform.getTranslateInstance(0, Math.max(1 / S, LIP * size)).createTransformedShape(face));
        d.setPaint(new GradientPaint(0, baseline + digitTop * size, c[0], 0, baseline + digitBottom * size, c[1]));
        d.fill(face);
        if (state == 2) {
            // the line through a switched-off number
            float middle = baseline + (digitTop + digitBottom) / 2 * size + depth / 2;
            float reach = (STRIKE_WIDTH + STRIKE_EDGE) * size / 2, slant = STRIKE_SLANT * size;
            float from = Math.max(x + reach, left - STRIKE_OVERHANG * size);
            float to = Math.min(x + boxW - reach, left + (widthEm(number) + STRIKE_OVERHANG) * size);
            java.awt.geom.Line2D.Float line = new java.awt.geom.Line2D.Float(from, middle + slant, to, middle - slant);
            d.setColor(PURPLE);
            d.setStroke(new BasicStroke((STRIKE_WIDTH + STRIKE_EDGE) * size, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            d.draw(line);
            d.setColor(PINK);
            d.setStroke(new BasicStroke(STRIKE_WIDTH * size, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            d.draw(line);
        }
        d.dispose();
    }

    // ---- text ----

    /** The longest label that fits (the shortest for widthDp 0): the rule of WidgetRenderer.label(). */
    static String label(String noun, float size, float widthDp) {
        FontMetrics fm = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).createGraphics()
                .getFontMetrics(textFont.deriveFont(size));
        String[] labels = state == 0 ? new String[] {noun + " since last tap", noun + " since tap", noun}
                : state == 1 ? new String[] {noun + " · paused", "paused"}
                : new String[] {"off · tap to start", "off"};
        for (String s : labels) {
            if (fm.stringWidth(s) <= widthDp * 0.9f) return s;
        }
        return labels[labels.length - 1];
    }

    static void text(Graphics2D g, String s, float size, Color color, float cx, float cy) {
        g.setFont(textFont.deriveFont(size));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(color);
        g.drawString(s, cx - fm.stringWidth(s) / 2f, cy + (fm.getAscent() - fm.getDescent()) / 2f);
    }

    static String noun(long count) {
        return count == 1 ? "death" : "deaths";
    }

    // ---- vector drawables ----

    /** scaleType fitCenter; mirrored = android:scaleX="-1". */
    static void draw(Graphics2D g, Vector v, float x, float y, float w, float h, boolean mirrored) {
        float k = Math.min(w / v.vw, h / v.vh);
        float left = x + (w - v.vw * k) / 2, top = y + (h - v.vh * k) / 2;
        if (mirrored) paint(g, v, left + v.vw * k, top, -k, k, null);
        else paint(g, v, left, top, k, k, null);
    }

    /** A square image rotated around its centre (android:rotation). */
    static void drawRotated(Graphics2D g0, Vector v, float x, float y, float size, float degrees) {
        Graphics2D g = (Graphics2D) g0.create();
        g.rotate(Math.toRadians(degrees), x + size / 2, y + size / 2);
        draw(g, v, x, y, size, size, false);
        g.dispose();
    }

    /** scaleType fitXY. */
    static void drawStretched(Graphics2D g, Vector v, float x, float y, float w, float h, Color tint) {
        paint(g, v, x, y, w / v.vw, h / v.vh, tint);
    }

    static void paint(Graphics2D g0, Vector v, float x, float y, float kx, float ky, Color tint) {
        Graphics2D g = (Graphics2D) g0.create();
        AffineTransform t = new AffineTransform();
        t.translate(x, y);
        t.scale(kx, ky);
        g.transform(t);
        for (VPath p : v.paths) {
            if (p.fill != null) {
                g.setColor(tint != null ? tint : p.fill);
                g.fill(p.shape);
            }
            if (p.stroke != null) {
                g.setColor(tint != null ? tint : p.stroke);
                g.setStroke(new BasicStroke(p.strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(p.shape);
            }
        }
        g.dispose();
    }

    static Vector load(File file) throws Exception {
        Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                .getDocumentElement();
        float vw = Float.parseFloat(root.getAttribute("android:viewportWidth"));
        float vh = Float.parseFloat(root.getAttribute("android:viewportHeight"));
        List<VPath> paths = new ArrayList<>();
        NodeList nodes = root.getElementsByTagName("path");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            Path2D shape = parse(e.getAttribute("android:pathData"));
            if ("evenOdd".equals(e.getAttribute("android:fillType"))) {
                shape.setWindingRule(Path2D.WIND_EVEN_ODD);
            }
            String sw = e.getAttribute("android:strokeWidth");
            paths.add(new VPath(shape, color(e.getAttribute("android:fillColor")),
                    color(e.getAttribute("android:strokeColor")),
                    sw.isEmpty() ? 1f : Float.parseFloat(sw)));
        }
        return new Vector(vw, vh, paths);
    }

    static Color color(String s) {
        if (s == null || s.isEmpty()) return null;
        long v = Long.parseLong(s.substring(1), 16);
        return s.length() == 9 ? new Color((int) v, true) : new Color((int) v);
    }

    /** Path data as written by tools/svg2vd.py: absolute M, L, C, Q and Z only. */
    static Path2D parse(String d) {
        Path2D.Float p = new Path2D.Float(Path2D.WIND_NON_ZERO);
        Matcher m = Pattern.compile("[MLCQZ]|[-+]?(?:\\d*\\.\\d+|\\d+\\.?)(?:[eE][-+]?\\d+)?").matcher(d);
        List<String> t = new ArrayList<>();
        while (m.find()) t.add(m.group());
        int i = 0;
        char cmd = 'M';
        while (i < t.size()) {
            if (Character.isLetter(t.get(i).charAt(0))) cmd = t.get(i++).charAt(0);
            switch (cmd) {
                case 'M' -> { p.moveTo(f(t, i), f(t, i + 1)); i += 2; cmd = 'L'; }
                case 'L' -> { p.lineTo(f(t, i), f(t, i + 1)); i += 2; }
                case 'C' -> { p.curveTo(f(t, i), f(t, i + 1), f(t, i + 2), f(t, i + 3), f(t, i + 4), f(t, i + 5)); i += 6; }
                case 'Q' -> { p.quadTo(f(t, i), f(t, i + 1), f(t, i + 2), f(t, i + 3)); i += 4; }
                case 'Z' -> p.closePath();
                default -> throw new IllegalArgumentException("unsupported path command " + cmd);
            }
        }
        return p;
    }

    static float f(List<String> t, int i) {
        return Float.parseFloat(t.get(i));
    }
}
