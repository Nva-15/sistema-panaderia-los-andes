package com.proyecto.panaderialosandes.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.proyecto.panaderialosandes.models.Productos;

// catalogo publico de Realidad Aumentada: productos activos con su modelo 3D, precio y disponibilidad en vivo
@Service
public class CatalogoService {

    private static final int POCAS_UNIDADES = 10;
    private static final Map<String, String> MODELOS_POR_NOMBRE = Map.ofEntries(
            Map.entry("empanadacarne", "Empanada_Carne"),
            Map.entry("empanadapollo", "Empanada_Pollo"),
            Map.entry("lecheasada", "Leche_Asada"),
            Map.entry("milhojas", "Mil_Hojas"),
            Map.entry("ojuelas", "Ojuelas"),
            Map.entry("pancachito", "pan_cachito"),
            Map.entry("pancaracol", "Pan_Caracol"),
            Map.entry("panchanchito", "Pan_Chanchito"),
            Map.entry("panchapla", "pan_chapla"),
            Map.entry("panciabatta", "Pan_Ciabatta"),
            Map.entry("pancoliza", "Pan_Coliza"),
            Map.entry("pancroissant", "Pan_Croissant"),
            Map.entry("panfrances", "pan_frances"),
            Map.entry("panintegral", "Pan_Integral"),
            Map.entry("panrosca", "Pan_Rosca"),
            Map.entry("panuelo", "Panuelo"),
            Map.entry("pionono", "Pionono"),
            Map.entry("piemanzana", "Pye_Manzana"),
            Map.entry("pyemanzana", "Pye_Manzana"),
            Map.entry("piedemanzana", "Pye_Manzana"),
            Map.entry("piepina", "Pye_Pina"),
            Map.entry("pyepina", "Pye_Pina"),
            Map.entry("piedepina", "Pye_Pina"),
            Map.entry("quequeespecial", "Queque_Especial"),
            Map.entry("tortachocolate2kg", "Torta_Chocolate_2kg"),
            Map.entry("tortadechocolate2kg", "Torta_Chocolate_2kg"),
            Map.entry("tortacuadradavainilla2kg", "Torta_Cuadrada_Vainilla_2kg"),
            Map.entry("tortahelada2kg", "Torta_Helada_2kg"),
            Map.entry("tortamoussemaracuya", "Torta_Mousse_Maracuya"),
            Map.entry("tortamoussedemaracuya", "Torta_Mousse_Maracuya"),
            Map.entry("tortapiscosour2kg", "Torta_Pisco_Sour_2kg"),
            Map.entry("tortaselvanegra2kg", "Torta_Selva_Negra_2kg"),
            Map.entry("tortaselvanegra", "Torta_Selva_Negra_2kg"),
            Map.entry("tortatresleches2kg", "Torta_Tres_Leches_2kg"),
            Map.entry("tortadetresleches2kg", "Torta_Tres_Leches_2kg"),
            Map.entry("tortavainilla12kg", "Torta_Vainilla_1_2kg"),
            Map.entry("tortavainilla14kg", "Torta_Vainilla_1_4kg"),
            Map.entry("tortavainilla34kg", "Torta_Vainilla_3_4kg"));
    private static final List<Map.Entry<String, String>> MODELOS_ORDENADOS = MODELOS_POR_NOMBRE.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getKey().length(), a.getKey().length()))
            .toList();

    private final ProductoService productoService;

    public CatalogoService(ProductoService productoService) {
        this.productoService = productoService;
    }

    // solo informacion publica: no se muestra la cantidad exacta en stock
    public List<Map<String, Object>> productos() {
        return productoService.obtenerTodosLosProductos().stream()
                .filter(p -> "activo".equals(p.getEstado()))
                .map(this::comoMapa)
                .toList();
    }

    private Map<String, Object> comoMapa(Productos p) {
        String categoria = p.getCategoria_id() != null ? p.getCategoria_id().getNombre() : "";
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", p.getId());
        datos.put("nombre", p.getNombre());
        datos.put("categoria", categoria);
        datos.put("precio", p.getPrecio());
        datos.put("unidad", p.getUnidad());
        datos.put("disponibilidad", p.getCantidad() <= 0 ? "agotado" : p.getCantidad() <= POCAS_UNIDADES ? "pocas" : "disponible");
        datos.put("modelo", "/modelos/" + modelo(p.getNombre(), categoria) + ".glb");
        return datos;
    }

    // elige el modelo 3D segun el sabor (nombre) y la categoria del producto
    static String modelo(String nombre, String categoria) {
        String n = normalizar(nombre);
        String c = normalizar(categoria);
        String clave = n.replaceAll("\\b(de|del)\\b", "").replaceAll("[^a-z0-9]", "");
        for (Map.Entry<String, String> entry : MODELOS_ORDENADOS) {
            if (clave.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        if (c.contains("torta") || n.contains("torta")) {
            if (n.contains("chocolate") || n.contains("selva negra") || n.contains("brownie")) {
                return "torta_chocolate";
            }
            if (n.contains("fresa") || n.contains("frutilla") || n.contains("frambuesa")) {
                return "torta_fresa";
            }
            return "torta_tres_leches";
        }
        if (c.contains("pan") || n.contains("pan")) {
            if (n.contains("chapla")) {
                return "pan_chapla";
            }
            if (n.contains("cachito")) {
                return "pan_cachito";
            }
            return "pan_frances";
        }
        return "pastel";
    }

    // imagen PNG del codigo QR que apunta al catalogo (para imprimir y pegar en la vitrina)
    public byte[] codigoQr(String url, int tamano) {
        try {
            BitMatrix matriz = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, tamano, tamano,
                    Map.of(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M, EncodeHintType.MARGIN, 2));
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return salida.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("No se pudo generar el codigo QR", e);
        }
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
