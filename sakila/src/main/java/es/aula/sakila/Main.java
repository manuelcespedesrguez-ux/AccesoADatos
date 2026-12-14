package es.aula.sakila;

import es.aula.sakila.datos.Catalogo;
import es.aula.sakila.datos.CatalogoHibernate;
import es.aula.sakila.ui.Ventana;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        EntityManagerFactory emf;
        try {
            emf = Persistence.createEntityManagerFactory("sakilaPU");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo conectar con la base de datos Sakila.\nRevisa MySQL y persistence.xml:\n"
                            + e.getMessage(),
                    "Error de conexión",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (emf.isOpen()) {
                emf.close();
            }
        }));

        Catalogo catalogo = new CatalogoHibernate(emf);

        SwingUtilities.invokeLater(() -> new Ventana(catalogo));
    }
}