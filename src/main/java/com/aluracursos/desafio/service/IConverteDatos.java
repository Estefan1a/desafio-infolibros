package com.aluracursos.desafio.service;

public interface IConverteDatos {
    <T> T obtenerDatos(String json, Class<T> clase);

}
