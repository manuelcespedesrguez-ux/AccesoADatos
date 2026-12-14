package es.aula.sakila.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "film")
public class Pelicula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "film_id")
    private Integer id;

    @Column(name = "title")
    private String titulo;

    @Column(name = "rental_rate")
    private BigDecimal tarifa;

    @Column(name = "rental_duration")
    private Integer diasAlquiler;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id") 
    private Idioma idioma;

    @ManyToMany
    @JoinTable(
        name = "film_category", 
        joinColumns = @JoinColumn(name = "film_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Categoria> categorias = new HashSet<>();

    public Pelicula() {
    }


    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public BigDecimal getTarifa() { return tarifa; }
    public void setTarifa(BigDecimal tarifa) { this.tarifa = tarifa; }

    public Integer getDiasAlquiler() { return diasAlquiler; }
    public void setDiasAlquiler(Integer diasAlquiler) { this.diasAlquiler = diasAlquiler; }

    public Idioma getIdioma() { return idioma; }
    public void setIdioma(Idioma idioma) { this.idioma = idioma; }

    public Set<Categoria> getCategorias() { return categorias; }
    public void setCategorias(Set<Categoria> categorias) { this.categorias = categorias; }
}