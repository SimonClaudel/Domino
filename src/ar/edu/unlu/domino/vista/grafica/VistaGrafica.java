package ar.edu.unlu.domino.vista.grafica;

import ar.edu.unlu.domino.controlador.ControladorDomino;
import ar.edu.unlu.domino.modelo.Extremo;
import ar.edu.unlu.domino.modelo.Ficha;
import ar.edu.unlu.domino.modelo.dto.EstadoMesaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoPartidaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoRondaDTO;
import ar.edu.unlu.domino.vista.IVista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.List;

public class VistaGrafica implements IVista {

    private static final Color COLOR_FONDO_APP = new Color(20, 31, 28);
    private static final Color COLOR_PANEL = new Color(30, 45, 41);
    private static final Color COLOR_MESA_TAPETE = new Color(24, 54, 43);
    private static final Color COLOR_BORDE = new Color(68, 96, 88);
    private static final Color COLOR_TEXTO = new Color(240, 245, 243);
    private static final Color COLOR_TEXTO_SUAVE = new Color(185, 204, 198);
    private static final Color COLOR_ESTADO_ACTIVO = new Color(120, 224, 168);
    private static final Color COLOR_ESTADO_ESPERA = new Color(235, 198, 105);
    private static final Color COLOR_FICHA_FONDO = new Color(252, 249, 240);
    private static final Color COLOR_FICHA_MESA = new Color(238, 234, 222);
    private static final Color COLOR_DORSO_FICHA = new Color(42, 74, 92);
    private static final Color COLOR_DORSO_POZO = new Color(76, 56, 42);
    private static final Color COLOR_DORSO_DETALLE = new Color(196, 164, 126);
    private static final Color COLOR_DORSO_RIVAL_DETALLE = new Color(115, 162, 188);
    private static final Color COLOR_PUNTO = new Color(24, 28, 27);
    private static final Color COLOR_BOTON_ACCION = new Color(46, 125, 91);
    private static final Color COLOR_BOTON_SECUNDARIO = new Color(54, 74, 86);
    private static final Color COLOR_LOG_FONDO = new Color(16, 24, 22);

    private static final Font FUENTE_BASE = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FUENTE_ESTADO = new Font("SansSerif", Font.BOLD, 15);
    private static final Font FUENTE_LOG = new Font("Monospaced", Font.PLAIN, 13);

    private static final int MAX_FICHAS_POZO_VISIBLES = 14;

    private ControladorDomino controlador;

    private JFrame ventana;
    private JLabel etiquetaEstadoRonda;
    private JLabel etiquetaTurno;
    private JLabel etiquetaPuntos;
    private JLabel etiquetaRivalTexto;
    private JLabel etiquetaPozo;
    private JLabel etiquetaExtremos;
    private JPanel panelRivalFichas;
    private JPanel panelMesaFichas;
    private JPanel panelPozoFichas;
    private JPanel panelManoFichas;
    private JTextArea areaLog;

    private JButton botonRobar;
    private JButton botonSiguienteRonda;
    private JButton botonEstado;
    private JButton botonGuardar;
    private JButton botonCargar;
    private JButton botonTop5;

    private EstadoMesaDTO ultimaMesa;
    private List<Ficha> ultimaMano;
    private int cantidadFichasRivalActual;
    private int cantidadFichasPozoActual;

    public VistaGrafica() {

        this.ultimaMano = Collections.emptyList();
        this.cantidadFichasRivalActual = 0;
        this.cantidadFichasPozoActual = 0;

        aplicarEstiloGlobal();
        construirInterfaz();
    }

    private void aplicarEstiloGlobal() {

        UIManager.put("OptionPane.background", COLOR_PANEL);
        UIManager.put("Panel.background", COLOR_PANEL);
        UIManager.put("OptionPane.messageForeground", COLOR_TEXTO);
        UIManager.put("OptionPane.font", FUENTE_BASE);
        UIManager.put("Button.font", FUENTE_NEGRITA);
    }

