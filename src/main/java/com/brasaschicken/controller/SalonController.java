package com.brasaschicken.controller;

import com.brasaschicken.service.OperacionService;

import static com.brasaschicken.controller.Operaciones.exigir;
import com.brasaschicken.controller.Operaciones.Comanda;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SalonController {
    private final JdbcTemplate db;
    private final AccesoSalon acceso;
    private final Operaciones ventas;

    public SalonController(JdbcTemplate db,AccesoSalon acceso,Operaciones ventas) {
        this.db=db;
        this.acceso=acceso;
        this.ventas=ventas;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
    public Map<String,String> error(IllegalArgumentException e) {
        return Map.of("mensaje", e.getMessage());
    }

    private List<Map<String,Object>> detalles(int sede,boolean cocina) {
        return db.queryForList("""
            SELECT p.idPedido,p.idOperacion,p.estadoPedido,DATE_FORMAT(p.fechaCreacion,'%H:%i') hora,
                UNIX_TIMESTAMP(p.fechaCreacion) inicio,sp.origen idMesa,m.numero,o.nombreCliente,
                d.idDetallePedido,d.cantidad,d.notaCocina,d.cremasSeleccionadas,r.nombre,c.nombre categoria
            FROM pedido p JOIN operacion o USING(idOperacion) JOIN salon_pedido sp USING(idPedido)
            LEFT JOIN mesa m ON m.idMesa=sp.origen JOIN detalle_pedido d ON d.idPedido=p.idPedido
            JOIN producto r ON r.idProducto=d.idProducto JOIN categoria c ON c.idCategoria=r.idCategoria
            WHERE o.idSede=? AND o.tipoOperacion IN ('SALON','RECOJO') AND o.estadoOperacion='ABIERTA'
                AND p.estadoPedido!='ANULADO' AND (?=0 OR p.estadoPedido!='ENTREGADO')
            ORDER BY p.idPedido,d.idDetallePedido
            """,sede,cocina);
    }

    @GetMapping("/salon")
    @Transactional(readOnly=true)
    public Map<String,Object> panel(@RequestParam int sede) {
        boolean cocina=acceso.exigir(sede,null).rol().equals("COCINA");
        return Map.of(
            "sedes",db.queryForList("SELECT idSede,nombre FROM sede WHERE estado=1 AND idSede=?",sede),
            "mesas",cocina?List.of():db.queryForList("""
                SELECT m.idMesa,m.numero,m.capacidad,m.estado,o.idOperacion,o.total,o.cuentaSolicitada,
                    sr.cliente,sr.personas,DATE_FORMAT(sr.llegada,'%d/%m/%Y · %H:%i') llegada,
                    DATE_FORMAT(sr.llegada,'%Y-%m-%dT%H:%i') fecha,
                    (SELECT a.telefono FROM salon_agenda a WHERE a.idMesa=m.idMesa AND sr.idMesa IS NOT NULL ORDER BY a.idEvento DESC LIMIT 1) telefono,
                    sa.personas comensales,CONCAT(pe.nombre,' ',pe.apellido) mesero,UNIX_TIMESTAMP(o.fechaCreacion) inicio
                FROM mesa m LEFT JOIN (operacion_mesa om JOIN operacion o ON o.idOperacion=om.idOperacion
                    AND o.estadoOperacion='ABIERTA' AND o.tipoOperacion='SALON') ON om.idMesa=m.idMesa
                LEFT JOIN salon_atencion sa ON sa.idOperacion=o.idOperacion AND sa.idMesa=m.idMesa
                LEFT JOIN empleado e ON e.idEmpleado=COALESCE(sa.mesero,o.idEmpleado)
                LEFT JOIN persona pe ON pe.idPersona=e.idPersona
                LEFT JOIN salon_reserva sr ON sr.idMesa=m.idMesa
                WHERE m.idSede=? ORDER BY m.numero
                """,sede),
            "productos",cocina?List.of():db.queryForList("""
                SELECT p.idProducto,p.nombre,p.precio,p.imagen,c.nombre AS categoria,s.stockActual
                FROM producto p JOIN categoria c USING(idCategoria) JOIN stock_sede s USING(idProducto)
                WHERE s.idSede=? AND p.estado=1 AND c.estado=1 AND s.disponible=1 AND s.stockActual>0
                ORDER BY c.idCategoria,p.idProducto
                """,sede),
            "detalles",detalles(sede,cocina),
            "recojos",cocina?List.of():db.queryForList("""
                SELECT DISTINCT o.idOperacion,o.nombreCliente,o.total,o.cuentaSolicitada,UNIX_TIMESTAMP(o.fechaCreacion) inicio
                FROM operacion o JOIN pedido p USING(idOperacion) JOIN salon_pedido sp USING(idPedido)
                WHERE o.idSede=? AND o.tipoOperacion='RECOJO' AND o.estadoOperacion='ABIERTA' ORDER BY o.idOperacion DESC
                """,sede),
            "agenda",cocina?List.of():db.queryForList("""
                SELECT m.numero,a.cliente,a.telefono,a.personas,a.accion,DATE_FORMAT(a.llegada,'%d/%m/%Y %H:%i') llegada,
                DATE_FORMAT(a.registrado,'%d/%m %H:%i') registro FROM salon_agenda a JOIN mesa m USING(idMesa)
                WHERE m.idSede=? ORDER BY a.idEvento DESC LIMIT 200
                """,sede),
            "turno",db.queryForList("""
                SELECT IF(HOUR(sp.entregado)<12,'Mañana',IF(HOUR(sp.entregado)<18,'Tarde','Noche')) nombre,COUNT(*) cantidad
                FROM salon_pedido sp JOIN pedido p USING(idPedido) JOIN operacion o USING(idOperacion)
                WHERE sp.entregado>=CURRENT_DATE AND o.idSede=? GROUP BY nombre
                """,sede)
        );
    }

    @GetMapping("/cocina/pendientes")
    public List<Map<String,Object>> pendientes() {
        int sede=acceso.actual().sede();
        acceso.exigir(sede,"COCINA");
        return detalles(sede,true);
    }

    @GetMapping("/operaciones/{id}")
    public OperacionService.OperacionDTO consultar(@PathVariable int id) {
        int sede=acceso.actual().sede();
        acceso.exigir(sede,"MESERO");
        var dto=ventas.consultar(sede,id);
        exigir(Set.of("SALON","RECOJO").contains(dto.tipo()),"Operación ajena a salón");
        return dto;
    }

    @PostMapping({"/salon/pedidos","/operaciones/salon","/operaciones/recojo","/operaciones/{id}/items"})
    public Map<String,Integer> enviar(@PathVariable(required=false) Integer id,@RequestBody Comanda c) {
        exigir(id==null || id.equals(c.operacion()),"La cuenta cambió");
        return ventas.enviar(c,acceso.exigir(c.sede(),"MESERO").empleado());
    }

    public record Cambio(String estado) {}
    @PatchMapping("/pedidos/{id}/estado")
    public void cambiar(@PathVariable int id,@RequestBody Cambio cambio) {
        avanzar(id,cambio.estado(),acceso.actual().sede());
    }

    @PutMapping("/salon/pedidos/{id}/{estado}")
    public void avanzar(@PathVariable int id,@PathVariable String estado,@RequestParam int sede) {
        exigir(estado!=null,"Indica un estado");
        acceso.exigir(sede,estado.equals("ENTREGADO")?"MESERO":"COCINA");
        ventas.avanzar(sede,id,estado);
    }

    public record Baja(String motivo,Integer detalle) {}
    @PostMapping({"/pedidos/{id}/anular","/salon/pedidos/{id}/anular"})
    public void anular(@PathVariable int id,@RequestBody Baja baja) {
        int sede=acceso.actual().sede();
        ventas.anular(sede,acceso.exigir(sede,"MESERO").empleado(),id,baja.motivo(),baja.detalle());
    }

    public record Grupo(int mesa,int destino,boolean separar) {}
    @PostMapping("/salon/cuentas/{id}/mesas")
    public void agrupar(@PathVariable int id,@RequestBody Grupo g) {
        int sede=acceso.actual().sede();
        ventas.agrupar(sede,acceso.exigir(sede,"MESERO").empleado(),id,g.mesa(),g.destino(),g.separar());
    }

    @PutMapping("/salon/cuentas/{id}")
    public void cuenta(@PathVariable int id) {
        int sede=acceso.actual().sede();
        acceso.exigir(sede,"MESERO");
        ventas.solicitar(sede,id);
    }

    public record Reserva(String cliente,int personas,java.time.LocalDateTime llegada,String telefono,boolean editar) {}

    @PostMapping("/salon/reservas/{id}")
    @Transactional
    public void reservar(@PathVariable int id,@RequestParam int sede,@RequestBody Reserva r) {
        int empleado=acceso.exigir(sede,"MESERO").empleado();
        exigir(r.cliente()!=null && !r.cliente().isBlank() && r.cliente().length()<=80,"Indica el nombre del cliente");
        exigir(r.telefono()==null || r.telefono().isBlank() || r.telefono().matches("[+0-9 ()-]{7,20}"),"Teléfono inválido");
        exigir(r.llegada()!=null && r.llegada().isAfter(java.time.LocalDateTime.now(java.time.ZoneId.of("America/Lima"))),
                "Selecciona una fecha y hora futuras");
        exigir(ventas.bloquearMesa(sede,id)==null && r.personas()>0 && !db.queryForList("""
            SELECT idMesa FROM mesa WHERE idMesa=? AND estado=? AND capacidad>=?
            """,id,r.editar()?"RESERVADA":"LIBRE",r.personas()).isEmpty(),"Mesa no disponible o capacidad insuficiente");
        db.update("UPDATE mesa SET estado='RESERVADA' WHERE idMesa=?",id);
        if(r.editar()) db.update("DELETE FROM salon_reserva WHERE idMesa=?",id);
        db.update("INSERT INTO salon_reserva(idMesa,cliente,personas,llegada) VALUES (?,?,?,?)",
                id,r.cliente().strip(),r.personas(),r.llegada());
        db.update("INSERT INTO salon_agenda(idMesa,cliente,personas,llegada,telefono,accion,empleado) VALUES (?,?,?,?,?,?,?)",
                id,r.cliente().strip(),r.personas(),r.llegada(),r.telefono(),r.editar()?"Editada":"Registrada",empleado);
    }

    @PutMapping("/salon/mesas/{id}/{accion}")
    @Transactional
    public void mesa(@PathVariable int id,@PathVariable String accion,@RequestParam int sede,
                     @RequestParam(required=false) Integer operacion) {
        int empleado=acceso.exigir(sede,"MESERO").empleado();
        Integer op=ventas.bloquearMesa(sede,id);
        if("cuenta".equals(accion)) {
            exigir(op!=null && op.equals(operacion),"Revisa la cuenta");
            ventas.solicitar(sede,op);
        } else {
            exigir(op==null && Set.of("LIBRE","recibir").contains(accion),"Mesa no disponible");
            exigir(db.update("UPDATE mesa SET estado='LIBRE' WHERE idMesa=? AND estado='RESERVADA'",id)==1,"La reserva cambió");
            db.update("""
                INSERT INTO salon_agenda(idMesa,cliente,personas,llegada,telefono,accion,empleado)
                SELECT r.idMesa,r.cliente,r.personas,r.llegada,
                (SELECT telefono FROM salon_agenda WHERE idMesa=? ORDER BY idEvento DESC LIMIT 1),?,?
                FROM salon_reserva r WHERE r.idMesa=?
                """,id,accion.equals("recibir")?"Atendida":"Cancelada",empleado,id);
            db.update("DELETE FROM salon_reserva WHERE idMesa=?",id);
        }
    }
}

