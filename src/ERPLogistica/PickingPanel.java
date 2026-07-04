package ERPLogistica;

import ERPLogistica.dao.PickingDAO;
import ERPLogistica.modelo.OrdenPicking;
import ERPLogistica.modelo.PickingItem;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class PickingPanel extends JPanel {

    private static final Color COLOR_BG = new Color(245, 245, 243);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(220, 220, 215);
    private static final Color COLOR_MORADO = new Color(83, 64, 200);
    private static final Color COLOR_ROJO_TEXT = new Color(163, 45, 45);
    private static final Color COLOR_TEXTO_MUT = new Color(140, 135, 125);
    private static final Color COLOR_HEADER_TBL = new Color(250, 250, 248);

    private final PickingDAO pickingDAO = new PickingDAO();
    private OrdenPicking ordenActual;
    private List<PickingItem> itemsActuales;
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy");

    private JTextField txtSku;
    private JTable tablaItems;
    private DefaultTableModel modeloTabla;
    private JLabel lblProgreso;
    private JLabel lblItemsCount;

    private JLabel lblBadge, lblOrdenNum, lblAsignado, lblDireccion, lblFecha;
    private JPanel panelIzquierdoContainer;
    private JPanel panelDerechoContainer;

    public PickingPanel() {
        initComponents();
        cargarOrdenActual();
    }

    private void initComponents() {
        setBackground(COLOR_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel layout = new JPanel(new GridBagLayout());
        layout.setOpaque(false);

        GridBagConstraints gbcIzq = new GridBagConstraints();
        gbcIzq.gridx = 0;
        gbcIzq.gridy = 0;
        gbcIzq.weightx = 0;
        gbcIzq.weighty = 1;
        gbcIzq.fill = GridBagConstraints.BOTH;
        gbcIzq.insets = new Insets(0, 0, 0, 14);

        GridBagConstraints gbcDer = new GridBagConstraints();
        gbcDer.gridx = 1;
        gbcDer.gridy = 0;
        gbcDer.weightx = 1;
        gbcDer.weighty = 1;
        gbcDer.fill = GridBagConstraints.BOTH;

        panelIzquierdoContainer = construirPanelIzquierdo();
        panelDerechoContainer = construirPanelDerecho();

        layout.add(panelIzquierdoContainer, gbcIzq);
        layout.add(panelDerechoContainer, gbcDer);

        add(layout, BorderLayout.CENTER);
    }

    private void cargarOrdenActual() {
        ordenActual = pickingDAO.obtenerOrdenActual();

        if (ordenActual == null) {
            lblBadge.setVisible(false);
            lblOrdenNum.setText("Sin órdenes pendientes");
            lblAsignado.setText("");
            lblDireccion.setText("");
            lblFecha.setText("");
            modeloTabla.setRowCount(0);
            lblItemsCount.setText("(0 items)");
            lblProgreso.setText("0/0 completado");
            return;
        }

        lblBadge.setVisible("Urgente".equalsIgnoreCase(ordenActual.getPrioridad()));
        lblOrdenNum.setText(ordenActual.getCodigo());
        lblAsignado.setText("Asignado a: "
                + (ordenActual.getNombreOperario() != null ? ordenActual.getNombreOperario() : "Sin asignar"));
        lblDireccion.setText("     " + ordenActual.getTiendaDestino());
        lblFecha.setText("     " + (ordenActual.getFechaEntrega() != null
                ? SDF.format(ordenActual.getFechaEntrega()) : "-"));

        cargarItems();
    }

    private void cargarItems() {
        if (ordenActual == null) {
            return;
        }
        itemsActuales = pickingDAO.listarItems(ordenActual.getIdOrden());

        modeloTabla.setRowCount(0);
        for (PickingItem it : itemsActuales) {
            modeloTabla.addRow(new Object[]{
                it.isCompletado(), it.getCodigoSku(), it.getDescripcionSku(),
                it.getPasillo(), it.getCantidad()
            });
        }
        lblItemsCount.setText("(" + itemsActuales.size() + " items)");
        actualizarProgreso();
    }

    private JPanel construirPanelIzquierdo() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(285, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                new EmptyBorder(16, 16, 16, 16)
        ));

        lblBadge = new JLabel("Urgente");
        lblBadge.setOpaque(true);
        lblBadge.setBackground(COLOR_ROJO_TEXT);
        lblBadge.setForeground(Color.WHITE);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBadge.setBorder(new EmptyBorder(2, 8, 2, 8));
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblOrdenTitulo = new JLabel("Orden actual");
        lblOrdenTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblOrdenTitulo.setForeground(COLOR_TEXTO_MUT);
        lblOrdenTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblOrdenTitulo.setBorder(new EmptyBorder(8, 0, 2, 0));

        lblOrdenNum = new JLabel("Cargando...");
        lblOrdenNum.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblOrdenNum.setForeground(COLOR_MORADO);
        lblOrdenNum.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblAsignado = new JLabel(" ");
        lblAsignado.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAsignado.setForeground(COLOR_TEXTO_MUT);
        lblAsignado.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblAsignado.setBorder(new EmptyBorder(2, 0, 12, 0));

        JSeparator sep1 = new JSeparator();
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep1.setForeground(COLOR_BORDER);

        JLabel lblDestinoTitle = crearLabelConIcono("  Destino", "/recursos/imagenes/boton_destino.png");
        lblDestinoTitle.setBorder(new EmptyBorder(10, 0, 2, 0));

        lblDireccion = new JLabel(" ");
        lblDireccion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDireccion.setForeground(COLOR_TEXTO_MUT);
        lblDireccion.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFechaTitle = crearLabelConIcono("  Fecha de entrega", "/recursos/imagenes/boton_calendario.png");
        lblFechaTitle.setBorder(new EmptyBorder(10, 0, 2, 0));

        lblFecha = new JLabel(" ");
        lblFecha.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFecha.setForeground(COLOR_TEXTO_MUT);
        lblFecha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep2 = new JSeparator();
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep2.setForeground(COLOR_BORDER);

        JLabel lblEntrada = new JLabel("Ingresa código SKU:");
        lblEntrada.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblEntrada.setForeground(COLOR_TEXTO_MUT);
        lblEntrada.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblEntrada.setBorder(new EmptyBorder(12, 0, 6, 0));

        JPanel filaInput = new JPanel(new BorderLayout(6, 0));
        filaInput.setOpaque(false);
        filaInput.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        txtSku = new JTextField();
        txtSku.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSku.setForeground(Color.GRAY);
        txtSku.setText("Ej: SKU-0000");
        txtSku.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER), new EmptyBorder(4, 8, 4, 8)
        ));
        txtSku.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtSku.getText().equals("Ej: SKU-0000")) {
                    txtSku.setText("");
                    txtSku.setForeground(new Color(20, 15, 50));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSku.getText().isEmpty()) {
                    txtSku.setText("Ej: SKU-0000");
                    txtSku.setForeground(Color.GRAY);
                }
            }
        });
        txtSku.addActionListener(e -> validarSku());

        JButton btnValidar = new JButton("Validar");
        btnValidar.setBackground(COLOR_MORADO);
        btnValidar.setForeground(Color.WHITE);
        btnValidar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnValidar.setBorderPainted(false);
        btnValidar.setFocusPainted(false);
        btnValidar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnValidar.setPreferredSize(new Dimension(72, 32));
        btnValidar.addActionListener(e -> validarSku());

        filaInput.add(txtSku, BorderLayout.CENTER);
        filaInput.add(btnValidar, BorderLayout.EAST);

        JLabel lblHint = new JLabel("<html><i>* Ingresa el código manualmente<br>si el escáner no está disponible.</i></html>");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblHint.setForeground(COLOR_TEXTO_MUT);
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblHint.setBorder(new EmptyBorder(4, 0, 0, 0));

        panel.add(lblBadge);
        panel.add(lblOrdenTitulo);
        panel.add(lblOrdenNum);
        panel.add(lblAsignado);
        panel.add(sep1);
        panel.add(lblDestinoTitle);
        panel.add(lblDireccion);
        panel.add(lblFechaTitle);
        panel.add(lblFecha);
        panel.add(Box.createVerticalStrut(8));
        panel.add(sep2);
        panel.add(lblEntrada);
        panel.add(filaInput);
        panel.add(lblHint);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JLabel crearLabelConIcono(String texto, String rutaIcono) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(30, 20, 60));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        try {
            java.net.URL url = getClass().getResource(rutaIcono);
            if (url != null) {
                Image img = new ImageIcon(url).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
                lbl.setIcon(new ImageIcon(img));
                lbl.setIconTextGap(6);
            }
        } catch (Exception e) {
            System.out.println("Icono no encontrado: " + rutaIcono);
        }
        return lbl;
    }

    private JPanel construirPanelDerecho() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_CARD);
        panel.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_HEADER_TBL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblTitulo = new JLabel("Lista de picking  ");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(new Color(20, 15, 50));

        lblItemsCount = new JLabel("(0 items)");
        lblItemsCount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblItemsCount.setForeground(COLOR_TEXTO_MUT);

        JPanel tituloPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tituloPanel.setOpaque(false);
        tituloPanel.add(lblTitulo);
        tituloPanel.add(lblItemsCount);

        lblProgreso = new JLabel("0/0 completado");
        lblProgreso.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblProgreso.setOpaque(true);
        lblProgreso.setBackground(new Color(240, 238, 250));
        lblProgreso.setForeground(COLOR_TEXTO_MUT);
        lblProgreso.setBorder(new EmptyBorder(3, 9, 3, 9));

        header.add(tituloPanel, BorderLayout.WEST);
        header.add(lblProgreso, BorderLayout.EAST);

        String[] columnas = {"OK", "Cod. SKU", "Descripción del producto", "Pasillo", "Cant."};
        modeloTabla = new DefaultTableModel(new Object[0][5], columnas) {
            @Override
            public Class<?> getColumnClass(int c) {
                return c == 0 ? Boolean.class : Object.class;
            }

            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 0;
            }
        };

        tablaItems = new JTable(modeloTabla);
        tablaItems.setRowHeight(38);
        tablaItems.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaItems.setShowVerticalLines(false);
        tablaItems.setShowHorizontalLines(true);
        tablaItems.setGridColor(COLOR_BORDER);
        tablaItems.setBackground(COLOR_CARD);
        tablaItems.setSelectionBackground(new Color(245, 240, 255));
        tablaItems.setFocusable(false);
        tablaItems.getTableHeader().setReorderingAllowed(false);

        JTableHeader tHeader = tablaItems.getTableHeader();
        tHeader.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tHeader.setForeground(COLOR_TEXTO_MUT);
        tHeader.setBackground(COLOR_HEADER_TBL);
        tHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));
        tHeader.setPreferredSize(new Dimension(0, 32));

        tablaItems.getColumnModel().getColumn(0).setPreferredWidth(35);
        tablaItems.getColumnModel().getColumn(1).setPreferredWidth(80);
        tablaItems.getColumnModel().getColumn(2).setPreferredWidth(250);
        tablaItems.getColumnModel().getColumn(3).setPreferredWidth(60);
        tablaItems.getColumnModel().getColumn(4).setPreferredWidth(50);

        tablaItems.getColumnModel().getColumn(1).setCellRenderer(new SkuPickRenderer());

        modeloTabla.addTableModelListener(e -> {
            if (e.getColumn() == 0 && e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int fila = e.getFirstRow();
                if (fila >= 0 && fila < itemsActuales.size()) {
                    boolean marcado = (Boolean) modeloTabla.getValueAt(fila, 0);
                    PickingItem item = itemsActuales.get(fila);
                    pickingDAO.marcarItemManual(item.getIdItem(), marcado);
                    item.setCompletado(marcado);
                }
                actualizarProgreso();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaItems);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(construirFooter(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel construirFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JButton btnCancelar = new JButton("Cancelar picking");
        btnCancelar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCancelar.setForeground(new Color(60, 55, 80));
        btnCancelar.setBackground(COLOR_CARD);
        btnCancelar.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCancelar.addActionListener(e -> cancelarPicking());

        JButton btnConfirmar = new JButton("✔  Confirmar y cerrar pedido");
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setBackground(COLOR_MORADO);
        btnConfirmar.setBorderPainted(false);
        btnConfirmar.setFocusPainted(false);
        btnConfirmar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConfirmar.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnConfirmar.addActionListener(e -> confirmarCierre());

        footer.add(btnCancelar, BorderLayout.WEST);
        footer.add(btnConfirmar, BorderLayout.EAST);
        return footer;
    }

    private void validarSku() {
        if (ordenActual == null) {
            JOptionPane.showMessageDialog(this, "No hay una orden activa.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String sku = txtSku.getText().trim().toUpperCase();
        if (sku.isEmpty() || sku.equals("EJ: SKU-0000")) {
            JOptionPane.showMessageDialog(this, "Ingresa un código SKU válido.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int resultado = pickingDAO.validarSku(ordenActual.getIdOrden(), sku);
        switch (resultado) {
            case 1:
                JOptionPane.showMessageDialog(this, "SKU " + sku + " validado correctamente ✔",
                        "SKU Validado", JOptionPane.INFORMATION_MESSAGE);
                cargarItems(); // refresca tabla y progreso desde la BD
                break;
            case 0:
                JOptionPane.showMessageDialog(this, "SKU " + sku + " no pertenece a esta orden.",
                        "SKU no encontrado", JOptionPane.WARNING_MESSAGE);
                break;
            default:
                JOptionPane.showMessageDialog(this, "Ocurrió un error al validar el SKU.",
                        "Error", JOptionPane.ERROR_MESSAGE);
        }

        txtSku.setText("Ej: SKU-0000");
        txtSku.setForeground(Color.GRAY);
    }

    private void actualizarProgreso() {
        int total = modeloTabla.getRowCount();
        int completados = 0;
        for (int i = 0; i < total; i++) {
            if (Boolean.TRUE.equals(modeloTabla.getValueAt(i, 0))) {
                completados++;
            }
        }
        lblProgreso.setText(completados + "/" + total + " completado");
        if (completados > 0) {
            lblProgreso.setBackground(new Color(230, 225, 255));
            lblProgreso.setForeground(COLOR_MORADO);
        } else {
            lblProgreso.setBackground(new Color(240, 238, 250));
            lblProgreso.setForeground(COLOR_TEXTO_MUT);
        }
    }

    private void cancelarPicking() {
        if (ordenActual == null) {
            return;
        }
        int op = JOptionPane.showConfirmDialog(this,
                "¿Deseas cancelar el picking " + ordenActual.getCodigo() + "?",
                "Cancelar picking", JOptionPane.YES_NO_OPTION);

        if (op == JOptionPane.YES_OPTION) {
            boolean ok = pickingDAO.cancelarPicking(ordenActual.getIdOrden());
            if (ok) {
                JOptionPane.showMessageDialog(this, "Picking cancelado. Se liberó la orden.",
                        "Cancelado", JOptionPane.INFORMATION_MESSAGE);
                cargarOrdenActual(); // puede traer otra orden distinta ahora
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo cancelar el picking.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void confirmarCierre() {
        if (ordenActual == null) {
            return;
        }

        int resultado = pickingDAO.confirmarCierre(ordenActual.getIdOrden());
        switch (resultado) {
            case 1:
                JOptionPane.showMessageDialog(this,
                        "Pedido " + ordenActual.getCodigo() + " confirmado y cerrado.",
                        "Pedido cerrado", JOptionPane.INFORMATION_MESSAGE);
                cargarOrdenActual(); // pasa a la siguiente orden pendiente
                break;
            case 0:
                JOptionPane.showMessageDialog(this,
                        "No puedes cerrar el pedido: aún hay ítems sin completar.",
                        "Pedido incompleto", JOptionPane.WARNING_MESSAGE);
                break;
            default:
                JOptionPane.showMessageDialog(this, "Ocurrió un error al confirmar el cierre.",
                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static class SkuPickRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setText(v == null ? "" : v.toString());
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setForeground(new Color(83, 64, 200));
            setBorder(new EmptyBorder(0, 6, 0, 4));
            return this;
        }
    }
}
