package ERPLogistica;

import ERPLogistica.dao.TareaDAO;
import ERPLogistica.modelo.Tarea;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class DashboardPanel extends JPanel {

    private static final Color COLOR_BG = new Color(245, 245, 243);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(220, 220, 215);
    private static final Color COLOR_MORADO = new Color(83, 64, 200);
    private static final Color COLOR_AMARILLO = new Color(245, 197, 24);
    private static final Color COLOR_ROJO_BG = new Color(252, 235, 235);
    private static final Color COLOR_ROJO_BORDE = new Color(226, 75, 74);
    private static final Color COLOR_ROJO_TEXT = new Color(163, 45, 45);
    private static final Color COLOR_VERDE = new Color(59, 109, 17);
    private static final Color COLOR_TEXTO_MUT = new Color(140, 135, 125);
    private static final Color COLOR_HEADER_TBL = new Color(250, 250, 248);

    private final TareaDAO tareaDAO = new TareaDAO();
    private List<Tarea> tareasActuales;

    private int paginaActual = 1;
    private static final int TAM_PAGINA = 5;

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel lblPaginacion;
    private JButton btnPagAnterior;
    private JButton btnPagSiguiente;

    private JLabel lblNumOrdenes, lblSubOrdenes;
    private JLabel lblNumStock, lblSubStock;
    private JLabel lblNumDespachos, lblSubDespachos;

    public DashboardPanel() {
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

        contenido.add(construirFilaKPI());
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(construirEncabezadoSeccion());
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(construirTabla());

        add(contenido, BorderLayout.NORTH);
    }

    private void refrescarTodo() {
        cargarKPIs();
        cargarTareas();
    }

    private void cargarKPIs() {
        int ordenesActivas = tareaDAO.contarOrdenesActivas();
        int alertasStock = tareaDAO.contarAlertasStock();
        int despachosActivos = tareaDAO.contarDespachosActivos();
        int enTransito = tareaDAO.contarDespachosEnTransito();
        int cargando = tareaDAO.contarDespachosCargando();

        lblNumOrdenes.setText(String.valueOf(ordenesActivas));
        lblSubOrdenes.setText("Órdenes en curso");

        lblNumStock.setText(String.valueOf(alertasStock));
        lblSubStock.setText(alertasStock > 0 ? "Revisión urgente requerida" : "Sin alertas");

        lblNumDespachos.setText(String.format("%02d", despachosActivos));
        lblSubDespachos.setText(enTransito + " En tránsito · " + cargando + " Cargando");
    }

    private JPanel construirFilaKPI() {
        JPanel fila = new JPanel(new GridLayout(1, 3, 12, 0));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        fila.add(construirKPI("Ordenes Activas", COLOR_VERDE, false, "/recursos/imagenes/boton_activeorders.png", 1));
        fila.add(construirKPI("Alertas de Stocks", COLOR_ROJO_TEXT, true, "/recursos/imagenes/boton_stockalert.png", 2));
        fila.add(construirKPI("Hubs de Salida", COLOR_TEXTO_MUT, false, "/recursos/imagenes/boton_despacho.png", 3));

        return fila;
    }

    private JPanel construirKPI(String label, Color colorSub, boolean esAlerta, String rutaIcono, int tipo) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(esAlerta ? COLOR_ROJO_BG : COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(esAlerta ? COLOR_ROJO_BORDE : COLOR_BORDER, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblLabel.setForeground(COLOR_TEXTO_MUT);

        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);

        JLabel lblNum = new JLabel("—");
        lblNum.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblNum.setForeground(esAlerta ? COLOR_ROJO_TEXT : new Color(20, 15, 50));

        JLabel lblIcono = new JLabel();
        lblIcono.setHorizontalAlignment(SwingConstants.RIGHT);
        try {
            java.net.URL url = getClass().getResource(rutaIcono);
            if (url != null) {
                Image img = new ImageIcon(url).getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
                lblIcono.setIcon(new ImageIcon(img));
            }
        } catch (Exception e) {
            System.out.println("Icono no encontrado: " + rutaIcono);
        }

        fila.add(lblNum, BorderLayout.CENTER);
        fila.add(lblIcono, BorderLayout.EAST);

        JLabel lblSub = new JLabel(" ");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(colorSub);

        switch (tipo) {
            case 1:
                lblNumOrdenes = lblNum;
                lblSubOrdenes = lblSub;
                break;
            case 2:
                lblNumStock = lblNum;
                lblSubStock = lblSub;
                break;
            case 3:
                lblNumDespachos = lblNum;
                lblSubDespachos = lblSub;
                break;
        }

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setOpaque(false);
        centro.add(lblLabel);
        centro.add(Box.createVerticalStrut(4));
        centro.add(fila);
        centro.add(Box.createVerticalStrut(4));
        centro.add(lblSub);

        card.add(centro, BorderLayout.CENTER);
        return card;
    }

    private JPanel construirEncabezadoSeccion() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel lblTitulo = new JLabel("Priority Tasks");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setForeground(new Color(20, 15, 50));

        JButton btnNueva = construirBotonPrimario("+ Nueva tarea");
        btnNueva.addActionListener(e -> abrirFormularioNuevaTarea());

        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(btnNueva, BorderLayout.EAST);
        return panel;
    }

    private void abrirFormularioNuevaTarea() {
        JTextField txtDescripcion = new JTextField();
        JComboBox<String> cbPrioridad = new JComboBox<>(new String[]{"Normal", "Urgente"});

        JPanel panelForm = new JPanel(new GridLayout(0, 1, 5, 5));
        panelForm.add(new JLabel("Descripción de la tarea:"));
        panelForm.add(txtDescripcion);
        panelForm.add(new JLabel("Prioridad:"));
        panelForm.add(cbPrioridad);

        int resultado = JOptionPane.showConfirmDialog(this, panelForm,
                "Nueva tarea", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultado == JOptionPane.OK_OPTION) {
            String descripcion = txtDescripcion.getText().trim();
            String prioridad = (String) cbPrioridad.getSelectedItem();

            if (descripcion.isEmpty()) {
                JOptionPane.showMessageDialog(this, "La descripción no puede estar vacía.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = tareaDAO.insertarTarea(descripcion, prioridad, 1);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Tarea registrada correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                paginaActual = 1;
                refrescarTodo();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo registrar la tarea.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel construirTabla() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COLOR_CARD);
        wrapper.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));

        String[] columnas = {"Task", "ID", "Status", "Action"};
        modeloTabla = new DefaultTableModel(new Object[0][4], columnas) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 3;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(42);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(COLOR_BORDER);
        tabla.setBackground(COLOR_CARD);
        tabla.setSelectionBackground(new Color(245, 240, 255));
        tabla.setFocusable(false);
        tabla.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        header.setForeground(COLOR_TEXTO_MUT);
        header.setBackground(COLOR_HEADER_TBL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));
        header.setPreferredSize(new Dimension(0, 36));

        tabla.getColumnModel().getColumn(0).setPreferredWidth(320);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(90);

        tabla.getColumnModel().getColumn(0).setCellRenderer(new TaskNameRenderer());
        tabla.getColumnModel().getColumn(1).setCellRenderer(new IdRenderer());
        tabla.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer());
        tabla.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());
        tabla.getColumnModel().getColumn(3).setCellEditor(new ButtonEditor(new JCheckBox(), this));

        wrapper.add(tabla.getTableHeader(), BorderLayout.NORTH);
        wrapper.add(tabla, BorderLayout.CENTER);
        wrapper.add(construirFooterPaginacion(), BorderLayout.SOUTH);

        return wrapper;
    }

    private void cargarTareas() {
        tareasActuales = tareaDAO.listarTareasPaginado(paginaActual, TAM_PAGINA);
        int total = tareaDAO.contarTareas();

        modeloTabla.setRowCount(0);
        for (Tarea t : tareasActuales) {
            modeloTabla.addRow(new Object[]{t.getDescripcion(), t.getCodigo(), t.getEstado(), t.getAccion()});
        }

        int desde = total == 0 ? 0 : (paginaActual - 1) * TAM_PAGINA + 1;
        int hasta = Math.min(paginaActual * TAM_PAGINA, total);
        lblPaginacion.setText("Mostrando " + (hasta - desde + (total == 0 ? 0 : 1)) + " de " + total + " tareas prioritarias");

        btnPagAnterior.setEnabled(paginaActual > 1);
        btnPagSiguiente.setEnabled(hasta < total);
    }

    void manejarAccionFila(int fila) {
        if (tareasActuales == null || fila < 0 || fila >= tareasActuales.size()) {
            return;
        }
        Tarea t = tareasActuales.get(fila);

        if ("Revisar".equals(t.getAccion())) {

            JOptionPane.showMessageDialog(this,
                    "Resumen de actividad cerrada:\n\n"
                    + "Código: " + t.getCodigo() + "\n"
                    + "Descripción: " + t.getDescripcion() + "\n"
                    + "Estado: " + t.getEstado() + "\n"
                    + "Fecha de cierre: " + t.getFechaCierre(),
                    "Revisar tarea", JOptionPane.INFORMATION_MESSAGE);
        } else {

            int op = JOptionPane.showConfirmDialog(this,
                    "Tarea: " + t.getCodigo() + " - " + t.getDescripcion() + "\n"
                    + "Estado actual: " + t.getEstado() + "\n\n"
                    + "¿Deseas marcar esta tarea como Completada?",
                    "Gestionar tarea", JOptionPane.YES_NO_OPTION);

            if (op == JOptionPane.YES_OPTION) {
                boolean ok = tareaDAO.actualizarEstado(t.getIdTarea(), "Completado");
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Tarea marcada como Completada.",
                            "Actualizado", JOptionPane.INFORMATION_MESSAGE);
                    refrescarTodo();
                }
            }
        }
    }

    private JPanel construirFooterPaginacion() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
                new EmptyBorder(8, 14, 8, 14)
        ));

        lblPaginacion = new JLabel("Mostrando 0 de 0 tareas prioritarias");
        lblPaginacion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPaginacion.setForeground(COLOR_TEXTO_MUT);

        JPanel btnsPag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        btnsPag.setOpaque(false);

        btnPagAnterior = construirBtnPag("‹");
        btnPagAnterior.addActionListener(e -> {
            if (paginaActual > 1) {
                paginaActual--;
                cargarTareas();
            }
        });

        btnPagSiguiente = construirBtnPag("›");
        btnPagSiguiente.addActionListener(e -> {
            paginaActual++;
            cargarTareas();
        });

        btnsPag.add(btnPagAnterior);
        btnsPag.add(btnPagSiguiente);

        footer.add(lblPaginacion, BorderLayout.WEST);
        footer.add(btnsPag, BorderLayout.EAST);
        return footer;
    }

    private JButton construirBtnPag(String texto) {
        JButton btn = new JButton(texto);
        btn.setPreferredSize(new Dimension(26, 26));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(COLOR_CARD);
        btn.setForeground(new Color(60, 50, 100));
        btn.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton construirBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(COLOR_MORADO);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 13, 7, 13));
        return btn;
    }

    static class TaskNameRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            String status = (String) t.getValueAt(row, 2);
            setForeground("Completado".equals(status) ? new Color(140, 135, 125) : new Color(83, 64, 200));
            setBorder(new EmptyBorder(0, 14, 0, 4));
            return this;
        }
    }

    static class IdRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
            setForeground(new Color(140, 135, 125));
            setBorder(new EmptyBorder(0, 4, 0, 4));
            return this;
        }
    }

    static class StatusBadgeRenderer extends JLabel implements TableCellRenderer {

        StatusBadgeRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            String status = v == null ? "" : v.toString();
            setText("  " + status + "  ");
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
            setHorizontalAlignment(SwingConstants.LEFT);
            switch (status) {
                case "En Proceso":
                    setForeground(new Color(24, 95, 165));
                    setBackground(new Color(230, 241, 251));
                    break;
                case "Pendiente":
                    setForeground(new Color(133, 79, 11));
                    setBackground(new Color(250, 238, 218));
                    break;
                case "Urgente":
                    setForeground(new Color(163, 45, 45));
                    setBackground(new Color(252, 235, 235));
                    break;
                default:
                    setForeground(new Color(140, 135, 125));
                    setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
                    break;
            }
            setBorder(new EmptyBorder(0, 10, 0, 4));
            return this;
        }
    }

    static class ButtonRenderer extends JButton implements TableCellRenderer {

        ButtonRenderer() {
            setOpaque(true);
            setFocusPainted(false);
            setBorderPainted(true);
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            String accion = v == null ? "" : v.toString();
            setText(accion);
            if ("Gestionar".equals(accion)) {
                setForeground(new Color(83, 64, 200));
                setBackground(Color.WHITE);
                setBorder(BorderFactory.createLineBorder(new Color(83, 64, 200)));
            } else {
                setForeground(new Color(60, 55, 80));
                setBackground(Color.WHITE);
                setBorder(BorderFactory.createLineBorder(new Color(200, 198, 210)));
            }
            return this;
        }
    }

    static class ButtonEditor extends DefaultCellEditor {

        private JButton btn;
        private String label;
        private DashboardPanel panelPadre;
        private int filaActual;

        ButtonEditor(JCheckBox cb, DashboardPanel panelPadre) {
            super(cb);
            this.panelPadre = panelPadre;
            btn = new JButton();
            btn.setOpaque(true);
            btn.setFocusPainted(false);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btn.addActionListener(e -> {
                fireEditingStopped();
                panelPadre.manejarAccionFila(filaActual);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
            label = v == null ? "" : v.toString();
            filaActual = row;
            btn.setText(label);
            if ("Gestionar".equals(label)) {
                btn.setForeground(new Color(83, 64, 200));
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createLineBorder(new Color(83, 64, 200)));
            } else {
                btn.setForeground(new Color(60, 55, 80));
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createLineBorder(new Color(200, 198, 210)));
            }
            return btn;
        }

        @Override
        public Object getCellEditorValue() {
            return label;
        }
    }
}
