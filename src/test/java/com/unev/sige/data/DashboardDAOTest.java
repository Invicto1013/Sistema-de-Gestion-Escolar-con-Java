package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unev.sige.model.Rol;
import org.junit.jupiter.api.Test;

class DashboardDAOTest {

    @Test
    void laConsultaBaseTerminaEnEspacioParaTodosLosRoles() {
        for (Rol rol : Rol.values()) {
            String base = DashboardDAO.consultaBase(rol);
            assertTrue(base.endsWith(" "), "sin espacio final para " + rol);
        }
    }

    @Test
    void elRolPadreUneConSusHijosYQuedaSeparado() {
        String base = DashboardDAO.consultaBase(Rol.PADRE);
        assertTrue(base.contains("JOIN estudiante_padre ep ON ep.id_estudiante=i.id_estudiante JOIN padres pa ON pa.id_padre=ep.id_padre "));
        assertFalse(base.contains("id_padreLEFT") || base.contains("id_padreJOIN") || base.contains("id_padreWHERE"));
    }
}
