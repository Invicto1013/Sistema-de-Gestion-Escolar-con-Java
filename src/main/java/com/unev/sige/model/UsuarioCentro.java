package com.unev.sige.model;

/** Una persona y el centro al que pertenece (el principal si nunca se le asignó otro). */
public record UsuarioCentro(int idUsuario, String nombre, String rol, int idCentro, String centro) { }
