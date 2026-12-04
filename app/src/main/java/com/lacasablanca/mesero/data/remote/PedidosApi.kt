package com.lacasablanca.mesero.data.remote

import com.lacasablanca.mesero.data.remote.dto.CrearPedidoRequest
import com.lacasablanca.mesero.data.remote.dto.PedidoExistenteDto
import com.lacasablanca.mesero.data.remote.dto.PedidoResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * POST /api/v1/pedidos (PedidoController.java). Responde 201 Created
 * con el pedido consolidado y el total calculado por el backend.
 *
 * El header `Idempotency-Key` y el campo `client_request_id` llevan el mismo
 * UUID: si la red falla despues de que el backend creo el pedido, el reintento
 * con la misma clave devuelve el pedido existente en vez de duplicarlo.
 */
interface PedidosApi {

    @POST("api/v1/pedidos")
    suspend fun crearPedido(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CrearPedidoRequest
    ): PedidoResponseDto

    /**
     * PRB-83: pedidos de una mesa OCUPADA. `GET /api/v1/pedidos?mesa_id=X`
     * devuelve un array (`PedidoController.java:58-67`), ordenado por
     * `fecha_creacion` descendente (`PedidoService.java:421-431`). El
     * repositorio elige el pedido activo.
     */
    @GET("api/v1/pedidos")
    suspend fun obtenerPedidoDeMesa(@Query("mesa_id") mesaId: Long): List<PedidoExistenteDto>

    /**
     * PRB-88: listado de pedidos para la pantalla Pedidos. Se piden todos y el
     * ViewModel filtra los estados activos; el backend solo acepta un estado
     * por query.
     */
    @GET("api/v1/pedidos")
    suspend fun listarPedidos(): List<PedidoResponseDto>

    /**
     * PRB-77: anula un plato ya enviado a cocina. El backend responde 2xx sin
     * cuerpo; un 409 significa que el plato ya fue servido. Se usa
     * [Response] para leer el codigo sin depender de que el cuerpo venga vacio.
     */
    @POST("api/v1/pedidos/{pedidoId}/items/{itemId}/anular")
    suspend fun anularItem(
        @Path("pedidoId") pedidoId: Long,
        @Path("itemId") itemId: Long
    ): Response<Unit>
}
