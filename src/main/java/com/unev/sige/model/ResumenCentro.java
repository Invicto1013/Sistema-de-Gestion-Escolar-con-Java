package com.unev.sige.model;

/** Un centro con la cantidad de personas asignadas por grupo. */
public record ResumenCentro(CentroEducativo centro, int personal, int docentes, int estudiantes, int padres) {
    public int total() { return personal + docentes + estudiantes + padres; }
}
