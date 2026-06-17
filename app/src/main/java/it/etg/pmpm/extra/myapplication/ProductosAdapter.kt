package it.etg.pmpm.extra.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import it.etg.pmpm.extra.myapplication.database.ProductosEntity

class ProductosAdapter (
    private var lista : List<ProductosEntity>,
    private val onClick : (ProductosEntity) -> Unit
): RecyclerView.Adapter<ProductosAdapter.ViewHolder>() {
    inner class ViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvData: TextView = view.findViewById(R.id.tvData)

        fun bind(producto: ProductosEntity) {
            tvName.text = producto.name
            tvData.text = producto.data
            itemView.setOnClickListener { onClick(producto) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_producto, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(lista[position])
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarProductos(nuevaLista: List<ProductosEntity>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}