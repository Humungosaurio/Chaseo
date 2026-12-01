package com.cashea.app.repository;
import com.cashea.app.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class CasheaSqliteRepository {

    private final JdbcTemplate jdbc;

    public CasheaSqliteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Usuario> usuarioMapper = (rs, rowNum) -> {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setLineaCredito(new BigDecimal(rs.getString("linea_credito")));
        return u;
    };

    private final RowMapper<Producto> productoMapper = (rs, rowNum) -> {
        Producto p = new Producto();
        p.setId(rs.getLong("id"));
        p.setNombre(rs.getString("nombre"));
        p.setCategoria(rs.getString("categoria"));
        p.setPrecio(new BigDecimal(rs.getString("precio")));
        p.setMaxCuotas(rs.getInt("max_cuotas"));
        p.setImagenUrl(rs.getString("imagen_url"));
        return p;
    };

    private final RowMapper<Cuota> cuotaMapper = (rs, rowNum) -> {
        Cuota c = new Cuota();
        c.setId(rs.getLong("id"));
        c.setOrdenId(rs.getLong("orden_id"));
        c.setNumeroCuota(rs.getInt("numero_cuota"));
        c.setMonto(new BigDecimal(rs.getString("monto")));
        c.setFechaVencimiento(LocalDate.parse(rs.getString("fecha_vencimiento")));
        String fechaPagoStr = rs.getString("fecha_pago");
        if (fechaPagoStr != null && !fechaPagoStr.isBlank()) {
            c.setFechaPago(LocalDate.parse(fechaPagoStr));
        }
        c.setEstado(EstadoCuota.valueOf(rs.getString("estado")));
        return c;
    };

    public List<Producto> listarProductos() {
        return jdbc.query("SELECT * FROM productos ORDER BY id ASC", productoMapper);
    }

    public Optional<Usuario> buscarUsuarioPorId(Long id) {
        List<Usuario> res = jdbc.query("SELECT * FROM usuarios WHERE id = ?", usuarioMapper, id);
        return res.stream().findFirst();
    }

    public Optional<Producto> buscarProductoPorId(Long id) {
        List<Producto> res = jdbc.query("SELECT * FROM productos WHERE id = ?", productoMapper, id);
        return res.stream().findFirst();
    }

    public void actualizarLineaCredito(Long usuarioId, BigDecimal nuevaLinea) {
        jdbc.update(
                "UPDATE usuarios SET linea_credito = ? WHERE id = ?",
                nuevaLinea.setScale(2).toPlainString(),
                usuarioId
        );
    }

    public Long insertarOrden(Orden orden) {
        jdbc.update(
                """
                INSERT INTO ordenes (usuario_id, producto_id, monto_total, monto_inicial, cantidad_cuotas, estado, creada_en)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                orden.getUsuario().getId(),
                orden.getProducto().getId(),
                orden.getMontoTotal().setScale(2).toPlainString(),
                orden.getMontoInicial().setScale(2).toPlainString(),
                orden.getCantidadCuotas(),
                orden.getEstado().name(),
                orden.getCreadaEn().toString()
        );
        return jdbc.queryForObject("SELECT last_insert_rowid()", Long.class);
    }

    public void insertarCuota(Long ordenId, Cuota cuota) {
        jdbc.update(
                """
                INSERT INTO cuotas (orden_id, numero_cuota, monto, fecha_vencimiento, fecha_pago, estado)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                ordenId,
                cuota.getNumeroCuota(),
                cuota.getMonto().setScale(2).toPlainString(),
                cuota.getFechaVencimiento().toString(),
                cuota.getFechaPago() != null ? cuota.getFechaPago().toString() : null,
                cuota.getEstado().name()
        );
    }

    public List<Cuota> listarCuotasPorOrden(Long ordenId) {
        return jdbc.query(
                "SELECT * FROM cuotas WHERE orden_id = ? ORDER BY numero_cuota ASC",
                cuotaMapper,
                ordenId
        );
    }

    public Optional<Cuota> buscarCuotaPorId(Long cuotaId) {
        List<Cuota> res = jdbc.query("SELECT * FROM cuotas WHERE id = ?", cuotaMapper, cuotaId);
        return res.stream().findFirst();
    }

    public void marcarCuotaPagada(Long cuotaId, LocalDate fechaPago) {
        jdbc.update(
                "UPDATE cuotas SET estado = 'PAGADA', fecha_pago = ? WHERE id = ?",
                fechaPago.toString(),
                cuotaId
        );
    }

    public void actualizarEstadoOrden(Long ordenId, EstadoOrden estado) {
        jdbc.update("UPDATE ordenes SET estado = ? WHERE id = ?", estado.name(), ordenId);
    }

    public List<Orden> listarOrdenesPorUsuario(Long usuarioId) {
        String sql = """
                SELECT o.id AS o_id, o.monto_total, o.monto_inicial, o.cantidad_cuotas, o.estado AS o_estado, o.creada_en,
                       u.id AS u_id, u.nombre AS u_nombre, u.email AS u_email, u.linea_credito,
                       p.id AS p_id, p.nombre AS p_nombre, p.categoria, p.precio, p.max_cuotas, p.imagen_url
                FROM ordenes o
                JOIN usuarios u ON o.usuario_id = u.id
                JOIN productos p ON o.producto_id = p.id
                WHERE o.usuario_id = ?
                ORDER BY o.id DESC
                """;

        return jdbc.query(sql, (rs, rowNum) -> mapOrdenCompleta(rs), usuarioId);
    }

    public Optional<Orden> buscarOrdenPorId(Long ordenId) {
        String sql = """
                SELECT o.id AS o_id, o.monto_total, o.monto_inicial, o.cantidad_cuotas, o.estado AS o_estado, o.creada_en,
                       u.id AS u_id, u.nombre AS u_nombre, u.email AS u_email, u.linea_credito,
                       p.id AS p_id, p.nombre AS p_nombre, p.categoria, p.precio, p.max_cuotas, p.imagen_url
                FROM ordenes o
                JOIN usuarios u ON o.usuario_id = u.id
                JOIN productos p ON o.producto_id = p.id
                WHERE o.id = ?
                """;
        List<Orden> res = jdbc.query(sql, (rs, rowNum) -> mapOrdenCompleta(rs), ordenId);
        return res.stream().findFirst();
    }

    private Orden mapOrdenCompleta(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("u_id"));
        u.setNombre(rs.getString("u_nombre"));
        u.setEmail(rs.getString("u_email"));
        u.setLineaCredito(new BigDecimal(rs.getString("linea_credito")));

        Producto p = new Producto();
        p.setId(rs.getLong("p_id"));
        p.setNombre(rs.getString("p_nombre"));
        p.setCategoria(rs.getString("categoria"));
        p.setPrecio(new BigDecimal(rs.getString("precio")));
        p.setMaxCuotas(rs.getInt("max_cuotas"));
        p.setImagenUrl(rs.getString("imagen_url"));

        Orden o = new Orden();
        o.setId(rs.getLong("o_id"));
        o.setUsuario(u);
        o.setProducto(p);
        o.setMontoTotal(new BigDecimal(rs.getString("monto_total")));
        o.setMontoInicial(new BigDecimal(rs.getString("monto_inicial")));
        o.setCantidadCuotas(rs.getInt("cantidad_cuotas"));
        o.setEstado(EstadoOrden.valueOf(rs.getString("o_estado")));
        o.setCreadaEn(LocalDateTime.parse(rs.getString("creada_en")));
        o.setCuotas(listarCuotasPorOrden(o.getId()));
        return o;
    }
}