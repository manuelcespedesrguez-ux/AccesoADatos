package es.aula.sakila.ui;

import es.aula.sakila.datos.Catalogo;
import java.awt.BorderLayout;
import javax.swing.JFrame;

public class Ventana extends JFrame {

    public Ventana(Catalogo catalogo) {
        super("EDITOR DE PELÍCULAS · SAKILA");
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 520);
        setLocationRelativeTo(null); 
       
        FormularioPeliculas formulario = new FormularioPeliculas(catalogo);
        setLayout(new BorderLayout());
        add(formulario, BorderLayout.CENTER);

        setVisible(true);
        formulario.iniciar();
    }
}