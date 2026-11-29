package com.pms.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Icon;

/**
 * Ikon sederhana yang digambar dengan Java2D, jadi tidak perlu file gambar.
 * Pemakaian: label.setIcon(Icons.icon(Icons.Kind.USER, 18, Theme.TEXT_MUTED));
 */
public final class Icons {

    public enum Kind {
        LOGO, USER, LOCK, EYE, EYE_OFF, SHIELD_CHECK, STETHOSCOPE, ARROW_RIGHT,
        GRID, USERS, CLIPBOARD, CALENDAR, CLOCK, LOGOUT
    }

    private Icons() {
    }

    public static Icon icon(final Kind kind, final int size, final Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                draw((Graphics2D) g, kind, x, y, size, color);
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /** Semua ikon digambar pada kanvas 24 x 24 lalu diskalakan ke ukuran yang diminta. */
    public static void draw(Graphics2D g2, Kind kind, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        double s = size / 24.0;
        g.scale(s, s);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (kind) {
            case LOGO:
                drawLogo(g);
                break;
            case USER:
                g.draw(new Ellipse2D.Double(8, 3, 8, 8));
                g.draw(userBody(4.5, 21));
                break;
            case LOCK:
                g.draw(new RoundRectangle2D.Double(4, 11, 16, 10, 4, 4));
                Path2D shackle = new Path2D.Double();
                shackle.moveTo(8, 11);
                shackle.lineTo(8, 7);
                shackle.curveTo(8, 4.8, 9.8, 3, 12, 3);
                shackle.curveTo(14.2, 3, 16, 4.8, 16, 7);
                shackle.lineTo(16, 11);
                g.draw(shackle);
                break;
            case EYE:
                g.draw(eyeShape());
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
                break;
            case EYE_OFF:
                g.draw(eyeShape());
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
                g.draw(new Line2D.Double(4, 4, 20, 20));
                break;
            case SHIELD_CHECK:
                Path2D shield = new Path2D.Double();
                shield.moveTo(12, 2.5);
                shield.lineTo(20, 5.5);
                shield.lineTo(20, 12);
                shield.curveTo(20, 16.5, 16.5, 20, 12, 21.5);
                shield.curveTo(7.5, 20, 4, 16.5, 4, 12);
                shield.lineTo(4, 5.5);
                shield.closePath();
                g.draw(shield);
                Path2D check = new Path2D.Double();
                check.moveTo(8.5, 12);
                check.lineTo(11, 14.5);
                check.lineTo(15.5, 9.5);
                g.draw(check);
                break;
            case STETHOSCOPE:
                Path2D u = new Path2D.Double();
                u.moveTo(5, 3);
                u.lineTo(5, 9);
                u.curveTo(5, 11.2, 6.8, 13, 9, 13);
                u.curveTo(11.2, 13, 13, 11.2, 13, 9);
                u.lineTo(13, 3);
                g.draw(u);
                g.draw(new Line2D.Double(3.5, 3, 6.5, 3));
                g.draw(new Line2D.Double(11.5, 3, 14.5, 3));
                Path2D tube = new Path2D.Double();
                tube.moveTo(9, 13);
                tube.lineTo(9, 15);
                tube.curveTo(9, 18.3, 11.4, 20.5, 14.5, 20.5);
                tube.curveTo(17.6, 20.5, 20, 18.3, 20, 15);
                tube.lineTo(20, 14);
                g.draw(tube);
                g.draw(new Ellipse2D.Double(18, 11, 4, 4));
                break;
            case ARROW_RIGHT:
                g.draw(new Line2D.Double(5, 12, 19, 12));
                Path2D head = new Path2D.Double();
                head.moveTo(13, 6);
                head.lineTo(19, 12);
                head.lineTo(13, 18);
                g.draw(head);
                break;
            case GRID:
                g.draw(new RoundRectangle2D.Double(3.5, 3.5, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(13.5, 3.5, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(13.5, 13.5, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(3.5, 13.5, 7, 7, 2, 2));
                break;
            case USERS:
                g.draw(new Ellipse2D.Double(5.5, 3.5, 7, 7));
                g.draw(userBody(2.5, 21));
                Path2D head2 = new Path2D.Double();
                head2.moveTo(16, 4);
                head2.curveTo(18, 4.4, 19.2, 5.8, 19.2, 7.4);
                head2.curveTo(19.2, 9, 18, 10.4, 16, 10.8);
                g.draw(head2);
                Path2D body2 = new Path2D.Double();
                body2.moveTo(17.5, 14.6);
                body2.curveTo(20.2, 15.1, 21.5, 17, 21.5, 19);
                body2.lineTo(21.5, 21);
                g.draw(body2);
                break;
            case CLIPBOARD:
                g.draw(new RoundRectangle2D.Double(4.5, 4, 15, 17.5, 3, 3));
                g.draw(new RoundRectangle2D.Double(8.5, 2, 7, 4, 2, 2));
                g.draw(new Line2D.Double(12, 10, 12, 16));
                g.draw(new Line2D.Double(9, 13, 15, 13));
                break;
            case CALENDAR:
                g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 3.5, 3.5));
                g.draw(new Line2D.Double(3.5, 10, 20.5, 10));
                g.draw(new Line2D.Double(8, 3, 8, 7));
                g.draw(new Line2D.Double(16, 3, 16, 7));
                break;
            case CLOCK:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                Path2D hands = new Path2D.Double();
                hands.moveTo(12, 7.5);
                hands.lineTo(12, 12);
                hands.lineTo(15.5, 14);
                g.draw(hands);
                break;
            case LOGOUT:
                Path2D door = new Path2D.Double();
                door.moveTo(9, 21);
                door.lineTo(5, 21);
                door.curveTo(3.9, 21, 3, 20.1, 3, 19);
                door.lineTo(3, 5);
                door.curveTo(3, 3.9, 3.9, 3, 5, 3);
                door.lineTo(9, 3);
                g.draw(door);
                Path2D arrow = new Path2D.Double();
                arrow.moveTo(16, 17);
                arrow.lineTo(21, 12);
                arrow.lineTo(16, 7);
                g.draw(arrow);
                g.draw(new Line2D.Double(21, 12, 9, 12));
                break;
            default:
                break;
        }
        g.dispose();
    }

    private static Path2D userBody(double left, double bottom) {
        double right = left + 15;
        Path2D p = new Path2D.Double();
        p.moveTo(left, bottom);
        p.lineTo(left, bottom - 2);
        p.curveTo(left, bottom - 4.2, left + 1.8, bottom - 6, left + 4, bottom - 6);
        p.lineTo(right - 4, bottom - 6);
        p.curveTo(right - 1.8, bottom - 6, right, bottom - 4.2, right, bottom - 2);
        p.lineTo(right, bottom);
        return p;
    }

    private static Path2D eyeShape() {
        Path2D p = new Path2D.Double();
        p.moveTo(2, 12);
        p.curveTo(5, 6.8, 8.5, 5, 12, 5);
        p.curveTo(15.5, 5, 19, 6.8, 22, 12);
        p.curveTo(19, 17.2, 15.5, 19, 12, 19);
        p.curveTo(8.5, 19, 5, 17.2, 2, 12);
        p.closePath();
        return p;
    }

    private static void drawLogo(Graphics2D g) {
        Path2D cross = new Path2D.Double();
        cross.moveTo(9, 2);
        cross.lineTo(15, 2);
        cross.lineTo(15, 9);
        cross.lineTo(22, 9);
        cross.lineTo(22, 15);
        cross.lineTo(15, 15);
        cross.lineTo(15, 22);
        cross.lineTo(9, 22);
        cross.lineTo(9, 15);
        cross.lineTo(2, 15);
        cross.lineTo(2, 9);
        cross.lineTo(9, 9);
        cross.closePath();
        g.fill(cross);
        g.draw(cross);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D pulse = new Path2D.Double();
        pulse.moveTo(4.5, 12);
        pulse.lineTo(9, 12);
        pulse.lineTo(10.8, 9.2);
        pulse.lineTo(13.2, 14.8);
        pulse.lineTo(15, 12);
        pulse.lineTo(19.5, 12);
        g.draw(pulse);
    }
}
