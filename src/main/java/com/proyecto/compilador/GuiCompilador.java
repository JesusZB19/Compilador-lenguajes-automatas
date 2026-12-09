package com.proyecto.compilador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Interfaz gráfica para analizar un fuente escrito por el usuario.
 *
 * <p>El panel izquierdo es editable y muestra los números de línea en un
 * margen; el derecho muestra los mensajes de la prueba: errores léxicos,
 * errores sintácticos, estado de cada etapa y, si se solicita, la tabla de
 * tokens. El análisis corre fuera del hilo de la interfaz para que la ventana
 * no se congele.</p>
 */
public class GuiCompilador extends JFrame {

    /** Serial requerido por {@link JFrame}. */
    private static final long serialVersionUID = 1L;

    /** Texto fuente introducido por el usuario. */
    private final JTextArea entrada = new JTextArea();

    /** Mensajes producidos por el análisis. */
    private final JTextArea salida = new JTextArea();

    /** Inicia la prueba con la configuración actual. */
    private final JButton botonProbar = new JButton("Probar");

    /** Determina si se muestra la tabla de tokens en la prueba. */
    private final JCheckBox casillaTabla = new JCheckBox("Mostrar tabla de tokens");

    /** Breve estado de la última prueba. */
    private final JLabel estado = new JLabel("Listo.");

    /** Crea y muestra la ventana. Debe llamarse en el hilo de la interfaz. */
    public GuiCompilador() {
        super("Compilador — análisis léxico y sintáctico");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        construirInterfaz();
        setVisible(true);
        SwingUtilities.invokeLater(entrada::requestFocusInWindow);
    }

    /** Arma los componentes y sus oyentes. */
    private void construirInterfaz() {
        Font fuente = new Font(Font.MONOSPACED, Font.PLAIN, 13);
        entrada.setFont(fuente);
        salida.setFont(fuente);
        salida.setEditable(false);

        JScrollPane panelEntrada = new JScrollPane(entrada);
        panelEntrada.setRowHeaderView(new NumerosLinea(entrada));
        // El blitting por defecto de JViewport copia píxeles al desplazarse y
        // termina deformando los números dibujados a mano. Solo la cabecera
        // necesita redibujarse por completo; el código mantiene el modo rápido.
        panelEntrada.getRowHeader().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        panelEntrada.setBorder(BorderFactory.createTitledBorder("Código fuente"));
        JScrollPane panelSalida = new JScrollPane(salida);
        panelSalida.setBorder(BorderFactory.createTitledBorder("Resultado"));

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                panelEntrada, panelSalida);
        division.setResizeWeight(0.5);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(botonProbar);
        controles.add(casillaTabla);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pie.add(estado);

        setLayout(new BorderLayout());
        add(controles, BorderLayout.NORTH);
        add(division, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);

        botonProbar.addActionListener(e -> probar());
    }

    /** Lanza una nueva prueba con el texto y la opción actuales. */
    private void probar() {
        String texto = entrada.getText();
        boolean conTabla = casillaTabla.isSelected();

        salida.setText("");
        estado.setText("Analizando...");
        botonProbar.setEnabled(false);
        casillaTabla.setEnabled(false);

        StringBuilder resultado = new StringBuilder();
        Consumer<String> escribir = linea -> resultado.append(linea).append(System.lineSeparator());

        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return AnalizadorTexto.analizar(texto, conTabla, escribir, escribir);
            }

            @Override
            protected void done() {
                try {
                    int codigo = get();
                    salida.setText(resultado.toString());
                    estado.setText(codigo == AnalizadorTexto.EXITO
                            ? "Análisis correcto."
                            : "Se encontraron errores.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    salida.setText("Análisis interrumpido.");
                } catch (ExecutionException e) {
                    salida.setText("Error durante el análisis: " + e.getCause().getMessage());
                } finally {
                    botonProbar.setEnabled(true);
                    casillaTabla.setEnabled(true);
                }
            }
        }.execute();
    }
}
