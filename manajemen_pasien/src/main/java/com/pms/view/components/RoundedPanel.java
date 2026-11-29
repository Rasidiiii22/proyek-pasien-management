package com.pms.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

/** Panel dengan sudut membulat, warna isi, dan garis tepi. */
public class RoundedPanel extends JPanel {

    private final int radius;
    private Color fill;
    private Color border;
    private float borderWidth;

    public RoundedPanel(int radius, Color fill, Color border) {
        this(radius, fill, border, 1f);
    }

    public RoundedPanel(int radius, Color fill, Color border, float borderWidth) {
        this.radius = radius;
        this.fill = fill;
        this.border = border;
        this.borderWidth = borderWidth;
        setOpaque(false);
    }

    /** Mengubah tampilan (misalnya saat dipilih atau saat fokus). */
    public void setStyle(Color fill, Color border, float borderWidth) {
        this.fill = fill;
        this.border = border;
        this.borderWidth = borderWidth;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float half = borderWidth / 2f;
        RoundRectangle2D shape = new RoundRectangle2D.Float(half, half,
                getWidth() - borderWidth, getHeight() - borderWidth, radius * 2f, radius * 2f);
        if (fill != null) {
            g2.setColor(fill);
            g2.fill(shape);
        }
        if (border != null && borderWidth > 0) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(borderWidth));
            g2.draw(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
