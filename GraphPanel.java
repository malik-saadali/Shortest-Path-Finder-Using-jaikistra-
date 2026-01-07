import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.Timer;

public class GraphPanel extends JPanel {
    List<City> cities;
    List<Edge> edges;
    List<City> currentPath = new ArrayList<>();
    int currentStep = 0;
    Timer animationTimer;

    double zoomFactor = 1.0;
    double offsetX = 0, offsetY = 0;
    Point lastDragPoint = null;

    Image cityIcon = new ImageIcon("city.jpg").getImage();

    public GraphPanel(List<City> cities, List<Edge> edges) {
        this.cities = cities;
        this.edges = edges;

        setBackground(Color.WHITE);

        addMouseWheelListener(e -> {
            if (e.getPreciseWheelRotation() < 0)
                zoomFactor *= 1.1;
            else
                zoomFactor /= 1.1;
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                lastDragPoint = e.getPoint();
            }
            public void mouseReleased(MouseEvent e) {
                lastDragPoint = null;
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (lastDragPoint != null) {
                    offsetX += e.getX() - lastDragPoint.x;
                    offsetY += e.getY() - lastDragPoint.y;
                    lastDragPoint = e.getPoint();
                    repaint();
                }
            }

            public void mouseMoved(MouseEvent e) {
                for (Edge edge : edges) {
                    int mx = (int) ((e.getX() - offsetX) / zoomFactor);
                    int my = (int) ((e.getY() - offsetY) / zoomFactor);
                    int midX = (edge.from.x + edge.to.x) / 2;
                    int midY = (edge.from.y + edge.to.y) / 2;
                    if (Math.abs(mx - midX) < 10 && Math.abs(my - midY) < 10) {
                        setToolTipText(edge.from.name + " → " + edge.to.name + " (" + edge.distance + " km)");
                        return;
                    }
                }
                setToolTipText(null);
            }
        });
    }

    public void resetView() {
        zoomFactor = 1.0;
        offsetX = 0;
        offsetY = 0;
        repaint();
    }

    public void animatePath(List<City> path) {
        if (animationTimer != null && animationTimer.isRunning())
            animationTimer.stop();

        currentPath.clear();
        currentStep = 0;

        animationTimer = new Timer(500, e -> {
            if (currentStep < path.size()) {
                currentPath.add(path.get(currentStep));
                currentStep++;
                repaint();
            } else {
                ((Timer) e.getSource()).stop();
                StringBuilder sb = new StringBuilder();
                int totalDistance = 0;
                for (int i = 0; i < path.size(); i++) {
                    sb.append(path.get(i).name);
                    if (i < path.size() - 1) {
                        sb.append(" → ");
                        for (Edge edge : edges) {
                            if (edge.from.equals(path.get(i)) && edge.to.equals(path.get(i + 1))) {
                                totalDistance += edge.distance;
                                break;
                            }
                        }
                    }
                }
                JOptionPane.showMessageDialog(this,
                        "Traversal Complete!\nPath: " + sb + "\nTotal Distance: " + totalDistance + " km");
            }
        });
        animationTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.translate(offsetX, offsetY);
        g2.scale(zoomFactor, zoomFactor);

        g2.setStroke(new BasicStroke(3));

        g2.setColor(Color.BLACK);
        for (Edge e : edges) {
            g2.drawLine(e.from.x, e.from.y, e.to.x, e.to.y);
            int midX = (e.from.x + e.to.x) / 2;
            int midY = (e.from.y + e.to.y) / 2;
            g2.setColor(Color.BLACK);
            g2.drawString(e.distance + " km", midX, midY);
            g2.setColor(Color.BLACK);
        }

        if (!currentPath.isEmpty()) {
            g2.setColor(Color.CYAN);
            for (int i = 0; i < currentPath.size() - 1; i++) {
                City c1 = currentPath.get(i);
                City c2 = currentPath.get(i + 1);
                g2.drawLine(c1.x, c1.y, c2.x, c2.y);
            }
        }

        for (City c : cities) {
            g2.drawImage(cityIcon, c.x - 16, c.y - 16, 32, 32, null);
            g2.setColor(Color.BLACK);
            g2.drawString(c.name, c.x - 20, c.y - 20);
        }
    }
}
