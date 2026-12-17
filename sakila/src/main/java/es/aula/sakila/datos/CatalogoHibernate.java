package es.aula.sakila.datos;

import es.aula.sakila.datos.Datos.*;
import es.aula.sakila.modelo.Categoria;
import es.aula.sakila.modelo.Pelicula;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CatalogoHibernate implements Catalogo {

    private final EntityManagerFactory emf;

    public CatalogoHibernate(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Opcion> listarCategorias() {
        EntityManager em = emf.createEntityManager();
        try {
            String hql = "SELECT c FROM Categoria c ORDER BY c.nombre ASC, c.id ASC";
            List<Categoria> categorias = em.createQuery(hql, Categoria.class).getResultList();

            List<Opcion> opciones = new ArrayList<>();
            for (Categoria c : categorias) {
                opciones.add(new Opcion(c.getId(), c.getNombre()));
            }
            return opciones;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Fila> buscar(Integer categoriaId) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Pelicula> peliculas;

            if (categoriaId == null) {
                String hql = "SELECT p FROM Pelicula p " +
                        "JOIN FETCH p.idioma " +
                        "ORDER BY p.titulo ASC, p.id ASC";
                peliculas = em.createQuery(hql, Pelicula.class).getResultList();
            } else {
                String hql = "SELECT DISTINCT p FROM Pelicula p " +
                        "JOIN FETCH p.idioma " +
                        "JOIN p.categorias c " +
                        "WHERE c.id = :catId " +
                        "ORDER BY p.titulo ASC, p.id ASC";
                peliculas = em.createQuery(hql, Pelicula.class)
                        .setParameter("catId", categoriaId)
                        .getResultList();
            }

            List<Fila> filas = new ArrayList<>();
            for (Pelicula p : peliculas) {
                filas.add(new Fila(
                        p.getId(),
                        p.getTitulo(),
                        p.getIdioma().getNombre(),
                        p.getTarifa()));
            }
            return filas;
        } finally {
            em.close();
        }
    }

    @Override
    public Detalle cargar(int peliculaId) {
        EntityManager em = emf.createEntityManager();
        try {
            Pelicula p = em.find(Pelicula.class, peliculaId);
            if (p == null) {
                throw new IllegalArgumentException("No existe ninguna película con ID " + peliculaId + ".");
            }

            String nombreIdioma = p.getIdioma().getNombre();

            List<Opcion> categoriasDetalle = new ArrayList<>();
            for (Categoria c : p.getCategorias()) {
                categoriasDetalle.add(new Opcion(c.getId(), c.getNombre()));
            }

            categoriasDetalle.sort(
                    Comparator.comparing(Opcion::getNombre)
                            .thenComparingInt(Opcion::getId));

            return new Detalle(
                    p.getId(),
                    p.getTitulo(),
                    nombreIdioma,
                    p.getTarifa(),
                    p.getDiasAlquiler(),
                    categoriasDetalle);
        } finally {
            em.close();
        }
    }

    @Override
    public void guardar(Cambios cambios) {
        Validacion.comprobar(cambios);

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Pelicula pelicula = em.find(Pelicula.class, cambios.getPeliculaId());
            if (pelicula == null) {
                throw new IllegalArgumentException("La película con ID " + cambios.getPeliculaId() + " no existe.");
            }

            if (cambios.getCategoriaId() != null) {
                Categoria nuevaCat = em.find(Categoria.class, cambios.getCategoriaId());
                if (nuevaCat == null) {
                    throw new IllegalArgumentException("La categoría seleccionada no existe.");
                }

                for (Categoria existente : pelicula.getCategorias()) {
                    if (existente.getId().equals(nuevaCat.getId())) {
                        throw new IllegalArgumentException(
                                "La película ya tiene asignada la categoría '" + nuevaCat.getNombre() + "'.");
                    }
                }

                pelicula.getCategorias().add(nuevaCat);
            }

            pelicula.setTarifa(cambios.getTarifa());
            pelicula.setDiasAlquiler(cambios.getDias());

            tx.commit();

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}