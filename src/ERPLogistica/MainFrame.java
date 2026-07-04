package ERPLogistica;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * MainFrame — Ventana principal del sistema logístico Tambo+
 * Estructura: Sidebar fijo (izquierda) + CardLayout (centro)
 */
public class MainFrame extends JFrame {

    private static final Color COLOR_SIDEBAR_BG   = new Color(26, 10, 74);
    private static final Color COLOR_AMARILLO      = new Color(245, 197, 24);
    private static final Color COLOR_MORADO        = new Color(83, 64, 200);
    private static final Color COLOR_TEXTO_SIDEBAR = new Color(255, 255, 255, 165);
    private static final Color COLOR_BG_MAIN       = new Color(245, 245, 243);
    private static final Color COLOR_TOPBAR        = Color.WHITE;
    private static final Color COLOR_BORDER        = new Color(220, 220, 215);

    private CardLayout cardLayout;
    private JPanel     panelCentral;

    private JButton btnDashboard;
    private JButton btnInventario;
    private JButton btnPicking;
    private JButton btnDespacho;
    private JButton btnActivo;

    private DashboardPanel  dashboardPanel;
    private InventarioPanel inventarioPanel;
    private PickingPanel    pickingPanel;
    private DespachoPanel   despachoPanel;

    public static final String CARD_DASHBOARD  = "DASHBOARD";
    public static final String CARD_INVENTARIO = "INVENTARIO";
    public static final String CARD_PICKING    = "PICKING";
    public static final String CARD_DESPACHO   = "DESPACHO";

    public MainFrame() {
        initComponents();
        initPanels();
        configurarVentana();
    }

    private void initComponents() {
        setTitle("Tambo+ — Sistema Logístico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 660);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(construirSidebar(), BorderLayout.WEST);

        JPanel panelDerecho = new JPanel(new BorderLayout());
        panelDerecho.setBackground(COLOR_BG_MAIN);
        panelDerecho.add(construirTopbar(), BorderLayout.NORTH);

        cardLayout   = new CardLayout();
        panelCentral = new JPanel(cardLayout);
        panelCentral.setBackground(COLOR_BG_MAIN);
        panelDerecho.add(panelCentral, BorderLayout.CENTER);

        add(panelDerecho, BorderLayout.CENTER);
    }

    private JPanel construirSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(185, 0));
        sidebar.setBackground(COLOR_SIDEBAR_BG);
        sidebar.setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(COLOR_SIDEBAR_BG);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 25)),
            new EmptyBorder(18, 14, 14, 14)
        ));

        JLabel lblLogo = new JLabel("Tambo");
        lblLogo.setForeground(COLOR_AMARILLO);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRol = new JLabel("<html>Operario Almacén<br>Estación 04</html>");
        lblRol.setForeground(new Color(255, 255, 255, 128));
        lblRol.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRol.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblRol.setBorder(new EmptyBorder(4, 0, 0, 0));

        header.add(lblLogo);
        header.add(lblRol);

        JPanel nav = new JPanel();
        nav.setBackground(COLOR_SIDEBAR_BG);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(10, 0, 10, 0));

        btnDashboard  = crearNavBtn("  Dashboard",  "DASHBOARD",  "/recursos/imagenes/boton_dashboard.png");
        btnInventario = crearNavBtn("  Inventario", "INVENTARIO", "/recursos/imagenes/boton_inventario.png");
        btnPicking    = crearNavBtn("  Picking",    "PICKING",    "/recursos/imagenes/boton_picking.png");
        btnDespacho   = crearNavBtn("  Despacho",   "DESPACHO",   "/recursos/imagenes/boton_despacho.png");

        nav.add(btnDashboard);
        nav.add(btnInventario);
        nav.add(btnPicking);
        nav.add(btnDespacho);
        nav.add(Box.createVerticalGlue());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        footer.setBackground(COLOR_SIDEBAR_BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 25)));
        JLabel lblAjustes = new JLabel("⚙  Ajustes");
        lblAjustes.setForeground(new Color(255, 255, 255, 128));
        lblAjustes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.add(lblAjustes);

        sidebar.add(header, BorderLayout.NORTH);
        sidebar.add(nav,    BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);

        activarBoton(btnDashboard);
        btnActivo = btnDashboard;

        return sidebar;
    }

    private JButton crearNavBtn(String texto, String card, String rutaIcono) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(COLOR_TEXTO_SIDEBAR);
        btn.setBackground(COLOR_SIDEBAR_BG);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));

        try {
            java.net.URL url = getClass().getResource(rutaIcono);
            if (url != null) {
                Image img = new ImageIcon(url).getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
                btn.setIcon(new ImageIcon(img));
            }
        } catch (Exception e) {
            System.out.println("Icono no encontrado: " + rutaIcono);
        }

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btn != btnActivo) {
                    btn.setBackground(new Color(50, 30, 100));
                    btn.setForeground(Color.WHITE);
                }
            }
            @Override public void mouseExited(MouseEvent e) {
                if (btn != btnActivo) {
                    btn.setBackground(COLOR_SIDEBAR_BG);
                    btn.setForeground(COLOR_TEXTO_SIDEBAR);
                }
            }
        });

        btn.addActionListener(e -> {
            activarBoton(btn);
            btnActivo = btn;
            cardLayout.show(panelCentral, card);
        });

        return btn;
    }

    private void activarBoton(JButton btn) {
        if (btnActivo != null) {
            btnActivo.setBackground(COLOR_SIDEBAR_BG);
            btnActivo.setForeground(COLOR_TEXTO_SIDEBAR);
            btnActivo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }
        btn.setBackground(COLOR_AMARILLO);
        btn.setForeground(COLOR_SIDEBAR_BG);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private JPanel construirTopbar() {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(COLOR_TOPBAR);
        topbar.setPreferredSize(new Dimension(0, 52));
        topbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
            new EmptyBorder(0, 20, 0, 20)
        ));

        JLabel lblTitulo = new JLabel("Almacen Tambo — Sistema Logístico");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitulo.setForeground(new Color(30, 20, 60));

        JTextField txtBuscar = new JTextField("  Buscar...");
        txtBuscar.setPreferredSize(new Dimension(200, 30));
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBuscar.setForeground(Color.GRAY);
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER),
            new EmptyBorder(0, 6, 0, 6)
        ));

        topbar.add(lblTitulo, BorderLayout.WEST);
        topbar.add(txtBuscar, BorderLayout.EAST);
        return topbar;
    }

    private void initPanels() {
        dashboardPanel  = new DashboardPanel();
        inventarioPanel = new InventarioPanel();
        pickingPanel    = new PickingPanel();
        despachoPanel   = new DespachoPanel();

        panelCentral.add(dashboardPanel,  CARD_DASHBOARD);
        panelCentral.add(inventarioPanel, CARD_INVENTARIO);
        panelCentral.add(pickingPanel,    CARD_PICKING);
        panelCentral.add(despachoPanel,   CARD_DESPACHO);

        cardLayout.show(panelCentral, CARD_DASHBOARD);
    }

    private void configurarVentana() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}