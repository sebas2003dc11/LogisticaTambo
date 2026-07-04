package ERPLogistica;

import ERPLogistica.dao.DespachoDAO;
import ERPLogistica.modelo.Bahia;
import ERPLogistica.modelo.Despacho;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class DespachoPanel extends JPanel {

    private static final Color COLOR_BG = new Color(245, 245, 243);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(220, 220, 215);
    private static final Color COLOR_MORADO = new Color(83, 64, 200);
    private static final Color COLOR_AMARILLO = new Color(245, 197, 24);
    private static final Color COLOR_SIDEBAR_BG = new Color(26, 10, 74);
    private static final Color COLOR_ROJO_TEXT = new Color(163, 45, 45);
    private static final Color COLOR_VERDE = new Color(59, 109, 17);
    private static final Color COLOR_TEXTO_MUT = new Color(140, 135, 125);
    private static final Color COLOR_HEADER_TBL = new Color(250, 250, 248);

    private final DespachoDAO despachoDAO = new DespachoDAO();
    private List<Despacho> despachosActuales;
    private List<Bahia> bahiasActuales;
    private int diaOffset = 0;

    private JLabel lblRutaBanner, lblDetalleBanner;
    private JButton btnDespacharBanner;
    private Despacho proximoDespacho;

    private JTable tablaDespacho;
    private DefaultTableModel modeloTabla;
    private JButton btnTabHoy, btnTabManana;

    private JPanel panelBahiasContainer; // se reconstruye al refrescar
    private JPanel panelDetalleContainer;
    private Bahia bahiaSeleccionada;

    public DespachoPanel() {
        initComponents();
        refrescarTodo();
    }

    private void initComponents() {
        setBackground(COLOR_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);

        contenido.add(construirBannerDespacho());
        contenido.add(Box.createVerticalStrut(14));

        JPanel layoutInferior = new JPanel(new GridBagLayout());
        layoutInferior.setOpaque(false);

        GridBagConstraints gbcIzq = new GridBagConstraints();
        gbcIzq.gridx = 0;
        gbcIzq.gridy = 0;
        gbcIzq.weightx = 1;
        gbcIzq.weighty = 1;
        gbcIzq.fill = GridBagConstraints.BOTH;
        gbcIzq.insets = new Insets(0, 0, 0, 14);

        GridBagConstraints gbcDer = new GridBagConstraints();
        gbcDer.gridx = 1;
        gbcDer.gridy = 0;
        gbcDer.weightx = 0;
        gbcDer.weighty = 1;
        gbcDer.fill = GridBagConstraints.BOTH;

        layoutInferior.add(construirCronograma(), gbcIzq);
        layoutInferior.add(construirPanelBahias(), gbcDer);

        contenido.add(layoutInferior);
        add(contenido, BorderLayout.CENTER);
    }

    private void refrescarTodo() {
        cargarBanner();
        cargarCronograma();
        cargarBahias();
    }

    private void cargarBanner() {
        proximoDespacho = despachoDAO.obtenerProximoDespacho();
        if (proximoDespacho == null) {
            lblRutaBanner.setText("Sin despachos programados para hoy");
            lblDetalleBanner.setText("");
            btnDespacharBanner.setEnabled(false);
        } else {
            lblRutaBanner.setText(proximoDespacho.getHubDestino() + " — Ruta " + proximoDespacho.getIdRuta());
            lblDetalleBanner.setText("🕐 " + proximoDespacho.getHoraSalida()
                    + "   📦 " + proximoDespacho.getPedidosTotales() + " Pedidos");
            btnDespacharBanner.setEnabled(true);
        }
    }

    private JPanel construirBannerDespacho() {
        JPanel banner = new JPanel(new BorderLayout(14, 0));
        banner.setBackground(COLOR_SIDEBAR_BG);
        banner.setBorder(new EmptyBorder(14, 16, 14, 16));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        JLabel lblIcono = new JLabel("⚡");
        lblIcono.setOpaque(true);
        lblIcono.setBackground(COLOR_AMARILLO);
        lblIcono.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        lblIcono.setHorizontalAlignment(SwingConstants.CENTER);
        lblIcono.setPreferredSize(new Dimension(48, 48));
        lblIcono.setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel lblSubtitulo = new JLabel("Siguiente despacho programado");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblSubtitulo.setForeground(new Color(255, 255, 255, 128));
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblRutaBanner = new JLabel("Cargando...");
        lblRutaBanner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRutaBanner.setForeground(Color.WHITE);
        lblRutaBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblRutaBanner.setBorder(new EmptyBorder(2, 0, 2, 0));

        lblDetalleBanner = new JLabel(" ");
        lblDetalleBanner.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDetalleBanner.setForeground(new Color(255, 255, 255, 160));
        lblDetalleBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(lblSubtitulo);
        info.add(lblRutaBanner);
        info.add(lblDetalleBanner);

        btnDespacharBanner = new JButton("🚚  Despachar ahora");
        btnDespacharBanner.setBackground(COLOR_AMARILLO);
        btnDespacharBanner.setForeground(COLOR_SIDEBAR_BG);
        btnDespacharBanner.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDespacharBanner.setBorderPainted(false);
        btnDespacharBanner.setFocusPainted(false);
        btnDespacharBanner.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDespacharBanner.setBorder(new EmptyBorder(10, 14, 10, 14));
        btnDespacharBanner.addActionListener(e -> despacharAhora(proximoDespacho));

        banner.add(lblIcono, BorderLayout.WEST);
        banner.add(info, BorderLayout.CENTER);
        banner.add(btnDespacharBanner, BorderLayout.EAST);

        return banner;
    }

    private void despacharAhora(Despacho d) {
        if (d == null) {
            return;
        }
        int op = JOptionPane.showConfirmDialog(this,
                "¿Confirmas el despacho de la ruta " + d.getIdRuta() + " (" + d.getHubDestino() + ")?",
                "Despachar ahora", JOptionPane.YES_NO_OPTION);

        if (op == JOptionPane.YES_OPTION) {
            boolean ok = despachoDAO.despacharAhora(d.getIdDespacho());
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Ruta " + d.getIdRuta() + " despachada. Bahía liberada.",
                        "Despacho iniciado", JOptionPane.INFORMATION_MESSAGE);
                refrescarTodo();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo despachar la ruta.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel construirCronograma() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel lblTitulo = new JLabel("Cronograma de salidas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setForeground(new Color(20, 15, 50));

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        tabs.setOpaque(false);
        btnTabHoy = construirTab("Hoy", true);
        btnTabManana = construirTab("Mañana", false);
        btnTabHoy.addActionListener(e -> {
            diaOffset = 0;
            activarTab(btnTabHoy, btnTabManana);
            cargarCronograma();
        });
        btnTabManana.addActionListener(e -> {
            diaOffset = 1;
            activarTab(btnTabManana, btnTabHoy);
            cargarCronograma();
        });
        tabs.add(btnTabHoy);
        tabs.add(btnTabManana);

        encabezado.add(lblTitulo, BorderLayout.WEST);
        encabezado.add(tabs, BorderLayout.EAST);

        String[] columnas = {"Hora salida", "Hub destino", "ID Ruta", "Progreso de carga", "Acción"};
        modeloTabla = new DefaultTableModel(new Object[0][5], columnas) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 4;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 3 ? Integer.class : Object.class;
            }
        };

        tablaDespacho = new JTable(modeloTabla);
        tablaDespacho.setRowHeight(46);
        tablaDespacho.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaDespacho.setShowVerticalLines(false);
        tablaDespacho.setShowHorizontalLines(true);
        tablaDespacho.setGridColor(COLOR_BORDER);
        tablaDespacho.setBackground(COLOR_CARD);
        tablaDespacho.setSelectionBackground(new Color(245, 240, 255));
        tablaDespacho.setFocusable(false);
        tablaDespacho.getTableHeader().setReorderingAllowed(false);

        JTableHeader tHeader = tablaDespacho.getTableHeader();
        tHeader.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tHeader.setForeground(COLOR_TEXTO_MUT);
        tHeader.setBackground(COLOR_HEADER_TBL);
        tHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));
        tHeader.setPreferredSize(new Dimension(0, 34));

        tablaDespacho.getColumnModel().getColumn(0).setPreferredWidth(70);
        tablaDespacho.getColumnModel().getColumn(1).setPreferredWidth(160);
        tablaDespacho.getColumnModel().getColumn(2).setPreferredWidth(70);
        tablaDespacho.getColumnModel().getColumn(3).setPreferredWidth(160);
        tablaDespacho.getColumnModel().getColumn(4).setPreferredWidth(90);

        tablaDespacho.getColumnModel().getColumn(0).setCellRenderer(new HoraRenderer());
        tablaDespacho.getColumnModel().getColumn(2).setCellRenderer(new RutaIdRenderer());
        tablaDespacho.getColumnModel().getColumn(3).setCellRenderer(new ProgBarRenderer());
        tablaDespacho.getColumnModel().getColumn(4).setCellRenderer(new GestionarRenderer());
        tablaDespacho.getColumnModel().getColumn(4).setCellEditor(new GestionarEditor(new JCheckBox(), this));

        JPanel tablaWrapper = new JPanel(new BorderLayout());
        tablaWrapper.setBackground(COLOR_CARD);
        tablaWrapper.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        tablaWrapper.add(tablaDespacho.getTableHeader(), BorderLayout.NORTH);
        tablaWrapper.add(tablaDespacho, BorderLayout.CENTER);

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(tablaWrapper, BorderLayout.CENTER);

        return panel;
    }

    private void activarTab(JButton activo, JButton inactivo) {
        activo.setBackground(COLOR_MORADO);
        activo.setForeground(Color.WHITE);
        activo.setBorder(BorderFactory.createLineBorder(COLOR_MORADO));

        inactivo.setBackground(COLOR_CARD);
        inactivo.setForeground(new Color(80, 75, 90));
        inactivo.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
    }

    private void cargarCronograma() {
        despachosActuales = despachoDAO.listarCronograma(diaOffset);
        modeloTabla.setRowCount(0);
        for (Despacho d : despachosActuales) {
            modeloTabla.addRow(new Object[]{
                d.getHoraSalida(), d.getHubDestino(), d.getIdRuta(), d.getProgresoCarga(), ""
            });
        }
    }

    void manejarGestionar(int fila) {
        if (despachosActuales == null || fila < 0 || fila >= despachosActuales.size()) {
            return;
        }
        Despacho d = despachosActuales.get(fila);

        Object[] opciones = {"Despachar ahora", "Cerrar"};
        int seleccion = JOptionPane.showOptionDialog(this,
                "Ruta: " + d.getIdRuta() + "\n"
                + "Hub destino: " + d.getHubDestino() + "\n"
                + "Hora de salida: " + d.getHoraSalida() + "\n"
                + "Pedidos totales: " + d.getPedidosTotales() + "\n"
                + "Progreso de carga: " + d.getProgresoCarga() + "%\n"
                + "Estado: " + d.getEstado(),
                "Gestionar despacho", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, opciones, opciones[1]);

        if (seleccion == 0) { // "Despachar ahora"
            despacharAhora(d);
        }
    }

    private JPanel construirPanelBahias() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(260, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel lblTitulo = new JLabel("Estado de bahías");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setForeground(new Color(20, 15, 50));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTitulo.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                new EmptyBorder(14, 14, 14, 14)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        panelBahiasContainer = new JPanel();
        panelBahiasContainer.setLayout(new BoxLayout(panelBahiasContainer, BoxLayout.Y_AXIS));
        panelBahiasContainer.setOpaque(false);
        panelBahiasContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelDetalleContainer = new JPanel();
        panelDetalleContainer.setLayout(new BoxLayout(panelDetalleContainer, BoxLayout.Y_AXIS));
        panelDetalleContainer.setOpaque(false);
        panelDetalleContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(panelBahiasContainer);
        card.add(Box.createVerticalStrut(12));
        card.add(panelDetalleContainer);

        panel.add(lblTitulo);
        panel.add(card);

        return panel;
    }

    private void cargarBahias() {
        bahiasActuales = despachoDAO.listarBahias();
        panelBahiasContainer.removeAll();

        for (int i = 0; i < bahiasActuales.size(); i++) {
            Bahia b = bahiasActuales.get(i);
            panelBahiasContainer.add(construirFilaBahia(b));
            if (i < bahiasActuales.size() - 1) {
                panelBahiasContainer.add(construirSeparadorBahia());
            }
        }

        panelBahiasContainer.revalidate();
        panelBahiasContainer.repaint();

        bahiaSeleccionada = bahiasActuales.stream()
                .filter(Bahia::isOcupado).findFirst()
                .orElse(bahiasActuales.isEmpty() ? null : bahiasActuales.get(0));
        mostrarDetalleBahia(bahiaSeleccionada);
    }

    private JPanel construirFilaBahia(Bahia b) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        fila.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        boolean ocupado = b.isOcupado();
        String dot = ocupado ? "🔴" : "🟢";
        JLabel lblNombre = new JLabel(dot + "  Bahía " + b.getNumero() + " (" + b.getEstado() + ")");
        lblNombre.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNombre.setForeground(new Color(30, 20, 60));

        JLabel lblRuta = new JLabel(ocupado && b.getIdRutaAsignada() != null ? b.getIdRutaAsignada() : "+");
        lblRuta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRuta.setForeground(ocupado ? COLOR_MORADO : COLOR_TEXTO_MUT);

        fila.add(lblNombre, BorderLayout.WEST);
        fila.add(lblRuta, BorderLayout.EAST);

        MouseAdapter clickListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (ocupado) {
                    bahiaSeleccionada = b;
                    mostrarDetalleBahia(b);
                } else {
                    ofrecerAsignarBahia(b);
                }
            }
        };
        fila.addMouseListener(clickListener);
        lblNombre.addMouseListener(clickListener);
        lblRuta.addMouseListener(clickListener);

        return fila;
    }

    private void ofrecerAsignarBahia(Bahia bahiaLibre) {
        if (despachosActuales == null || despachosActuales.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No hay despachos disponibles para asignar a esta bahía.",
                    "Sin despachos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] opciones = despachosActuales.stream()
                .map(d -> d.getIdRuta() + " - " + d.getHubDestino() + " (" + d.getHoraSalida() + ")")
                .toArray(String[]::new);

        String seleccion = (String) JOptionPane.showInputDialog(this,
                "Selecciona la ruta a asignar a la Bahía " + bahiaLibre.getNumero() + ":",
                "Asignar bahía", JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);

        if (seleccion != null) {
            int idx = java.util.Arrays.asList(opciones).indexOf(seleccion);
            Despacho d = despachosActuales.get(idx);
            String proximaSalida = d.getHoraSalida() + " (" + d.getIdRuta() + ")";

            boolean ok = despachoDAO.asignarBahia(bahiaLibre.getIdBahia(), d.getIdDespacho(), 1, proximaSalida);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Bahía " + bahiaLibre.getNumero() + " asignada a " + d.getIdRuta() + ".",
                        "Bahía asignada", JOptionPane.INFORMATION_MESSAGE);
                cargarBahias();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo asignar la bahía.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JSeparator construirSeparadorBahia() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(COLOR_BORDER);
        return sep;
    }

    private void mostrarDetalleBahia(Bahia b) {
        panelDetalleContainer.removeAll();

        JPanel detalle = new JPanel();
        detalle.setLayout(new BoxLayout(detalle, BoxLayout.Y_AXIS));
        detalle.setBackground(new Color(248, 247, 245));
        detalle.setBorder(new EmptyBorder(10, 10, 10, 10));
        detalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        detalle.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel lblTitulo = new JLabel("<html>Detalle — bahía seleccionada</html>");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitulo.setForeground(COLOR_TEXTO_MUT);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTitulo.setBorder(new EmptyBorder(0, 0, 8, 0));
        detalle.add(lblTitulo);

        if (b == null) {
            JLabel lblVacio = new JLabel("Sin bahía seleccionada");
            lblVacio.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblVacio.setForeground(COLOR_TEXTO_MUT);
            detalle.add(lblVacio);
        } else {
            boolean ocupado = b.isOcupado();
            detalle.add(construirFilaDetalle("Bahía:", b.getNumero()));
            detalle.add(Box.createVerticalStrut(5));
            detalle.add(construirFilaDetalle("Estado:", b.getEstado(), ocupado ? COLOR_ROJO_TEXT : COLOR_VERDE));
            detalle.add(Box.createVerticalStrut(5));
            detalle.add(construirFilaDetalle("Operario:",
                    b.getNombreOperario() != null ? b.getNombreOperario() : "Sin asignar"));
            detalle.add(Box.createVerticalStrut(5));
            detalle.add(construirFilaDetalle("Próxima salida:",
                    b.getProximaSalida() != null ? b.getProximaSalida() : "-"));
        }

        panelDetalleContainer.add(detalle);
        panelDetalleContainer.revalidate();
        panelDetalleContainer.repaint();
    }

    private JPanel construirFilaDetalle(String label, String valor) {
        return construirFilaDetalle(label, valor, new Color(20, 15, 50));
    }

    private JPanel construirFilaDetalle(String label, String valor, Color colorValor) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblLabel.setForeground(COLOR_TEXTO_MUT);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblValor.setForeground(colorValor);

        fila.add(lblLabel, BorderLayout.WEST);
        fila.add(lblValor, BorderLayout.EAST);
        return fila;
    }

    private JButton construirTab(String texto, boolean activo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(70, 28));
        if (activo) {
            btn.setBackground(COLOR_MORADO);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(COLOR_MORADO));
        } else {
            btn.setBackground(COLOR_CARD);
            btn.setForeground(new Color(80, 75, 90));
            btn.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        }
        return btn;
    }

    static class HoraRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setText(v == null ? "" : v.toString());
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(new Color(20, 15, 50));
            setBorder(new EmptyBorder(0, 14, 0, 4));
            return this;
        }
    }

    static class RutaIdRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setText(v == null ? "" : v.toString());
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setForeground(new Color(140, 135, 125));
            setBorder(new EmptyBorder(0, 4, 0, 4));
            return this;
        }
    }

    static class ProgBarRenderer extends JPanel implements TableCellRenderer {

        private int porcentaje = 0;

        ProgBarRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            porcentaje = v instanceof Integer ? (Integer) v : 0;
            setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            setBorder(new EmptyBorder(10, 8, 10, 8));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth() - 16;
            int barY = getHeight() / 2 - 3;

            g2.setColor(new Color(220, 218, 228));
            g2.fillRoundRect(8, barY, w, 6, 6, 6);

            if (porcentaje > 0) {
                g2.setColor(new Color(83, 64, 200));
                int fillW = (int) (w * porcentaje / 100.0);
                g2.fillRoundRect(8, barY, fillW, 6, 6, 6);
            }

            g2.setColor(new Color(140, 135, 125));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString(porcentaje + "%", 8, barY + 18);

            g2.dispose();
        }
    }

    static class GestionarRenderer extends JButton implements TableCellRenderer {

        GestionarRenderer() {
            setOpaque(true);
            setFocusPainted(false);
            setText("Gestionar");
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
            setForeground(new Color(83, 64, 200));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(83, 64, 200)));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            return this;
        }
    }

    static class GestionarEditor extends DefaultCellEditor {

        private JButton btn;
        private int filaRef;
        private DespachoPanel panelPadre;

        GestionarEditor(JCheckBox cb, DespachoPanel panelPadre) {
            super(cb);
            this.panelPadre = panelPadre;
            setClickCountToStart(1);

            btn = new JButton("Gestionar");
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btn.setForeground(new Color(83, 64, 200));
            btn.setBackground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(new Color(83, 64, 200)));
            btn.setFocusPainted(false);
            btn.addActionListener(e -> {
                fireEditingStopped();
                panelPadre.manejarGestionar(filaRef);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
            filaRef = row;
            return btn;
        }

        @Override
        public Object getCellEditorValue() {
            return "Gestionar";
        }
    }
}
