package it.etg.pmpm.extra.myapplication.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ProductosAPIService {

    @GET("objects")
    suspend fun getProductos(): Response<List<ProductosResponse>>

    @POST("objects")
    suspend fun addProducto(@Body producto: ProductosResponse): Response<ProductosResponse>

}