    private void construirInterfaz() {

        ventana = new JFrame("Domino - Cliente RMI");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(1100, 750);
        ventana.setLocationRelativeTo(null);
        ventana.getContentPane().setBackground(COLOR_FONDO_APP);

        JPanel contenedorPrincipal = new JPanel(new BorderLayout(10, 10));
        contenedorPrincipal.setBackground(COLOR_FONDO_APP);
        contenedorPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBackground(COLOR_PANEL);

        panelSuperior.setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createTitledBorder(

                        new LineBorder(COLOR_BORDE, 1, true),
                        "Estado de ronda, marcador y fichas del rival",
                        0,
                        0,
                        FUENTE_NEGRITA,
                        COLOR_TEXTO
                ),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JPanel bloqueEstadoYMarcador = new JPanel(new BorderLayout(6, 6));
        bloqueEstadoYMarcador.setBackground(COLOR_PANEL);

        etiquetaEstadoRonda = new JLabel("Estado: Sin ronda activa / Esperando");
        etiquetaEstadoRonda.setFont(FUENTE_ESTADO);
        etiquetaEstadoRonda.setForeground(COLOR_ESTADO_ESPERA);

        JPanel filaInfoSuperior = new JPanel(new GridLayout(1, 4, 12, 4));
        filaInfoSuperior.setBackground(COLOR_PANEL);

        etiquetaTurno = crearEtiquetaInfo("Turno: -");
        etiquetaPuntos = crearEtiquetaInfo("Puntos: 0");
        etiquetaRivalTexto = crearEtiquetaInfo("Rival: 0 fichas");
        etiquetaPozo = crearEtiquetaInfo("Pozo: 0 fichas");

        filaInfoSuperior.add(etiquetaTurno);
        filaInfoSuperior.add(etiquetaPuntos);
        filaInfoSuperior.add(etiquetaRivalTexto);
        filaInfoSuperior.add(etiquetaPozo);

        bloqueEstadoYMarcador.add(etiquetaEstadoRonda, BorderLayout.NORTH);
        bloqueEstadoYMarcador.add(filaInfoSuperior, BorderLayout.CENTER);

        panelRivalFichas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelRivalFichas.setBackground(COLOR_FONDO_APP);

        panelRivalFichas.setBorder(BorderFactory.createCompoundBorder(

                new LineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));

        panelSuperior.add(bloqueEstadoYMarcador, BorderLayout.NORTH);
        panelSuperior.add(panelRivalFichas, BorderLayout.CENTER);

        JPanel panelCentro = new JPanel(new BorderLayout(10, 8));
        panelCentro.setBackground(COLOR_PANEL);

        panelCentro.setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createTitledBorder(

                        new LineBorder(COLOR_BORDE, 1, true),
                        "Mesa de juego y pozo",
                        0,
                        0,
                        FUENTE_NEGRITA,
                        COLOR_TEXTO
                ),
                new EmptyBorder(8, 10, 8, 10)
        ));

        etiquetaExtremos = new JLabel("Extremos libres -> Izquierda: -  |  Derecha: -");
        etiquetaExtremos.setFont(FUENTE_NEGRITA);
        etiquetaExtremos.setForeground(COLOR_TEXTO_SUAVE);

        panelMesaFichas = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 22));
        panelMesaFichas.setBackground(COLOR_MESA_TAPETE);

        JScrollPane scrollMesa = new JScrollPane(panelMesaFichas);
        scrollMesa.setBorder(new LineBorder(COLOR_BORDE, 1, true));
        scrollMesa.getViewport().setBackground(COLOR_MESA_TAPETE);

        JPanel panelLateralPozo = new JPanel(new BorderLayout(6, 6));
        panelLateralPozo.setPreferredSize(new Dimension(132, 0));
        panelLateralPozo.setBackground(COLOR_FONDO_APP);

        panelLateralPozo.setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createTitledBorder(

                        new LineBorder(COLOR_BORDE, 1, true),
                        "Pozo",
                        0,
                        0,
                        FUENTE_NEGRITA,
                        COLOR_TEXTO
                ),
                new EmptyBorder(6, 6, 6, 6)
        ));

        panelPozoFichas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelPozoFichas.setBackground(COLOR_FONDO_APP);

        JPanel contenedorAlineadoPozo = new JPanel(new BorderLayout());
        contenedorAlineadoPozo.setBackground(COLOR_FONDO_APP);
        contenedorAlineadoPozo.add(panelPozoFichas, BorderLayout.NORTH);

        JScrollPane scrollPozo = new JScrollPane(contenedorAlineadoPozo);

        scrollPozo.setBorder(null);
        scrollPozo.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPozo.getViewport().setBackground(COLOR_FONDO_APP);
        panelLateralPozo.add(scrollPozo, BorderLayout.CENTER);

        panelCentro.add(etiquetaExtremos, BorderLayout.NORTH);
        panelCentro.add(scrollMesa, BorderLayout.CENTER);
        panelCentro.add(panelLateralPozo, BorderLayout.EAST);

        JPanel panelInferior = new JPanel(new BorderLayout(8, 8));
        panelInferior.setBackground(COLOR_FONDO_APP);

        JPanel panelMano = new JPanel(new BorderLayout(6, 6));
        panelMano.setBackground(COLOR_PANEL);

        panelMano.setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createTitledBorder(

                        new LineBorder(COLOR_BORDE, 1, true),
                        "Tu mano (clic en una ficha para jugar)",
                        0,
                        0,
                        FUENTE_NEGRITA,
                        COLOR_TEXTO
                ),
                new EmptyBorder(8, 10, 8, 10)
        ));

        panelManoFichas = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panelManoFichas.setBackground(COLOR_FONDO_APP);

        JScrollPane scrollMano = new JScrollPane(panelManoFichas);
        scrollMano.setPreferredSize(new Dimension(0, 112));
        scrollMano.setBorder(new LineBorder(COLOR_BORDE, 1, true));
        scrollMano.getViewport().setBackground(COLOR_FONDO_APP);
        panelMano.add(scrollMano, BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        panelAcciones.setBackground(COLOR_PANEL);

        panelAcciones.setBorder(BorderFactory.createCompoundBorder(

                new LineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));

        botonRobar = crearBotonAccion("Robar ficha", COLOR_BOTON_ACCION);
        botonSiguienteRonda = crearBotonAccion("Siguiente ronda", COLOR_BOTON_ACCION);
        botonEstado = crearBotonAccion("Ver estado", COLOR_BOTON_SECUNDARIO);
        botonGuardar = crearBotonAccion("Guardar", COLOR_BOTON_SECUNDARIO);
        botonCargar = crearBotonAccion("Cargar", COLOR_BOTON_SECUNDARIO);
        botonTop5 = crearBotonAccion("Top 5", COLOR_BOTON_SECUNDARIO);

        botonRobar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (controlador != null) {
                    controlador.robarFicha();
                }
            }
        });

        botonSiguienteRonda.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (controlador != null) {
                    controlador.iniciarSiguienteRonda();
                }
            }
        });

        botonEstado.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (controlador != null) {
                    controlador.solicitarEstado();
                }
            }
        });

        botonGuardar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (controlador != null) {

                    String nombre = mostrarDialogoEntrada(

                            "Nombre del archivo para guardar (vacio = por defecto):",
                            "Guardar partida"

                    );
                    if (nombre != null) {
                        controlador.guardarPartida(nombre.trim());
                    }
                }
            }
        });

        botonCargar.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (controlador != null) {

                    String nombre = mostrarDialogoEntrada(
                            "Nombre del archivo a cargar (vacio = por defecto):",
                            "Cargar partida"
                    );

                    if (nombre != null) {
                        controlador.cargarPartida(nombre.trim());
                    }
                }
            }
        });

        botonTop5.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (controlador != null) {
                    controlador.mostrarTop5();
                }
            }
        });

        panelAcciones.add(botonRobar);
        panelAcciones.add(botonSiguienteRonda);
        panelAcciones.add(botonEstado);
        panelAcciones.add(botonGuardar);
        panelAcciones.add(botonCargar);
        panelAcciones.add(botonTop5);

        areaLog = new JTextArea(5, 40);

        areaLog.setEditable(false);
        areaLog.setFont(FUENTE_LOG);
        areaLog.setBackground(COLOR_LOG_FONDO);
        areaLog.setForeground(COLOR_TEXTO);
        areaLog.setCaretColor(COLOR_TEXTO);

        areaLog.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane scrollLog = new JScrollPane(areaLog);

        scrollLog.setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createTitledBorder(

                        new LineBorder(COLOR_BORDE, 1, true),
                        "Eventos y registro",
                        0,
                        0,
                        FUENTE_NEGRITA,
                        COLOR_TEXTO
                ),
                new EmptyBorder(4, 4, 4, 4)
        ));
        scrollLog.getViewport().setBackground(COLOR_LOG_FONDO);

        panelInferior.add(panelMano, BorderLayout.NORTH);
        panelInferior.add(panelAcciones, BorderLayout.CENTER);
        panelInferior.add(scrollLog, BorderLayout.SOUTH);

        contenedorPrincipal.add(panelSuperior, BorderLayout.NORTH);
        contenedorPrincipal.add(panelCentro, BorderLayout.CENTER);
        contenedorPrincipal.add(panelInferior, BorderLayout.SOUTH);

        ventana.setContentPane(contenedorPrincipal);
    }

    private JLabel crearEtiquetaInfo(String texto) {

        JLabel label = new JLabel(texto);

        label.setFont(FUENTE_NEGRITA);
        label.setForeground(COLOR_TEXTO);

        return label;
    }

    private JButton crearBotonAccion(String texto, Color colorFondo) {

        JButton boton = new JButton(texto);

        boton.setFont(FUENTE_NEGRITA);
        boton.setBackground(colorFondo);
        boton.setForeground(COLOR_TEXTO);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        boton.setBorder(BorderFactory.createCompoundBorder(

                new LineBorder(colorFondo.brighter(), 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return boton;
    }

    private JComponent crearFichaDorso(Color fondo, Color detalle, int ancho, int alto) {

        final Dimension tamanoFijo = new Dimension(ancho, alto);

        JPanel dorso = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(fondo);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 7, 7);

                g2.setColor(detalle);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, w - 2, h - 2, 7, 7);
                g2.drawRoundRect(4, 4, w - 8, h - 8, 4, 4);

                int mitadX = w / 2;
                g2.drawLine(mitadX, 5, mitadX, h - 5);

                g2.dispose();
            }
        };
        dorso.setOpaque(false);

        dorso.setPreferredSize(tamanoFijo);
        dorso.setMinimumSize(tamanoFijo);
        dorso.setMaximumSize(tamanoFijo);

        return dorso;
    }

    private JComponent crearComponenteFicha(

            final Ficha ficha,
            final boolean interactiva,
            final boolean vertical
    ) {
        JPanel componenteFicha = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                Color fondo;
                if (interactiva) {
                    fondo = COLOR_FICHA_FONDO;
                } else {
                    fondo = COLOR_FICHA_MESA;
                }

                g2.setColor(fondo);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 10, 10);

                g2.setColor(new Color(45, 52, 50));
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawRoundRect(1, 1, w - 2, h - 2, 10, 10);

                int margenX = 6;
                int margenY = 6;

                if (vertical) {

                    int centroY = h / 2;
                    g2.setStroke(new BasicStroke(1.6f));
                    g2.drawLine(7, centroY, w - 7, centroY);

                    int anchoMitad = w - (margenX * 2);
                    int altoMitad = centroY - margenY;

                    dibujarPuntosMitad(g2, ficha.getLadoIzquierdo(), margenX, margenY, anchoMitad, altoMitad);
                    dibujarPuntosMitad(g2, ficha.getLadoDerecho(), margenX, centroY + margenY, anchoMitad, altoMitad);

                } else {

                    int centroX = w / 2;
                    g2.setStroke(new BasicStroke(1.6f));
                    g2.drawLine(centroX, 7, centroX, h - 7);

                    int anchoMitad = centroX - margenX;
                    int altoMitad = h - (margenY * 2);

                    dibujarPuntosMitad(g2, ficha.getLadoIzquierdo(), margenX, margenY, anchoMitad, altoMitad);
                    dibujarPuntosMitad(g2, ficha.getLadoDerecho(), centroX + margenX, margenY, anchoMitad, altoMitad);
                }

                g2.dispose();
            }
        };

        componenteFicha.setOpaque(false);
        Dimension tamano;

        if (interactiva) {

            tamano = new Dimension(112, 56);
            componenteFicha.setCursor(new Cursor(Cursor.HAND_CURSOR));
            componenteFicha.addMouseListener(new MouseAdapter() {
                private boolean presionadoEnFicha = false;

                @Override
                public void mousePressed(MouseEvent e) {

                    if (SwingUtilities.isLeftMouseButton(e)) {
                        presionadoEnFicha = true;
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {

                    if (presionadoEnFicha && SwingUtilities.isLeftMouseButton(e)) {
                        presionadoEnFicha = false;

                        if (componenteFicha.contains(e.getPoint())) {
                            alSeleccionarFicha(ficha);
                        }
                    } else {
                        presionadoEnFicha = false;
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    presionadoEnFicha = false;
                }
            });
        } else if (vertical) {
            tamano = new Dimension(58, 104);
        } else {
            tamano = new Dimension(104, 58);
        }

        componenteFicha.setPreferredSize(tamano);
        componenteFicha.setMinimumSize(tamano);
        componenteFicha.setMaximumSize(tamano);

        return componenteFicha;
    }

    private void dibujarPuntosMitad(Graphics2D g2, int valor, int x, int y, int ancho, int alto) {

        if (valor <= 0) {
            return;
        }

        g2.setColor(COLOR_PUNTO);
        int radio = 3;
        int diametro = radio * 2;

        int colIzq = x + (ancho / 4) - radio;
        int colCentro = x + (ancho / 2) - radio;
        int colDer = x + ((ancho * 3) / 4) - radio;

        int filaSup = y + (alto / 4) - radio;
        int filaCentro = y + (alto / 2) - radio;
        int filaInf = y + ((alto * 3) / 4) - radio;

        if (valor == 1) {

            g2.fillOval(colCentro, filaCentro, diametro, diametro);
        } else if (valor == 2) {

            g2.fillOval(colIzq, filaSup, diametro, diametro);
            g2.fillOval(colDer, filaInf, diametro, diametro);
        } else if (valor == 3) {

            g2.fillOval(colIzq, filaSup, diametro, diametro);
            g2.fillOval(colCentro, filaCentro, diametro, diametro);
            g2.fillOval(colDer, filaInf, diametro, diametro);
        } else if (valor == 4) {

            g2.fillOval(colIzq, filaSup, diametro, diametro);
            g2.fillOval(colDer, filaSup, diametro, diametro);
            g2.fillOval(colIzq, filaInf, diametro, diametro);
            g2.fillOval(colDer, filaInf, diametro, diametro);
        } else if (valor == 5) {

            g2.fillOval(colIzq, filaSup, diametro, diametro);
            g2.fillOval(colDer, filaSup, diametro, diametro);
            g2.fillOval(colCentro, filaCentro, diametro, diametro);
            g2.fillOval(colIzq, filaInf, diametro, diametro);
            g2.fillOval(colDer, filaInf, diametro, diametro);
        } else if (valor == 6) {

            g2.fillOval(colIzq, filaSup, diametro, diametro);
            g2.fillOval(colDer, filaSup, diametro, diametro);
            g2.fillOval(colIzq, filaCentro, diametro, diametro);
            g2.fillOval(colDer, filaCentro, diametro, diametro);
            g2.fillOval(colIzq, filaInf, diametro, diametro);
            g2.fillOval(colDer, filaInf, diametro, diametro);
        }
    }

    private void redibujarDorsoRival() {

        panelRivalFichas.removeAll();

        if (cantidadFichasRivalActual <= 0) {

            JLabel sinFichas = crearEtiquetaInfo("El rival no tiene fichas en mano.");

            sinFichas.setForeground(COLOR_TEXTO_SUAVE);
            panelRivalFichas.add(sinFichas);

        } else {

            for (int i = 0; i < cantidadFichasRivalActual; i++) {

                panelRivalFichas.add(crearFichaDorso(COLOR_DORSO_FICHA, COLOR_DORSO_RIVAL_DETALLE, 46, 26));
            }
        }

        panelRivalFichas.revalidate();
        panelRivalFichas.repaint();
    }

    private void redibujarPozo() {

        panelPozoFichas.removeAll();

        int totalElementos = 0;

        if (cantidadFichasPozoActual <= 0) {

            JLabel vacio = crearEtiquetaInfo("Vacio");
            vacio.setForeground(COLOR_TEXTO_SUAVE);
            panelPozoFichas.add(vacio);
            totalElementos = 1;

        } else {

            int visibles = cantidadFichasPozoActual;

            if (visibles > MAX_FICHAS_POZO_VISIBLES) {
                visibles = MAX_FICHAS_POZO_VISIBLES;
            }

            for (int i = 0; i < visibles; i++) {
                panelPozoFichas.add(crearFichaDorso(COLOR_DORSO_POZO, COLOR_DORSO_DETALLE, 46, 26));
            }

            totalElementos = visibles;

            int restantes = cantidadFichasPozoActual - visibles;

            if (restantes > 0) {

                JLabel extra = crearEtiquetaInfo("+" + restantes);
                extra.setForeground(COLOR_TEXTO_SUAVE);
                panelPozoFichas.add(extra);
                totalElementos++;
            }
        }

        int columnas = 2;
        int filas = (totalElementos + columnas - 1) / columnas;

        if (filas < 1) {
            filas = 1;
        }

        int altoFila = 26 + 8;
        int altoCalculado = (filas * altoFila) + 16;
        Dimension tamanoPozo = new Dimension(112, altoCalculado);
        panelPozoFichas.setPreferredSize(tamanoPozo);

        panelPozoFichas.revalidate();
        panelPozoFichas.repaint();
    }

    private void actualizarEstadoRonda(String turnoActual) {

        if (turnoActual != null && !turnoActual.isBlank()) {

            boolean esMiTurno = false;

            if (controlador != null) {
                esMiTurno = controlador.esMiTurno();
            }

            if (esMiTurno) {
                etiquetaEstadoRonda.setText("Estado: Ronda en curso — ¡Es tu turno!");

            } else {
                etiquetaEstadoRonda.setText("Estado: Ronda en curso — Turno de " + turnoActual);
            }
            etiquetaEstadoRonda.setForeground(COLOR_ESTADO_ACTIVO);

        } else {
            etiquetaEstadoRonda.setText("Estado: Sin ronda activa / Esperando");
            etiquetaEstadoRonda.setForeground(COLOR_ESTADO_ESPERA);
        }
    }

    private String mostrarDialogoEntrada(String mensaje, String titulo) {

        Component padre = null;

        if (ventana != null && ventana.isShowing()) {
            padre = ventana;
        }
        return JOptionPane.showInputDialog(padre, mensaje, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private void traerAlFrente() {

        if (ventana != null) {

            ventana.setAlwaysOnTop(true);
            ventana.toFront();
            ventana.requestFocus();
            ventana.setAlwaysOnTop(false);
        }
    }

    private void ejecutarEnUI(Runnable tarea) {

        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();

        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    private void alSeleccionarFicha(final Ficha ficha) {

        if (controlador == null || ficha == null) {
            return;
        }

        boolean mesaEstaVacia = true;
        if (ultimaMesa != null && !ultimaMesa.estaVacia()) {
            mesaEstaVacia = false;
        }

        if (mesaEstaVacia) {
            controlador.jugarFicha(ficha.getLadoIzquierdo(), ficha.getLadoDerecho(), null);
            return;
        }

        Object[] opciones = {"IZQUIERDA", "DERECHA"};

        int seleccion = JOptionPane.showOptionDialog(

                ventana,
                "¿En que extremo queres colocar la ficha " + ficha + "?",
                "Elegir extremo",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (seleccion == 0) {
            controlador.jugarFicha(ficha.getLadoIzquierdo(), ficha.getLadoDerecho(), Extremo.IZQUIERDA);

        } else if (seleccion == 1) {
            controlador.jugarFicha(ficha.getLadoIzquierdo(), ficha.getLadoDerecho(), Extremo.DERECHA);
        }
    }

    private void redibujarMesa() {

        panelMesaFichas.removeAll();
        panelMesaFichas.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 14));
        panelMesaFichas.setPreferredSize(null);

        if (ultimaMesa == null || ultimaMesa.getFichasColocadas().isEmpty()) {
            etiquetaExtremos.setText("Extremos libres -> Izquierda: -  |  Derecha: -");
            JLabel vacia = crearEtiquetaInfo("Mesa vacia — elegi una ficha de tu mano para abrir la ronda.");
            vacia.setForeground(COLOR_TEXTO_SUAVE);
            panelMesaFichas.add(vacia);
        } else {
            String izqTexto = "-";
            String derTexto = "-";

            if (ultimaMesa.getExtremoIzquierdo() != null) {
                izqTexto = String.valueOf(ultimaMesa.getExtremoIzquierdo());
            }
            if (ultimaMesa.getExtremoDerecho() != null) {
                derTexto = String.valueOf(ultimaMesa.getExtremoDerecho());
            }

            etiquetaExtremos.setText("Extremos libres -> Izquierda: " + izqTexto + "  |  Derecha: " + derTexto);

            List<Ficha> fichas = ultimaMesa.getFichasColocadas();
            for (int i = 0; i < fichas.size(); i++) {
                Ficha f = fichas.get(i);
                boolean esDoble = (f.getLadoIzquierdo() == f.getLadoDerecho());
                panelMesaFichas.add(crearComponenteFicha(f, false, esDoble));
            }
        }

        panelMesaFichas.revalidate();
        panelMesaFichas.repaint();
    }

    private void redibujarMano() {

        panelManoFichas.removeAll();

        if (ultimaMano == null || ultimaMano.isEmpty()) {

            JLabel sinFichas = crearEtiquetaInfo("No tenes fichas en la mano.");
            sinFichas.setForeground(COLOR_TEXTO_SUAVE);
            panelManoFichas.add(sinFichas);

        } else {
            for (final Ficha f : ultimaMano) {
                panelManoFichas.add(crearComponenteFicha(f, true, false));
            }
        }

        panelManoFichas.revalidate();
        panelManoFichas.repaint();
    }

    @Override
    public void setControlador(ControladorDomino controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {

        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                if (controlador != null && !controlador.getNombreJugador().isBlank()) {
                    ventana.setTitle("Domino - Jugador: " + controlador.getNombreJugador());
                }

                ventana.setVisible(true);
                traerAlFrente();

                if (controlador != null) {
                    controlador.solicitarEstado();
                }
            }
        });
    }

    @Override
    public String solicitarNombreJugador() {

        JFrame dialogoAuxiliar = new JFrame();

        dialogoAuxiliar.setAlwaysOnTop(true);
        dialogoAuxiliar.setLocationRelativeTo(null);

        String nombre = JOptionPane.showInputDialog(

                dialogoAuxiliar,
                "Ingresa tu nombre de jugador:",
                "Conectar a partida",
                JOptionPane.QUESTION_MESSAGE
        );

        dialogoAuxiliar.dispose();

        if (nombre == null) {
            return "";
        }
        return nombre.trim();
    }

    @Override
    public void mostrarMensaje(final String mensaje) {

        if (mensaje == null || mensaje.isBlank()) {
            return;
        }
        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                areaLog.append(mensaje + "\n");
                areaLog.setCaretPosition(areaLog.getDocument().getLength());
            }
        });
    }

    @Override
    public void mostrarError(final String error) {

        if (error == null || error.isBlank()) {
            return;
        }
        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                areaLog.append("[ERROR] " + error + "\n");
                areaLog.setCaretPosition(areaLog.getDocument().getLength());

                Component padre = null;

                if (ventana != null && ventana.isShowing()) {
                    padre = ventana;
                }
                JOptionPane.showMessageDialog(padre, error, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    @Override
    public void mostrarMarcador(

            final String turnoActual,
            final int puntosJugador,
            final int cantidadFichasRival,
            final int cantidadFichasPozo
    ) {
        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                String turnoTexto = "-";

                if (turnoActual != null && !turnoActual.isBlank()) {
                    turnoTexto = turnoActual;
                }

                etiquetaTurno.setText("Turno: " + turnoTexto);
                etiquetaPuntos.setText("Puntos: " + puntosJugador);
                etiquetaRivalTexto.setText("Rival: " + cantidadFichasRival + " fichas");
                etiquetaPozo.setText("Pozo: " + cantidadFichasPozo + " fichas");

                actualizarEstadoRonda(turnoActual);

                if (cantidadFichasRival < 0) {
                    cantidadFichasRivalActual = 0;

                } else {
                    cantidadFichasRivalActual = cantidadFichasRival;
                }
                redibujarDorsoRival();

                if (cantidadFichasPozo < 0) {
                    cantidadFichasPozoActual = 0;

                } else {
                    cantidadFichasPozoActual = cantidadFichasPozo;
                }
                redibujarPozo();
            }
        });
    }

    @Override
    public void mostrarMano(final List<Ficha> manoJugador) {

        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                if (manoJugador == null) {
                    ultimaMano = Collections.emptyList();

                } else {
                    ultimaMano = manoJugador;
                }
                redibujarMano();
            }
        });
    }

    @Override
    public void mostrarMesa(final EstadoMesaDTO estadoMesa) {

        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                ultimaMesa = estadoMesa;
                redibujarMesa();
            }
        });
    }

    @Override
    public void mostrarFinRonda(final ResultadoRondaDTO resultadoRonda) {

        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                if (resultadoRonda != null) {

                    areaLog.append("\n*** RONDA TERMINADA ***\n" + resultadoRonda + "\n");
                    areaLog.setCaretPosition(areaLog.getDocument().getLength());

                    traerAlFrente();
                    JOptionPane.showMessageDialog(

                            ventana,
                            resultadoRonda.toString(),
                            "Fin de ronda",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });
    }

    @Override
    public void mostrarFinPartida(final ResultadoPartidaDTO resultadoPartida) {

        ejecutarEnUI(new Runnable() {

            @Override
            public void run() {

                if (resultadoPartida != null) {

                    areaLog.append("\n*** PARTIDA TERMINADA ***\n" + resultadoPartida + "\n");
                    areaLog.setCaretPosition(areaLog.getDocument().getLength());

                    traerAlFrente();
                    JOptionPane.showMessageDialog(

                            ventana,
                            resultadoPartida.toString(),
                            "Fin de partida",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });
    }

}
