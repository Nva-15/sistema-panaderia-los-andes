package com.proyecto.panaderialosandes.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

class CatalogoServiceTest {

    @Test
    void asignaElModelo3dCorrespondienteAlNombreDelProducto() {
        Map<String, String> productosYModelos = Map.ofEntries(
                Map.entry("Empanada de Carne", "Empanada_Carne"),
                Map.entry("Empanada de Pollo", "Empanada_Pollo"),
                Map.entry("Leche Asada", "Leche_Asada"),
                Map.entry("Mil Hojas", "Mil_Hojas"),
                Map.entry("Ojuelas", "Ojuelas"),
                Map.entry("Pan Cachito", "pan_cachito"),
                Map.entry("Pan de Caracol", "Pan_Caracol"),
                Map.entry("Pan Chanchito", "Pan_Chanchito"),
                Map.entry("Pan Chapla", "pan_chapla"),
                Map.entry("Pan Ciabatta", "Pan_Ciabatta"),
                Map.entry("Pan Coliza", "Pan_Coliza"),
                Map.entry("Pan Croissant", "Pan_Croissant"),
                Map.entry("Pan Francés", "pan_frances"),
                Map.entry("Pan Integral", "Pan_Integral"),
                Map.entry("Pan Rosca", "Pan_Rosca"),
                Map.entry("Pañuelo", "Panuelo"),
                Map.entry("Pionono", "Pionono"),
                Map.entry("Pie de Manzana", "Pye_Manzana"),
                Map.entry("Pie de Piña", "Pye_Pina"),
                Map.entry("Queque Especial", "Queque_Especial"),
                Map.entry("Torta Chocolate 2kg", "Torta_Chocolate_2kg"),
                Map.entry("Torta Cuadrada de Vainilla 2kg", "Torta_Cuadrada_Vainilla_2kg"),
                Map.entry("Torta Helada 2kg", "Torta_Helada_2kg"),
                Map.entry("Torta Mousse de Maracuyá", "Torta_Mousse_Maracuya"),
                Map.entry("Torta Pisco Sour 2kg", "Torta_Pisco_Sour_2kg"),
                Map.entry("Torta Selva Negra", "Torta_Selva_Negra_2kg"),
                Map.entry("Torta Tres Leches 2kg", "Torta_Tres_Leches_2kg"),
                Map.entry("Torta Vainilla 1/2kg", "Torta_Vainilla_1_2kg"),
                Map.entry("Torta Vainilla 1/4kg", "Torta_Vainilla_1_4kg"),
                Map.entry("Torta Vainilla 3/4kg", "Torta_Vainilla_3_4kg"));

        productosYModelos.forEach((nombre, modelo) ->
                assertEquals(modelo, CatalogoService.modelo(nombre, ""), nombre));
    }

    @Test
    void mantieneModelosGenericosComoRespaldoPorCategoria() {
        assertEquals("torta_chocolate", CatalogoService.modelo("Brownie", "Tortas"));
        assertEquals("torta_fresa", CatalogoService.modelo("Torta de fresa", "Tortas"));
        assertEquals("torta_tres_leches", CatalogoService.modelo("Torta", "Tortas"));
        assertEquals("pan_frances", CatalogoService.modelo("Pan", "Panes"));
        assertEquals("pastel", CatalogoService.modelo("Postre", "Pasteles"));
    }
}
