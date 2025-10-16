package com.example.testcrud.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.testcrud.data.model.ProductModel
import com.example.testcrud.databinding.ItemsProductoBinding
import pe.pcs.libpcs.UtilsCommon

class ProductAdapter(
    private val listener: IOnClickListener
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private var lista = emptyList<ProductModel>()

    interface IOnClickListener {
        fun clickEditar(productModel: ProductModel)
        fun clickEliminar(productModel: ProductModel)
    }

    inner class ProductViewHolder(private val binding: ItemsProductoBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun enlazar(productModel: ProductModel) {

        binding.tvTitulo.text = "Producto: ${productModel.descripcion}"
        binding.tvCodigoBarra.text = "Código: ${productModel.codigobarra}"
        binding.tvPrecio.text = "Precio: ${UtilsCommon.formatFromDoubleToString(productModel.precio)}"
        binding.tvCategoria.text = "Categoría: ${productModel.categoria}"
        binding.tvMarca?.text = "Marca: ${productModel.marca ?: "Sin marca"}"
        binding.tvTalla?.text = "Talla: ${productModel.talla ?: "-"}"

        // Botones de editar y eliminar
        binding.ibEditar.setOnClickListener {
            listener.clickEditar(productModel)
        }

        binding.ibEliminar.setOnClickListener {
            listener.clickEliminar(productModel)
        }
    }
}


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemsProductoBinding.inflate(inflater, parent, false)
        return ProductViewHolder(binding)
    }

    override fun getItemCount(): Int = lista.size

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.enlazar(lista[position])
    }

    fun setLista(_lista: List<ProductModel>) {
        lista = _lista
        notifyDataSetChanged()
    }
}
