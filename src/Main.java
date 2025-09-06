import javax.swing.SwingUtilities;
import gui.AnalizadorGUI1;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnalizadorGUI1().setVisible(true));
    }
}