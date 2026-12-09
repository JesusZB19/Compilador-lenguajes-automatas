package com.proyecto.compilador;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;

import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Margen que muestra los números de línea junto al área de código.
 *
 * <p>Se coloca como cabecera de fila del {@code JScrollPane} que contiene el
 * texto: así sigue el desplazamiento vertical automáticamente y permanece fijo
 * cuando el código se desplaza horizontalmente. Usa la misma fuente que el área
 * de texto y la altura de fila de {@code FontMetrics.getHeight()}, de modo que
 * cada número queda alineado con su línea. El ancho se calcula para cuatro
 * dígitos y no cambia al escribir; la altura preferida crece con el número de
 * líneas para que la cabecera pueda desplazarse junto al código.</p>
 */
public class NumerosLinea extends JComponent {

    /** Serial requerido por {@link JComponent}. */
    private static final long serialVersionUID = 1L;

    /** Cantidad de dígitos reservada para los números. */
    private static final int DIGITOS = 4;

    /** Espacio a cada lado del número, en píxeles. */
    private static final int RELLENO = 6;

    /** Color de los números. */
    private static final Color COLOR_NUMEROS = new Color(120, 120, 120);

    /** Área de texto a la que acompaña este margen. */
    private final JTextArea entrada;

    /** Misma fuente que usa el área de texto. */
    private final Font fuente;

    /** Ancho fijo del margen. */
    private final int ancho;

    /**
     * Crea el margen para un área de texto.
     *
     * @param entrada área de código; su fuente y su documento deben estar ya
     *                configurados antes de llamar a este constructor.
     */
    public NumerosLinea(JTextArea entrada) {
        this.entrada = entrada;
        this.fuente = entrada.getFont();
        setFont(fuente);
        setOpaque(true);
        setBackground(entrada.getBackground());

        FontMetrics metricas = getFontMetrics(fuente);
        StringBuilder ejemplo = new StringBuilder();
        for (int i = 0; i < DIGITOS; i++) {
            ejemplo.append('8');
        }
        this.ancho = metricas.stringWidth(ejemplo.toString()) + 2 * RELLENO;

        entrada.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizar();
            }
        });
    }

    /** Altura de una línea, igual que la usa {@code JTextArea}. */
    private int altoFila() {
        return getFontMetrics(fuente).getHeight();
    }

    /** Recalcula el tamaño de la vista y vuelve a dibujar los números. */
    private void actualizar() {
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int lineas = Math.max(1, entrada.getLineCount());
        int margen = entrada.getInsets().top + entrada.getInsets().bottom;
        return new Dimension(ancho, lineas * altoFila() + margen);
    }

    @Override
    public Dimension getMinimumSize() {
        int margen = entrada.getInsets().top + entrada.getInsets().bottom;
        return new Dimension(ancho, altoFila() + margen);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(fuente);
        g.setColor(COLOR_NUMEROS);

        FontMetrics metricas = g.getFontMetrics();
        int altoFila = altoFila();
        int ascenso = metricas.getAscent();
        int primerRenglon = entrada.getInsets().top;
        Rectangle visible = g.getClipBounds();
        int totalLineas = entrada.getLineCount();

        for (int numero = 1; numero <= totalLineas; numero++) {
            int y = primerRenglon + (numero - 1) * altoFila + ascenso;
            if (visible != null && y < visible.y - altoFila) {
                continue;
            }
            if (visible != null && y > visible.y + visible.height) {
                break;
            }
            String texto = Integer.toString(numero);
            g.drawString(texto, ancho - RELLENO - metricas.stringWidth(texto), y);
        }
    }
}
