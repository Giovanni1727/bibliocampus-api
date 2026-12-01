package com.labajos.bibliocampus_api.servicios;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import com.labajos.bibliocampus_api.dto.LibroSolicitud;
import com.labajos.bibliocampus_api.modelos.Libro;
import com.labajos.bibliocampus_api.repositorio.LibroRepositorio;

@Service 
public class LibroServicio {
    private final LibroRepositorio libroRepositorio;

    public LibroServicio(LibroRepositorio instancia){
        this.libroRepositorio = instancia;
    }
    
    // Regla: no se repite la combinacion titulo mas autor (409)
    public Libro crearLibro(LibroSolicitud datosLibro){
        // Validacion
        if(libroRepositorio.existsByTituloIgnoreCaseAndAutorIgnoreCase(datosLibro.titulo().trim(), datosLibro.autor().trim())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un libro con ese titulo y autor");
        }
        Libro libro = new Libro();
        copiarDatos(datosLibro, libro);
        return libroRepositorio.save(libro); // INSERT (el libro no tiene id esta se autogenera)
    }

     public Libro actualizarLibro(Long id, LibroSolicitud datos){
         // Paso 1: obtener el libro por id
        Libro libro = obtenerLibro(id);
        // 1.1 Validar si el titulo y el autor existen y el id es diferente
        if(libroRepositorio.existsByTituloIgnoreCaseAndAutorIgnoreCaseAndIdNot(datos.titulo().trim(), datos.autor().trim(), id)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro libro con ese titulo y autor");
        }
        // Paso 2 Copiar datos
        copiarDatos(datos, libro);
        // Paso 3 Grabar
        return libroRepositorio.save(libro); // UPDATE ya que el libro tiene ID
    }
    
    public void eliminarLibro(Long id){
        Libro libro = obtenerLibro(id);
        // Al implementar prestamos no deberiamos poder eliminar un libro que tiene prestamo
        // prestamoServicio.existsByLibroId(id);
        libroRepositorio.delete(libro);
    }


    private void copiarDatos(LibroSolicitud datos, Libro libro){
            libro.setTitulo(datos.titulo().trim());
            libro.setAutor(datos.autor().trim());
            libro.setCategoria(datos.categoria().trim());
            libro.setAnio(datos.anio());
            libro.setPortadaUrl(datos.portadaUrl() == null?"" : datos.portadaUrl());
            libro.setCopiasDisponibles(datos.copiasDisponibles());
    }

   

    public List<Libro> listarLibros(String q, List<String> categorias, boolean soloDisponibles, String orden){
       return libroRepositorio.buscarLibro(q, categorias, soloDisponibles, orden);

    }

    // Regla: Pedir un libro que no existe debería dar error 404
  
    public Libro obtenerLibro(long id){
        // Corrección: La flecha "->" va dentro del paréntesis de orElseThrow
        return libroRepositorio.findById(id).orElseThrow(() -> 
            new ResponseStatusException(HttpStatus.NOT_FOUND, "El libro no existe")
        );
    }


    public List<String> obtenerCategorias(){
        return libroRepositorio.obtenerCategorias();
    }


}