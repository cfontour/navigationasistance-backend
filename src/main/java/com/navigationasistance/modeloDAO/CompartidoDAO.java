package com.navigationasistance.modeloDAO;

import com.navigationasistance.mapper.CompartidoRowMapper;
import com.navigationasistance.modelo.Compartido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// Escribe SOLO en el esquema "deporte" (tabla deporte.compartido).
// De "public" solo LEE nombre y apellido de usuario (nombreUsuario).
@Repository
public class CompartidoDAO {

    private static final String AHORA = "(now() AT TIME ZONE 'America/Montevideo')";
    private static final String VIGENTE = "NOT anulado AND vence > " + AHORA + " ";

    @Autowired
    JdbcTemplate template;

    /** Crea el link con vencimiento a `dias` días y lo devuelve tal como quedó guardado. */
    public Compartido crear(String token, String tipo, UUID recorridoA, UUID recorridoB, String usuarioId, int dias) {
        String sql = "INSERT INTO deporte.compartido (token, tipo, recorrido_a, recorrido_b, usuario_id, vence) " +
                "VALUES (?, ?, ?, ?, ?, " + AHORA + " + make_interval(days => ?)) " +
                "RETURNING *";
        return template.queryForObject(sql, new CompartidoRowMapper(),
                token, tipo, recorridoA, recorridoB, usuarioId, dias);
    }

    /** El link si existe, no venció y no fue anulado; si no, null. */
    public Compartido obtenerVigente(String token) {
        List<Compartido> lista = template.query(
                "SELECT * FROM deporte.compartido WHERE token = ? AND " + VIGENTE,
                new CompartidoRowMapper(), token);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Links vigentes en los que participa el entrenamiento (como A o como B). */
    public List<Compartido> listarVigentes(UUID recorridoId) {
        return template.query(
                "SELECT * FROM deporte.compartido WHERE (recorrido_a = ? OR recorrido_b = ?) AND " + VIGENTE +
                        "ORDER BY creado DESC",
                new CompartidoRowMapper(), recorridoId, recorridoId);
    }

    public int anular(String token) {
        return template.update("UPDATE deporte.compartido SET anulado = true WHERE token = ? AND NOT anulado", token);
    }

    /** "Nombre Apellido" del usuario (solo lectura de public.usuario), o null. Nunca otros campos. */
    public String nombreUsuario(String usuarioId) {
        List<Map<String, Object>> filas = template.queryForList(
                "SELECT nombre, apellido FROM public.usuario WHERE id = ?", usuarioId);
        if (filas.isEmpty()) {
            return null;
        }
        String nombre = texto(filas.get(0).get("nombre"));
        String apellido = texto(filas.get(0).get("apellido"));
        String completo = (nombre + " " + apellido).trim();
        return completo.isEmpty() ? null : completo;
    }

    private static String texto(Object o) {
        return o == null ? "" : o.toString().trim();
    }
}
