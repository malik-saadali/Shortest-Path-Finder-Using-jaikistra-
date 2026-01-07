import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class CityNavigatorVisual extends JFrame {
    GraphPanel graphPanel;
    JComboBox<String> sourceBox, destBox;
    JButton findButton, addCityButton, addEdgeButton, resetZoomButton;
    List<City> cities = new ArrayList<>();
    List<Edge> edges = new ArrayList<>();

    public CityNavigatorVisual() {
        setTitle("Route Navigator ");
        setSize(1080,1920 );
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initializeGraph();

        graphPanel = new GraphPanel(cities, edges);
        add(new JScrollPane(graphPanel), BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        sourceBox = new JComboBox<>(cities.stream().map(c -> c.name).toArray(String[]::new));
        destBox = new JComboBox<>(cities.stream().map(c -> c.name).toArray(String[]::new));

        findButton = new JButton("Find Route");
        addCityButton = new JButton("Add City");
        addEdgeButton = new JButton("Add Edge");
        resetZoomButton = new JButton("Reset Zoom");

        controlPanel.add(new JLabel("Source:"));
        controlPanel.add(sourceBox);
        controlPanel.add(new JLabel("Destination:"));
        controlPanel.add(destBox);
        controlPanel.add(findButton);
        controlPanel.add(addCityButton);
        controlPanel.add(addEdgeButton);
        controlPanel.add(resetZoomButton);

        add(controlPanel, BorderLayout.NORTH);

        findButton.addActionListener(e -> findAndAnimateRoute());
        addCityButton.addActionListener(e -> addCity());
        addEdgeButton.addActionListener(e -> addEdge());
        resetZoomButton.addActionListener(e -> {
            graphPanel.resetView();
            repaint();
        });

        setVisible(true);
    }

private void initializeGraph() {
    // South
    City karachi = new City("Karachi", 700, 1600);
    City hyderabad = new City("Hyderabad", 750, 1500);
    City gwadar = new City("Gwadar", 300, 1700);

    // South-Center
    City sukkur = new City("Sukkur", 700, 1300);
    City larkana = new City("Larkana", 650, 1350);
    City quetta = new City("Quetta", 400, 1200);
    City nawabshah = new City("Nawabshah", 730, 1400);
    City jacobabad = new City("Jacobabad", 630, 1280);
    City mirpurkhas = new City("Mirpur Khas", 780, 1550);

    // Center
    City multan = new City("Multan", 700, 1100);
    City bahawalpur = new City("Bahawalpur", 750, 1150);
    City faisalabad = new City("Faisalabad", 750, 950);
    City rahimyar = new City("Rahimyar Khan", 730, 1220);
    City deraGhazi = new City("Dera Ghazi Khan", 620, 1150);

    // North-Center
    City lahore = new City("Lahore", 800, 850);
    City sialkot = new City("Sialkot", 820, 800);
    City gujranwala = new City("Gujranwala", 790, 820);
    City jhelum = new City("Jhelum", 780, 780);
    City rawalpindi = new City("Rawalpindi", 770, 720);
    City islamabad = new City("Islamabad", 750, 700);

    // North
    City peshawar = new City("Peshawar", 700, 650);
    City mardan = new City("Mardan", 720, 630);
    City chitral = new City("Chitral", 670, 500);
    City bannu = new City("Bannu", 680, 720);

    Collections.addAll(cities, karachi, hyderabad, gwadar, sukkur, larkana, quetta, nawabshah,
            jacobabad, mirpurkhas, multan, bahawalpur, faisalabad, rahimyar, deraGhazi,
            lahore, sialkot, gujranwala, jhelum, rawalpindi, islamabad,
            peshawar, mardan, chitral, bannu);

    // Edges
    addEdgeInternal(karachi, hyderabad, 150);
    addEdgeInternal(karachi, gwadar, 600);
    addEdgeInternal(hyderabad, nawabshah, 120);
    addEdgeInternal(nawabshah, sukkur, 300);
    addEdgeInternal(sukkur, jacobabad, 80);
    addEdgeInternal(jacobabad, quetta, 450);
    addEdgeInternal(sukkur, larkana, 60);
    addEdgeInternal(larkana, quetta, 350);
    addEdgeInternal(sukkur, multan, 500);
    addEdgeInternal(multan, faisalabad, 200);
    addEdgeInternal(multan, lahore, 350);
    addEdgeInternal(multan, bahawalpur, 100);
    addEdgeInternal(bahawalpur, rahimyar, 200);
    addEdgeInternal(rahimyar, sukkur, 250);
    addEdgeInternal(multan, deraGhazi, 100);
    addEdgeInternal(lahore, faisalabad, 180);
    addEdgeInternal(lahore, gujranwala, 80);
    addEdgeInternal(lahore, sialkot, 120);
    addEdgeInternal(gujranwala, rawalpindi, 220);
    addEdgeInternal(rawalpindi, islamabad, 15);
    addEdgeInternal(islamabad, peshawar, 180);
    addEdgeInternal(peshawar, mardan, 50);
    addEdgeInternal(mardan, chitral, 300);
    addEdgeInternal(bannu, deraGhazi, 300);
    addEdgeInternal(bannu, peshawar, 150);
    addEdgeInternal(jhelum, rawalpindi, 100);
}






    private void addEdgeInternal(City from, City to, int distance) {
        edges.add(new Edge(from, to, distance));
        edges.add(new Edge(to, from, distance)); // Undirected
    }

    private void findAndAnimateRoute() {
        String srcName = (String) sourceBox.getSelectedItem();
        String destName = (String) destBox.getSelectedItem();

        if (srcName.equals(destName)) {
            JOptionPane.showMessageDialog(this, "Source and destination are the same.");
            return;
        }

        City src = cities.stream().filter(c -> c.name.equals(srcName)).findFirst().orElse(null);
        City dest = cities.stream().filter(c -> c.name.equals(destName)).findFirst().orElse(null);

        if (src == null || dest == null) {
            JOptionPane.showMessageDialog(this, "Invalid cities.");
            return;
        }

        List<City> path = Dijkstra.computePath(cities, edges, src, dest);
        if (path == null || path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No path found.");
            return;
        }

        graphPanel.animatePath(path);
    }

    private void addCity() {
        String name = JOptionPane.showInputDialog(this, "Enter city name:");
        if (name == null || name.trim().isEmpty()) return;

        int x = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter X coordinate:"));
        int y = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Y coordinate:"));

        City newCity = new City(name.trim(), x, y);
        cities.add(newCity);
        sourceBox.addItem(name.trim());
        destBox.addItem(name.trim());
        graphPanel.repaint();
    }

    private void addEdge() {
        String fromName = JOptionPane.showInputDialog(this, "Enter FROM city name:");
        String toName = JOptionPane.showInputDialog(this, "Enter TO city name:");
        int dist = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter distance:"));

        City from = cities.stream().filter(c -> c.name.equals(fromName)).findFirst().orElse(null);
        City to = cities.stream().filter(c -> c.name.equals(toName)).findFirst().orElse(null);

        if (from == null || to == null) {
            JOptionPane.showMessageDialog(this, "Invalid city names.");
            return;
        }

        addEdgeInternal(from, to, dist);
        graphPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CityNavigatorVisual::new);
    }
}
