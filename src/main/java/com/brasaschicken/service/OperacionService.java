package com.brasaschicken.service;

import java.math.BigDecimal;
import java.util.List;

public interface OperacionService {
    record Item(int idProducto,String producto,int cantidad,BigDecimal precioUnitario,String nota,String cremas) {}
    record OperacionDTO(int idOperacion,int idSede,String tipo,String estado,Integer idCliente,
                        String nombreCliente,BigDecimal total,List<Item> items) {}
    OperacionDTO consultar(int sede,int operacion);
    int registrarMovimiento(int sede,Integer empleado,int producto,int cantidad,String tipo,String motivo);
}

