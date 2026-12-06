import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.List;

public class CrudContactos extends JFrame {
    private static final Path ARCHIVO = Paths.get("contactos.txt");
    private final JTextField txtNombre = new JTextField(15);
    private final JTextField txtTelefono = new JTextField(15);
    private final JTextArea salida = new JTextArea(10, 30);

    public CrudContactos() {
        super("CRUD de Contactos");
        setLayout(new BorderLayout(5, 5));

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("Nombre:"));   form.add(txtNombre);
        form.add(new JLabel("Teléfono:")); form.add(txtTelefono);

        JPanel botones = new JPanel();
        String[] nombres = {"Create", "Read", "Update", "Delete"};
        for (String n : nombres) {
            JButton b = new JButton(n);
            b.addActionListener(e -> accion(n));
            botones.add(b);
        }

        salida.setEditable(false);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(salida), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void accion(String op) {
        try {
            String nom = txtNombre.getText().trim();
            String tel = txtTelefono.getText().trim();
            List<String> lineas = Files.exists(ARCHIVO)
                    ? new ArrayList<>(Files.readAllLines(ARCHIVO)) : new ArrayList<>();
            int idx = -1;
            for (int i = 0; i < lineas.size(); i++)
                if (lineas.get(i).split(";")[0].equalsIgnoreCase(nom)) idx = i;

            switch (op) {
                case "Create" -> {
                    if (nom.isEmpty() || idx >= 0) { msg("Nombre vacío o ya existe"); return; }
                    lineas.add(nom + ";" + tel);
                    msg("Contacto creado");
                }
                case "Read" -> {
                    StringBuilder sb = new StringBuilder();
                    for (String l : lineas) sb.append(l.replace(";", "  |  ")).append("\n");
                    salida.setText(sb.toString());
                    return;
                }
                case "Update" -> {
                    if (idx < 0) { msg("No existe el contacto"); return; }
                    lineas.set(idx, nom + ";" + tel);
                    msg("Contacto actualizado");
                }
                case "Delete" -> {
                    if (idx < 0) { msg("No existe el contacto"); return; }
                    lineas.remove(idx);
                    msg("Contacto eliminado");
                }
            }
            Files.write(ARCHIVO, lineas);
        } catch (IOException ex) {
            msg("Error de archivo: " + ex.getMessage());
        }
    }

    private void msg(String m) { JOptionPane.showMessageDialog(this, m); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CrudContactos().setVisible(true));
    }
}
