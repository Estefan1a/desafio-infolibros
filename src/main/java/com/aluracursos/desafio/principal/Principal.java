package com.aluracursos.desafio.principal;

import com.aluracursos.desafio.model.Datos;
import com.aluracursos.desafio.model.DatosLibros;
import com.aluracursos.desafio.service.ConsumoAPI;
import com.aluracursos.desafio.service.ConvierteDatos;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/";
    private ConsumoAPI consumoApi=new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();

    Scanner teclado = new Scanner(System.in);

    public void muestraElMenu(){

        var json = consumoApi.obtenerDatos(URL_BASE);
        System.out.println(json);
        var datos= conversor.obtenerDatos(json, Datos.class);
        System.out.println(datos);

        //TOP 10 LIBROS MÁS DESCARGADOS
        System.out.println("TOP 10 LIBROS MÁS DESCARGADOS");
        datos.resultados().stream()
                .sorted(Comparator.comparing(DatosLibros::numeroDeDescargas).reversed())
                .limit(10)
                .map(l -> l.titulo().toUpperCase())
                .forEach(System.out::println);

        //BUSQUEDA DE LIBROS POR NOMNBRE
        System.out.println("Ingrese el nombre del titulo que deseas buscar");
        var tituloLibro = teclado.nextLine();
        json = consumoApi.obtenerDatos(URL_BASE+ "?search="+tituloLibro.replace(" ","+"));
        var datosBusqueda = conversor.obtenerDatos(json,Datos.class);
        Optional<DatosLibros> libroBuscado = datosBusqueda.resultados().stream()
                .filter(t->t.titulo().toUpperCase().contains(tituloLibro.toUpperCase()))
                .findFirst();
        if(libroBuscado.isPresent()){
            System.out.println("Libro encontrado");
            System.out.println(libroBuscado.get());
        }else {
            System.out.println("Libro no encontrado");
        }

        //TRABAJANDO CON ESTADÍSTICAS
        DoubleSummaryStatistics est = datos.resultados().stream()
                .filter(d -> d.numeroDeDescargas() > 0)
                .collect(Collectors.summarizingDouble(DatosLibros::numeroDeDescargas));
        System.out.println("Cantidad media de descargas: "+ est.getAverage());
        System.out.println("Cntidad máxima de descargas: "+ est.getMax());
        System.out.println("Cantidad mínima de descargas: "+ est.getMin());
        System.out.println("Cantidad de registros evaluados para calcular las estadísticas: "+ est.getCount());






    }
}
