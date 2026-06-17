package it.etg.pmpm.extra.myapplication

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import it.etg.pmpm.extra.myapplication.data.ProductosAPIService
import it.etg.pmpm.extra.myapplication.database.ProductosDatabase
import it.etg.pmpm.extra.myapplication.database.ProductosEntity
import it.etg.pmpm.extra.myapplication.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var productosAdapter: ProductosAdapter

    companion object {
        const val BASE_URL = "https://api.restful-api.dev/"
        const val DATABASE_NAME = "productos_database"
        const val MESSAGE = "Has pulsado"
        const val MSG_MAIN_ACTIVITY = "MainActivity"
    }

    private val database: ProductosDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            ProductosDatabase::class.java,
            DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupRecyclerView()
        cargarDatosIniciales()
        comprobarDatos()
    }

    private fun setupRecyclerView() {
        productosAdapter = ProductosAdapter(emptyList()) { producto ->
            Toast.makeText(this, "Seleccionado: ${producto.name}", Toast.LENGTH_SHORT).show()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = productosAdapter
    }

    private fun getRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private fun cargarDatosIniciales() {
        lifecycleScope.launch(Dispatchers.IO) {
            val productos = database.productosDao().getAll()
            withContext(Dispatchers.Main) {
                if(productos.isEmpty()) {
                    Log.d(MSG_MAIN_ACTIVITY, "Cargando desde el REST")
                    comprobarDatos()
                } else {
                    productosAdapter.actualizarProductos(productos)
                }
            }
        }
    }

    private fun comprobarDatos() {
        lifecycleScope.launch(Dispatchers.IO) {
            val productosBD = database.productosDao().getAll()
            if(productosBD.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Log.d(MSG_MAIN_ACTIVITY, "No hay datos. Cargando desde el REST")
                }
                insertarDatos()
            } else {
                withContext(Dispatchers.Main) {
                    Log.d(MSG_MAIN_ACTIVITY, "Cargando datos desde la BD")
                    productosAdapter.actualizarProductos(productosBD)
                }
            }
        }
    }

    private fun insertarDatos() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = getRetrofit().create(ProductosAPIService::class.java)
                val response = api.getProductos()

                if(response.isSuccessful) {
                    val productosAPI = response.body() ?: emptyList()
                    val productosParaBD = productosAPI.map { p ->
                        ProductosEntity(
                            id = 0,
                            name = p.name ?: "name",
                            data = p.data?.toString() ?: "data"
                        )
                    }

                    database.productosDao().insertAll(productosParaBD)
                    val productosBD = database.productosDao().getAll()
                    withContext(Dispatchers.Main) {
                        Log.d(MSG_MAIN_ACTIVITY, "Datos guardados correctamente: ${productosBD.size} productos")
                        productosAdapter.actualizarProductos(productosBD)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Log.d(MSG_MAIN_ACTIVITY, "Error API: ${response.code()}")
                    }
                }
            } catch (e : Exception) {
                withContext(Dispatchers.Main) {
                    Log.d(MSG_MAIN_ACTIVITY, "Error: ${e.message}")
                }
            }
        }
    }

}