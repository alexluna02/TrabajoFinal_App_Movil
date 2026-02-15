package com.example.deberbimestral;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PedidoDao {

    /**
     * Inserta un nuevo pedido en la base de datos. Si el pedido ya existe, lo reemplaza.
     * @param pedido El pedido a insertar.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertarPedido(Pedido pedido);

    /**
     * Obtiene todos los pedidos almacenados en la base de datos.
     * @return Una lista de todos los pedidos.
     */
    @Query("SELECT * FROM pedidos ORDER BY fechaCreacion DESC") // Ordenados del más reciente al más antiguo
    List<Pedido> obtenerTodosLosPedidos();

    /**
     * Actualiza el estado de sincronización de un pedido específico.
     * @param pedidoId El ID del pedido a actualizar.
     * @param nuevoEstado El nuevo estado ('Sincronizado', 'Error', etc.).
     */
    @Query("UPDATE pedidos SET estado = :nuevoEstado WHERE id = :pedidoId")
    void actualizarEstadoSincronizacion(int pedidoId, String nuevoEstado);

    /**
     * (Alternativa) Actualiza un pedido completo. Room modificará la fila que coincida
     * con la clave primaria del objeto Pedido proporcionado.
     * @param pedido El objeto Pedido con la información actualizada.
     */
    @Update
    void actualizarPedido(Pedido pedido);
}
