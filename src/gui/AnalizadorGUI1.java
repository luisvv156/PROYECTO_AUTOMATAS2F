package gui;

import semantic.SemanticAnalyzer;
import semantic.Simbolo;
import semantic.TablaSimbolos;
import parser.AnalizadorSemanticoAvanzado;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class AnalizadorGUI1 extends JFrame {
    private final JTextArea entradaCodigo;
    private final JTextArea salidaResultados;
    private final JTextArea tablaSimbolosArea;
    private final SemanticAnalyzer semantic;
    private final AnalizadorSemanticoAvanzado analizador;

    public AnalizadorGUI1() {
        setTitle("Analizador Semántico — Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setLocationRelativeTo(null);

        entradaCodigo = new JTextArea();
        entradaCodigo.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        entradaCodigo.setLineWrap(true);
        entradaCodigo.setWrapStyleWord(true);

        salidaResultados = new JTextArea();
        salidaResultados.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        salidaResultados.setEditable(false);
        salidaResultados.setLineWrap(true);
        salidaResultados.setWrapStyleWord(true);

        tablaSimbolosArea = new JTextArea();
        tablaSimbolosArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        tablaSimbolosArea.setEditable(false);

        semantic = new SemanticAnalyzer();
        analizador = new AnalizadorSemanticoAvanzado(semantic);

        // Toolbar
        JButton abrirArchivoBtn = new JButton("Abrir archivo");
        abrirArchivoBtn.addActionListener(this::abrirArchivo);
        JButton analizarBtn = new JButton("Analizar");
        analizarBtn.addActionListener(this::analizarCodigo);
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.add(abrirArchivoBtn);
        toolBar.addSeparator();
        toolBar.add(analizarBtn);

        // Tabs salida
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Resultados", new JScrollPane(salidaResultados));
        tabs.addTab("Tabla de Símbolos", new JScrollPane(tablaSimbolosArea));

        // Split
        JScrollPane scrollEntrada = new JScrollPane(entradaCodigo);
        scrollEntrada.setBorder(BorderFactory.createTitledBorder("Código fuente"));
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollEntrada, tabs);
        splitPane.setResizeWeight(0.55);

        setLayout(new BorderLayout(8, 8));
        add(toolBar, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private void analizarCodigo(ActionEvent e) {
        semantic.reiniciar();
        String codigo = entradaCodigo.getText();
        salidaResultados.setText("");
        tablaSimbolosArea.setText("");

        List<String> errores = analizador.analizar(codigo);
        if (errores.isEmpty()) {
            salidaResultados.append("Análisis completado sin errores.\n");
        } else {
            salidaResultados.append("--- Errores encontrados ---\n");
            errores.forEach(err -> salidaResultados.append(err + "\n"));
        }

        // Pintar tabla de símbolos extendida
        List<TablaSimbolos.SimboloConAmbito> simbolos = semantic.obtenerSimbolosConAmbito();
        if (simbolos.isEmpty()) {
            tablaSimbolosArea.append("Tabla de símbolos vacía.\n");
        } else {
            tablaSimbolosArea.append(String.format("%-20s %-20s %-8s %-20s %-30s%n",
                    "Nombre", "Tipo", "Función", "Ámbito", "Parámetros"));
            tablaSimbolosArea.append("---------------------------------------------------------------------------------\n");
            for (TablaSimbolos.SimboloConAmbito sca : simbolos) {
                Simbolo s = sca.getSimbolo();
                String nombre = s.getNombre();
                String tipo = s.getTipo().toString();
                String funcion = s.esFuncion() ? "Sí" : "No";
                String ambito = sca.getAmbito();
                String params = s.esFuncion() ? String.valueOf(s.getParametros()) : "";
                tablaSimbolosArea.append(String.format("%-20s %-20s %-8s %-20s %-30s%n",
                        nombre, tipo, funcion, ambito, params));
            }
        }
    }

    private void abrirArchivo(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos Java o texto", "java", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                entradaCodigo.setText("");
                String line;
                while ((line = br.readLine()) != null) {
                    entradaCodigo.append(line + "\n");
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al leer: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}