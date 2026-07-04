package ERPLogistica;

import ERPLogistica.dao.SkuDAO;
import ERPLogistica.modelo.Sku;

import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class InventarioPanel extends JPanel {

    private static final Color COLOR_BG = new Color(245, 245, 243);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(220, 220, 215);
    private static final Color COLOR_MORADO = new Color(83, 64, 200);
    private static final Color COLOR_ROJO_BG = new Color(252, 235, 235);
    private static final Color COLOR_ROJO_BORDE = new Color(226, 75, 74);
    private static final Color COLOR_ROJO_TEXT = new Color(163, 45, 45);
    private static final Color COLOR_TEXTO_MUT = new Color(140, 135, 125);
    private static final Color COLOR_HEADER_TBL = new Color(250, 250, 248);

    private final SkuDAO skuDAO = new SkuDAO();
    private List<Sku> skusActuales;

    private int paginaActual = 1;
    private static final int TAM_PAGINA = 6;
    private String textoBusquedaActivo = null;

    private static final NumberFormat FORMATO_MONEDA
            = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel lblMostrando;
    private JPanel panelPaginacion;
    private JTextField txtBuscar;

    private JLabel lblTotalSkus, lblStockBajo, lblCategorias, lblValorTotal;

    public InventarioPanel() {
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
        contenido.add(Box.createVerticalStrut(16));
        contenido.add(construirEncabezadoSeccion());
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(construirTabla());

        add(contenido, BorderLayout.NORTH);
    }

    private void refrescarTodo() {
        cargarKPIs();
        cargarSkus();
    }

    private void cargarKPIs() {
        lblTotalSkus.setText(String.valueOf(skuDAO.contarTotalSkus()));
        lblStockBajo.setText(String.valueOf(skuDAO.contarStockBajo()));
        lblCategorias.setText(String.valueOf(skuDAO.contarCategorias()));
        lblValorTotal.setText(FORMATO_MONEDA.format(skuDAO.calcularValorTotalInventario()));
    }

    private JPanel construirFilaKPI() {
        JPanel fila = new JPanel(new GridLayout(1, 4, 12, 0));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));

        JPanel kpi1 = construirKPI("TOTAL SKUs", false);
        JPanel kpi2 = construirKPI("STOCK BAJO", true);
        JPanel kpi3 = construirKPI("CATEGORÍAS", false);
        JPanel kpi4 = construirKPI("VALOR TOTAL", false);

        fila.add(kpi1);
        fila.add(kpi2);
        fila.add(kpi3);
        fila.add(kpi4);

        return fila;
    }

    private JPanel construirKPI(String label, boolean esAlerta) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(esAlerta ? COLOR_ROJO_BG : COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(esAlerta ? COLOR_ROJO_BORDE : COLOR_BORDER, 1),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblLabel.setForeground(COLOR_TEXTO_MUT);

        JLabel lblValor = new JLabel("—");
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblValor.setForeground(esAlerta ? COLOR_ROJO_TEXT : new Color(20, 15, 50));
        lblValor.setBorder(new EmptyBorder(4, 0, 0, 0));

        switch (label) {
            case "TOTAL SKUs":
                lblTotalSkus = lblValor;
                break;
            case "STOCK BAJO":
                lblStockBajo = lblValor;
                break;
            case "CATEGORÍAS":
                lblCategorias = lblValor;
                break;
            case "VALOR TOTAL":
                lblValorTotal = lblValor;
                break;
        }

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.add(lblLabel);
        inner.add(lblValor);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JPanel construirEncabezadoSeccion() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel lblTitulo = new JLabel("Registros de almacén");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setForeground(new Color(20, 15, 50));

        txtBuscar = new JTextField();
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBuscar.setPreferredSize(new Dimension(220, 30));
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                new EmptyBorder(4, 8, 4, 8)
        ));
        txtBuscar.addActionListener(e -> ejecutarBusqueda());

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnBuscar.setForeground(new Color(83, 64, 200));
        btnBuscar.setBackground(Color.WHITE);
        btnBuscar.setBorder(BorderFactory.createLineBorder(new Color(83, 64, 200)));
        btnBuscar.setFocusPainted(false);
        btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBuscar.addActionListener(e -> ejecutarBusqueda());

        JButton btnLimpiar = new JButton("×");
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLimpiar.setForeground(COLOR_TEXTO_MUT);
        btnLimpiar.setBackground(Color.WHITE);
        btnLimpiar.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            textoBusquedaActivo = null;
            paginaActual = 1;
            cargarSkus();
        });

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panelBusqueda.setOpaque(false);
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiar);

        JButton btnAgregar = construirBotonPrimario("+ Agregar nuevo SKU");
        btnAgregar.addActionListener(e -> abrirFormularioNuevoSku());

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);
        derecha.add(panelBusqueda);
        derecha.add(btnAgregar);

        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(derecha, BorderLayout.EAST);
        return panel;
    }

    private void ejecutarBusqueda() {
        String texto = txtBuscar.getText().trim();
        textoBusquedaActivo = texto.isEmpty() ? null : texto;
        paginaActual = 1;
        cargarSkus();
    }

    private void abrirFormularioNuevoSku() {
        JTextField txtCodigo = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtCategoria = new JTextField();
        JTextField txtStock = new JTextField("0");
        JTextField txtMinimo = new JTextField("10");
        JTextField txtPrecio = new JTextField("0.00");

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Código (Ej: TM-1234):"));
        form.add(txtCodigo);
        form.add(new JLabel("Nombre del producto:"));
        form.add(txtNombre);
        form.add(new JLabel("Categoría:"));
        form.add(txtCategoria);
        form.add(new JLabel("Stock de apertura:"));
        form.add(txtStock);
        form.add(new JLabel("Stock mínimo:"));
        form.add(txtMinimo);
        form.add(new JLabel("Precio unitario (S/):"));
        form.add(txtPrecio);

        int resultado = JOptionPane.showConfirmDialog(this, form,
                "Agregar nuevo SKU", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultado == JOptionPane.OK_OPTION) {
            try {
                String codigo = txtCodigo.getText().trim();
                String nombre = txtNombre.getText().trim();
                String categoria = txtCategoria.getText().trim();
                int stock = Integer.parseInt(txtStock.getText().trim());
                int minimo = Integer.parseInt(txtMinimo.getText().trim());
                double precio = Double.parseDouble(txtPrecio.getText().trim());

                if (codigo.isEmpty() || nombre.isEmpty() || categoria.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Código, nombre y categoría son obligatorios.",
                            "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                boolean ok = skuDAO.insertarSku(codigo, nombre, categoria, stock, minimo, precio);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "SKU registrado correctamente.",
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    paginaActual = 1;
                    refrescarTodo();
                } else {
                    JOptionPane.showMessageDialog(this, "No se pudo registrar el SKU (¿código duplicado?).",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Stock, mínimo y precio deben ser numéricos.",
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel construirTabla() {
        JPanel subHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        subHeader.setBackground(COLOR_CARD);
        subHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));
        lblMostrando = new JLabel("Mostrando 0 de 0");
        lblMostrando.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMostrando.setForeground(COLOR_TEXTO_MUT);
        subHeader.add(lblMostrando);

        String[] columnas = {"SKU ID", "Nombre del producto", "Categoría", "Nivel de stock", "Estado", "Acciones"};
        modeloTabla = new DefaultTableModel(new Object[0][6], columnas) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 5;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(40);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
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
        header.setPreferredSize(new Dimension(0, 34));

        tabla.getColumnModel().getColumn(0).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(110);

        tabla.getColumnModel().getColumn(0).setCellRenderer(new SkuIdRenderer());
        tabla.getColumnModel().getColumn(2).setCellRenderer(new CategoriaBadgeRenderer());
        tabla.getColumnModel().getColumn(4).setCellRenderer(new EstadoRenderer());
        tabla.getColumnModel().getColumn(5).setCellRenderer(new AccionesRenderer());
        tabla.getColumnModel().getColumn(5).setCellEditor(new AccionesEditor(new JCheckBox(), this));

        JPanel tableInner = new JPanel(new BorderLayout());
        tableInner.setBackground(COLOR_CARD);
        tableInner.add(tabla.getTableHeader(), BorderLayout.NORTH);
        tableInner.add(tabla, BorderLayout.CENTER);

        JScrollPane sp = new JScrollPane(tableInner);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setPreferredSize(new Dimension(0, 260));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COLOR_CARD);
        wrapper.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        wrapper.add(subHeader, BorderLayout.NORTH);
        wrapper.add(sp, BorderLayout.CENTER);
        wrapper.add(construirFooterPaginacion(), BorderLayout.SOUTH);

        return wrapper;
    }

    private void cargarSkus() {
        if (textoBusquedaActivo != null) {
            skusActuales = skuDAO.buscarSkus(textoBusquedaActivo);
        } else {
            skusActuales = skuDAO.listarSkusPaginado(paginaActual, TAM_PAGINA);
        }

        modeloTabla.setRowCount(0);
        for (Sku s : skusActuales) {
            modeloTabla.addRow(new Object[]{
                s.getCodigo(), s.getNombre(), s.getCategoria(),
                s.getStock() + " Unidades", s.getEstado(), ""
            });
        }

        int total = textoBusquedaActivo != null ? skusActuales.size() : skuDAO.contarTotalSkus();
        if (textoBusquedaActivo != null) {
            lblMostrando.setText("Mostrando " + skusActuales.size() + " resultado(s) para \"" + textoBusquedaActivo + "\"");
        } else {
            int desde = total == 0 ? 0 : (paginaActual - 1) * TAM_PAGINA + 1;
            int hasta = Math.min(paginaActual * TAM_PAGINA, total);
            lblMostrando.setText("Mostrando " + skusActuales.size() + " de " + total);
        }

        actualizarPaginacion(total);
    }

    private void actualizarPaginacion(int total) {
        panelPaginacion.removeAll();

        if (textoBusquedaActivo != null) {
            panelPaginacion.revalidate();
            panelPaginacion.repaint();
            return; // sin paginación durante búsqueda
        }

        int totalPaginas = (int) Math.ceil((double) total / TAM_PAGINA);
        if (totalPaginas < 1) {
            totalPaginas = 1;
        }

        JButton btnAnterior = construirBtnPag("‹", false);
        btnAnterior.setEnabled(paginaActual > 1);
        btnAnterior.addActionListener(e -> {
            paginaActual--;
            cargarSkus();
        });
        panelPaginacion.add(btnAnterior);

        for (int p = 1; p <= totalPaginas; p++) {
            final int numPagina = p;
            JButton btnPagina = construirBtnPag(String.valueOf(p), p == paginaActual);
            btnPagina.addActionListener(e -> {
                paginaActual = numPagina;
                cargarSkus();
            });
            panelPaginacion.add(btnPagina);
        }

        JButton btnSiguiente = construirBtnPag("›", false);
        btnSiguiente.setEnabled(paginaActual < totalPaginas);
        btnSiguiente.addActionListener(e -> {
            paginaActual++;
            cargarSkus();
        });
        panelPaginacion.add(btnSiguiente);

        panelPaginacion.revalidate();
        panelPaginacion.repaint();
    }

    private JPanel construirFooterPaginacion() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
                new EmptyBorder(8, 14, 8, 14)
        ));

        panelPaginacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panelPaginacion.setOpaque(false);

        footer.add(panelPaginacion, BorderLayout.WEST);
        return footer;
    }

    private JButton construirBtnPag(String texto, boolean activo) {
        JButton btn = new JButton(texto);
        btn.setPreferredSize(new Dimension(28, 28));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (activo) {
            btn.setBackground(COLOR_MORADO);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(COLOR_MORADO));
        } else {
            btn.setBackground(COLOR_CARD);
            btn.setForeground(new Color(60, 50, 100));
            btn.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        }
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

    void manejarUpdate(int fila) {
        if (skusActuales == null || fila < 0 || fila >= skusActuales.size()) {
            return;
        }
        Sku s = skusActuales.get(fila);

        JTextField txtNuevoStock = new JTextField(String.valueOf(s.getStock()));
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("SKU: " + s.getCodigo() + " - " + s.getNombre()));
        form.add(new JLabel("Nuevo stock:"));
        form.add(txtNuevoStock);

        int resultado = JOptionPane.showConfirmDialog(this, form,
                "Actualizar stock", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultado == JOptionPane.OK_OPTION) {
            try {
                int nuevoStock = Integer.parseInt(txtNuevoStock.getText().trim());
                if (nuevoStock < 0) {
                    JOptionPane.showMessageDialog(this, "El stock no puede ser negativo.",
                            "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                boolean ok = skuDAO.actualizarStock(s.getIdSku(), nuevoStock);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Stock actualizado correctamente.",
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    refrescarTodo();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa un número válido.",
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    void manejarVerDetalle(int fila) {
        if (skusActuales == null || fila < 0 || fila >= skusActuales.size()) {
            return;
        }
        Sku s = skusActuales.get(fila);

        JOptionPane.showMessageDialog(this,
                "Código: " + s.getCodigo() + "\n"
                + "Nombre: " + s.getNombre() + "\n"
                + "Categoría: " + s.getCategoria() + "\n"
                + "Stock actual: " + s.getStock() + "\n"
                + "Stock mínimo: " + s.getStockMinimo() + "\n"
                + "Precio unitario: " + FORMATO_MONEDA.format(s.getPrecioUnitario()) + "\n"
                + "Valor total: " + FORMATO_MONEDA.format(s.getValorTotal()) + "\n"
                + "Estado: " + s.getEstado(),
                "Detalle del SKU", JOptionPane.INFORMATION_MESSAGE);
    }

    static class SkuIdRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setText(v == null ? "" : v.toString());
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(new Color(83, 64, 200));
            setBorder(new EmptyBorder(0, 14, 0, 4));
            return this;
        }
    }

    static class CategoriaBadgeRenderer extends JLabel implements TableCellRenderer {

        CategoriaBadgeRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            setText("  " + (v == null ? "" : v.toString()) + "  ");
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
            setForeground(new Color(80, 75, 90));
            setBackground(sel ? t.getSelectionBackground() : new Color(245, 244, 242));
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 208, 215)), new EmptyBorder(2, 4, 2, 4)));
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    static class EstadoRenderer extends JLabel implements TableCellRenderer {

        EstadoRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            String estado = v == null ? "" : v.toString();
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            switch (estado) {
                case "En Stock":
                    setText("● En Stock");
                    setForeground(new Color(59, 109, 17));
                    break;
                case "Stock Bajo":
                    setText("● Stock Bajo");
                    setForeground(new Color(163, 45, 45));
                    break;
                case "Sin Stock":
                    setText("● Sin Stock");
                    setForeground(new Color(140, 135, 125));
                    break;
                default:
                    setText(estado);
                    setForeground(Color.BLACK);
            }
            setBorder(new EmptyBorder(0, 10, 0, 4));
            return this;
        }
    }

    static class AccionesRenderer extends JPanel implements TableCellRenderer {

        private JButton btnUpdate;
        private JLabel lblOjo;

        AccionesRenderer() {
            setLayout(new FlowLayout(FlowLayout.RIGHT, 6, 6));
            setOpaque(true);

            btnUpdate = new JButton("Update");
            btnUpdate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btnUpdate.setForeground(new Color(83, 64, 200));
            btnUpdate.setBackground(Color.WHITE);
            btnUpdate.setBorder(BorderFactory.createLineBorder(new Color(83, 64, 200)));
            btnUpdate.setFocusPainted(false);
            btnUpdate.setPreferredSize(new Dimension(60, 24));

            lblOjo = new JLabel();
            lblOjo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            try {
                java.net.URL url = getClass().getResource("/recursos/imagenes/boton_verdetalle.png");
                if (url != null) {
                    Image img = new ImageIcon(url).getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
                    lblOjo.setIcon(new ImageIcon(img));
                } else {
                    lblOjo.setText("👁");
                }
            } catch (Exception e) {
                lblOjo.setText("👁");
            }

            add(btnUpdate);
            add(lblOjo);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    static class AccionesEditor extends DefaultCellEditor {

        private JPanel panel;
        private JButton btnUpdate;
        private JLabel lblOjo;
        private int filaRef;
        private InventarioPanel panelPadre;

        AccionesEditor(JCheckBox cb, InventarioPanel panelPadre) {
            super(cb);
            this.panelPadre = panelPadre;
            setClickCountToStart(1);

            panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
            panel.setBackground(Color.WHITE);

            btnUpdate = new JButton("Update");
            btnUpdate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btnUpdate.setForeground(new Color(83, 64, 200));
            btnUpdate.setBackground(Color.WHITE);
            btnUpdate.setBorder(BorderFactory.createLineBorder(new Color(83, 64, 200)));
            btnUpdate.setFocusPainted(false);
            btnUpdate.setPreferredSize(new Dimension(60, 24));
            btnUpdate.addActionListener(e -> {
                fireEditingStopped();
                panelPadre.manejarUpdate(filaRef);
            });

            lblOjo = new JLabel();
            lblOjo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            try {
                java.net.URL url = getClass().getResource("/recursos/imagenes/boton_verdetalle.png");
                if (url != null) {
                    Image img = new ImageIcon(url).getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
                    lblOjo.setIcon(new ImageIcon(img));
                } else {
                    lblOjo.setText("👁");
                }
            } catch (Exception e) {
                lblOjo.setText("👁");
            }
            lblOjo.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    fireEditingStopped();
                    panelPadre.manejarVerDetalle(filaRef);
                }
            });

            panel.add(btnUpdate);
            panel.add(lblOjo);
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
            filaRef = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }
}
