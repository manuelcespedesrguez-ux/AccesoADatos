package es.aula.sakila.modelo;

import jakarta.persistence.*;
@Entity 
@Table(name = "language") // 2. 
public class Idioma {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "language_id") 
    private Integer id;

    @Column(name = "name") 
    private String nombre;

    public Idioma() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}