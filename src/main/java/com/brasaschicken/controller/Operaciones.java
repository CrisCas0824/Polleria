package com.brasaschicken.controller;

import com.brasaschicken.service.OperacionService;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class Operaciones implements OperacionService {
    private final JdbcTemplate db;

    public Operaciones(JdbcTemplate db) { this.db=db; }

    static void exigir(boolean ok,String motivo) {
        if (!ok) throw new IllegalArgumentException(motivo);
    }

    private int insertar(String sql,Object... args) {
        db.update(sql,args);
        return db.queryForObject("SELECT LAST_INSERT_ID()",Integer.class);
    }

    @Override
    public int registrarMovimiento(int sede,Integer empleado,int producto,int cantidad,String tipo,String motivo) {
        exigir(Set.of("INGRESO_TIENDA","AJUSTE_ENCARGADO").contains(tipo) && cantidad!=0,"Movimiento inválido");
        return insertar("""
            INSERT INTO operacion(idSede,idEmpleado,tipoOperacion,estadoOperacion,idProducto,cantidad,observacion)
            VALUES(?,?,?,'REGISTRADA',?,?,?)
            """,sede,empleado,tipo,producto,cantidad,motivo);
    }

    @Override
    @Transactional(readOnly=true)
    public OperacionDTO consultar(int sede,int op) {
        var items=db.query("""
            SELECT d.idProducto,r.nombre,d.cantidad,d.precioUnitario,d.notaCocina,d.cremasSeleccionadas
            FROM pedido p JOIN detalle_pedido d USING(idPedido) JOIN producto r USING(idProducto)
            WHERE p.idOperacion=? AND p.estadoPedido<>'ANULADO' ORDER BY d.idDetallePedido
            """,(rs,i)->new Item(rs.getInt(1),rs.getString(2),rs.getInt(3),rs.getBigDecimal(4),rs.getString(5),rs.getString(6)),op);
        return db.query("""
            SELECT tipoOperacion,estadoOperacion,idCliente,nombreCliente,total FROM operacion
            WHERE idOperacion=? AND idSede=?
            """,(rs,i)->new OperacionDTO(op,sede,rs.getString(1),rs.getString(2),
                rs.getObject(3,Integer.class),rs.getString(4),rs.getBigDecimal(5),items),op,sede)
            .stream().findFirst().orElseThrow(()->new IllegalArgumentException("Cuenta no encontrada"));
    }

    public Integer bloquearMesa(int sede,int mesa) {
        exigir(!db.queryForList("SELECT idMesa FROM mesa WHERE idMesa=? AND idSede=? FOR UPDATE",mesa,sede).isEmpty(),"Mesa inexistente");
        var ops=db.queryForList("""
            SELECT o.idOperacion FROM operacion o JOIN operacion_mesa om USING(idOperacion)
            WHERE om.idMesa=? AND o.idSede=? AND o.estadoOperacion='ABIERTA' AND o.tipoOperacion='SALON' FOR UPDATE
            """,Integer.class,mesa,sede);
        exigir(ops.size()<=1,"Revisa esta mesa con caja");
        return ops.isEmpty()?null:ops.get(0);
    }

    private void editable(int sede,int op) {
        exigir(!db.queryForList("""
            SELECT idOperacion FROM operacion WHERE idSede=? AND idOperacion=? AND estadoOperacion='ABIERTA'
            AND tipoOperacion IN ('SALON','RECOJO') AND cuentaSolicitada=0
            AND NOT EXISTS(SELECT 1 FROM pago WHERE idOperacion=?) FOR UPDATE
            """,sede,op,op).isEmpty(),"Cuenta cerrada, enviada a caja o inaccesible");
    }

    private void recalcular(int op) {
        db.update("""
            UPDATE operacion SET total=(SELECT COALESCE(SUM(d.subtotal),0) FROM pedido p JOIN detalle_pedido d USING(idPedido)
            WHERE p.idOperacion=? AND p.estadoPedido<>'ANULADO') WHERE idOperacion=?
            """,op,op);
        db.update("UPDATE operacion SET estadoOperacion='ANULADA' WHERE idOperacion=? AND total=0",op);
    }

    private int crear(int sede,int empleado,String nombre) {
        return insertar("""
            INSERT INTO operacion(idSede,idEmpleado,tipoOperacion,nombreCliente,metodoPago)
            VALUES(?,?,?,?,'EFECTIVO')
            """,sede,empleado,nombre==null?"SALON":"RECOJO",nombre);
    }

    public record Comanda(int sede,int mesa,Integer operacion,Map<Integer,Integer> productos,
                          String nota,List<String> cremas,Integer personas,String cliente) {}

    public Map<String,Integer> enviar(Comanda c,int empleado) {
        exigir(c.productos()!=null && !c.productos().isEmpty() && c.productos().size()<=100,"Selecciona productos");
        exigir(c.nota()==null || c.nota().length()<=200,"Nota demasiado larga");
        var cremas=c.cremas()==null?List.<String>of():c.cremas();
        exigir(cremas.size()<=6 && Set.of("Ají","Mayonesa","Kétchup","Mostaza","Rocoto","Chimichurri").containsAll(cremas),"Cremas inválidas");
        Integer op=c.operacion();
        if(c.mesa()==0) {
            if(op==null) {
                exigir(c.cliente()!=null && !c.cliente().isBlank() && c.cliente().length()<=100,"Escribe el nombre para el recojo");
                op=crear(c.sede(),empleado,c.cliente().strip());
            } else {
                editable(c.sede(),op);
                exigir("RECOJO".equals(db.queryForObject("SELECT tipoOperacion FROM operacion WHERE idOperacion=?",String.class,op)),"Recojo incorrecto");
            }
        } else {
            exigir(Objects.equals(bloquearMesa(c.sede(),c.mesa()),op),"La cuenta cambió. Revisa la mesa");
            if(op==null) {
                int n=c.personas()==null?1:c.personas();
                exigir(n>0 && !db.queryForList("SELECT numero FROM mesa WHERE idMesa=? AND estado='LIBRE' AND capacidad>=?",c.mesa(),n).isEmpty(),"Mesa reservada o capacidad insuficiente");
                op=crear(c.sede(),empleado,null);
                db.update("INSERT INTO operacion_mesa(idOperacion,idMesa) VALUES(?,?)",op,c.mesa());
                db.update("INSERT INTO salon_atencion VALUES(?,?,?,?)",op,c.mesa(),n,empleado);
            }
        }
        editable(c.sede(),op);
        int pedido=insertar("INSERT INTO pedido(idOperacion,notificadoCocina) VALUES(?,1)",op);
        db.update("INSERT INTO salon_pedido(idPedido,origen,descontado) VALUES(?,?,1)",pedido,c.mesa()==0?null:c.mesa());
        for(var item:new TreeMap<>(c.productos()).entrySet()) {
            Integer n=item.getValue();
            exigir(n!=null && n>0 && n<=99,"Cantidad inválida");
            exigir(db.update("""
                UPDATE stock_sede SET stockActual=stockActual-?
                WHERE idProducto=? AND idSede=? AND disponible=1 AND stockActual>=?
                """,n,item.getKey(),c.sede(),n)==1,"Stock insuficiente. Revisa las cantidades");
            exigir(db.update("""
                INSERT INTO detalle_pedido(idPedido,idProducto,cantidad,precioUnitario,notaCocina,cremasSeleccionadas)
                SELECT ?,p.idProducto,?,p.precio,?,IF(LOWER(c.nombre) LIKE '%bebida%',NULL,?)
                FROM producto p JOIN categoria c USING(idCategoria)
                WHERE p.idProducto=? AND p.estado=1 AND c.estado=1
                """,pedido,n,c.nota(),String.join(", ",cremas),item.getKey())==1,"Producto no disponible");
        }
        recalcular(op);
        return Map.of("idPedido",pedido,"idOperacion",op);
    }

    public void anular(int sede,int empleado,int pedido,String motivo,Integer detalle) {
        exigir(motivo!=null && motivo.strip().length()>=8 && motivo.length()<=200,"Escribe un motivo de 8 a 200 caracteres");
        var ids=db.queryForList("""
            SELECT p.idOperacion FROM pedido p JOIN operacion o USING(idOperacion)
            JOIN salon_pedido sp USING(idPedido) WHERE p.idPedido=? AND o.idSede=?
            AND p.estadoPedido IN ('PENDIENTE','PREPARANDO','LISTO') FOR UPDATE
            """,Integer.class,pedido,sede);
        exigir(ids.size()==1,"El pedido ya fue entregado, anulado o no corresponde a esta sede");
        int op=ids.get(0);
        editable(sede,op);
        boolean descontado=db.queryForObject("SELECT descontado FROM salon_pedido WHERE idPedido=?",Boolean.class,pedido);
        if(detalle!=null) {
            exigir(!db.queryForList("""
                SELECT d.idDetallePedido FROM detalle_pedido d JOIN pedido p USING(idPedido)
                WHERE p.idPedido=? AND p.estadoPedido='PENDIENTE' AND d.idDetallePedido=?
                """,pedido,detalle).isEmpty(),"Solo se retiran productos antes de preparar");
            if(db.queryForObject("SELECT COUNT(*) FROM detalle_pedido WHERE idPedido=?",Integer.class,pedido)>1) {
                int copia=insertar("INSERT INTO pedido(idOperacion) VALUES(?)",op);
                db.update("UPDATE detalle_pedido SET idPedido=? WHERE idDetallePedido=?",copia,detalle);
                db.update("INSERT INTO salon_pedido(idPedido,origen,descontado) SELECT ?,origen,descontado FROM salon_pedido WHERE idPedido=?",copia,pedido);
                pedido=copia;
            }
        }
        if(descontado) db.update("""
            UPDATE stock_sede s JOIN (SELECT idProducto,SUM(cantidad) n FROM detalle_pedido WHERE idPedido=? GROUP BY idProducto) t
            ON s.idProducto=t.idProducto SET s.stockActual=s.stockActual+t.n WHERE s.idSede=?
            """,pedido,sede);
        db.update("""
            UPDATE pedido SET estadoPedido='ANULADO',motivoAnulacion=?,fechaAnulacion=NOW(),idEmpleadoAnulacion=?
            WHERE idPedido=?
            """,motivo.strip(),empleado,pedido);
        recalcular(op);
    }

    public void agrupar(int sede,int empleado,int op,int mesa,int destino,boolean separar) {
        exigir(Objects.equals(bloquearMesa(sede,mesa),op),"La cuenta cambió");
        editable(sede,op);
        if(separar) {
            exigir(db.queryForObject("SELECT COUNT(*) FROM operacion_mesa WHERE idOperacion=?",Integer.class,op)>1,"No hay mesas unidas");
            exigir(!db.queryForList("""
                SELECT p.idPedido FROM pedido p JOIN salon_pedido sp USING(idPedido)
                WHERE p.idOperacion=? AND sp.origen=? AND p.estadoPedido<>'ANULADO'
                """,op,mesa).isEmpty(),"Esta mesa no tiene pedidos propios");
            int nueva=crear(sede,empleado,null);
            db.update("""
                UPDATE pedido p JOIN salon_pedido sp USING(idPedido) SET p.idOperacion=?
                WHERE p.idOperacion=? AND sp.origen=?
                """,nueva,op,mesa);
            db.update("UPDATE operacion_mesa SET idOperacion=? WHERE idOperacion=? AND idMesa=?",nueva,op,mesa);
            db.update("UPDATE salon_atencion SET idOperacion=? WHERE idOperacion=? AND idMesa=?",nueva,op,mesa);
            recalcular(nueva);
        } else {
            Integer otra=bloquearMesa(sede,destino);
            exigir(otra!=null && otra!=op,"Selecciona otra mesa con cuenta abierta");
            editable(sede,otra);
            db.update("UPDATE pedido SET idOperacion=? WHERE idOperacion=?",op,otra);
            db.update("UPDATE operacion_mesa SET idOperacion=? WHERE idOperacion=?",op,otra);
            db.update("UPDATE salon_atencion SET idOperacion=? WHERE idOperacion=?",op,otra);
            recalcular(otra);
        }
        recalcular(op);
    }

    public void solicitar(int sede,int op) {
        editable(sede,op);
        exigir(db.update("""
            UPDATE operacion SET cuentaSolicitada=1 WHERE idOperacion=? AND total>0 AND NOT EXISTS
            (SELECT 1 FROM pedido WHERE idOperacion=? AND estadoPedido NOT IN ('ENTREGADO','ANULADO'))
            """,op,op)==1,"Entrega todos los pedidos primero");
    }

    public void avanzar(int sede,int id,String estado) {
        String anterior=switch(estado) {
            case "PREPARANDO" -> "PENDIENTE";
            case "LISTO" -> "PREPARANDO";
            case "ENTREGADO" -> "LISTO";
            default -> throw new IllegalArgumentException("Estado inválido");
        };
        exigir(db.update("""
            UPDATE pedido p JOIN operacion o USING(idOperacion) JOIN salon_pedido sp USING(idPedido)
            SET p.estadoPedido=?,p.servidoEnMesa=(? AND o.tipoOperacion='SALON'),
                sp.entregado=IF(?,NOW(),NULL)
            WHERE p.idPedido=? AND p.estadoPedido=? AND o.idSede=? AND o.tipoOperacion IN ('SALON','RECOJO')
            AND o.estadoOperacion='ABIERTA'
            """,estado,estado.equals("ENTREGADO"),estado.equals("ENTREGADO"),id,anterior,sede)>0,"El pedido cambió. Revisa su estado");
    }
}

