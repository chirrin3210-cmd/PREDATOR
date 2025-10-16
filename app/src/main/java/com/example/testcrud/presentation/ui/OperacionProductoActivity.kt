package com.example.testcrud.presentation.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.view.isVisible
import com.example.testcrud.R
import com.example.testcrud.data.model.ProductModel
import com.example.testcrud.data.repository.ProductRepository
import com.example.testcrud.databinding.ActivityOperacionProductoBinding
import com.example.testcrud.presentation.common.UiState
import com.example.testcrud.presentation.common.makeCall
import kotlinx.coroutines.launch
import pe.pcs.libpcs.UtilsCommon
import pe.pcs.libpcs.UtilsMessage
import android.content.Intent
import android.view.Menu
import android.view.MenuItem


class OperacionProductoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOperacionProductoBinding
    private var _id = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOperacionProductoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        
        // Si se envía producto desde otra activity
        if (intent.extras != null)
            obtenerProducto()

        binding.btnGuardar.setOnClickListener {
            if (camposValidos()) {
                grabar(
                    ProductModel(
                        id = _id,
                        descripcion = binding.etDescripcion.text.toString(),
                        codigobarra = binding.etCodigoBarra.text.toString(),
                        precio = binding.etPrecio.text.toString().toDouble(),
                        categoria = binding.etCategoria.text.toString(),
                        marca = binding.etMarca.text.toString(),
                        talla = binding.etTalla.text.toString()
                    )
                )
            } else {
                UtilsMessage.showAlertOk("Error", "Por favor completa todos los campos", this)
            }


        }

        binding.btnCancelar.setOnClickListener {
            finish() // Cierra la pantalla sin guardar
        }
    }

    // ✅ Verifica que todos los campos estén llenos
    private fun camposValidos(): Boolean {
        return binding.etDescripcion.text!!.isNotEmpty() &&
                binding.etCodigoBarra.text!!.isNotEmpty() &&
                binding.etPrecio.text!!.isNotEmpty() &&
                binding.etCategoria.text!!.isNotEmpty() &&
                binding.etMarca.text!!.isNotEmpty() &&
                binding.etTalla.text!!.isNotEmpty()
    }

    // ✅ Cargar datos del producto al editar
    private fun obtenerProducto() {
        _id = intent.extras?.getString("id") ?: ""

        binding.etDescripcion.setText(intent.extras?.getString("descripcion"))
        binding.etCodigoBarra.setText(intent.extras?.getString("codigobarra"))
        binding.etPrecio.setText(intent.extras?.getDouble("precio").toString())
        binding.etCategoria.setText(intent.extras?.getString("categoria"))
        binding.etMarca.setText(intent.extras?.getString("marca"))
        binding.etTalla.setText(intent.extras?.getString("talla"))
    }

    // ✅ Guardar producto (nuevo o editado)
    private fun grabar(model: ProductModel) = lifecycleScope.launch {
        // Si tienes un ProgressBar en XML, puedes descomentar esta línea ↓
        // binding.progressBar.isVisible = true

        makeCall { ProductRepository().grabar(model) }.let {
            when (it) {
                is UiState.Error -> {
                    // binding.progressBar.isVisible = false
                    UtilsMessage.showAlertOk("Error", it.message, this@OperacionProductoActivity)
                }

                is UiState.Success -> {
                    // binding.progressBar.isVisible = false
                    UtilsMessage.showToast(this@OperacionProductoActivity, "Registro guardado correctamente")
                    UtilsCommon.cleanEditText(binding.root.rootView)
                    UtilsCommon.hideKeyboard(this@OperacionProductoActivity, binding.root.rootView)
                    _id = ""
                    MainActivity.existeCambio = true
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_operacion_producto, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_home -> {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

}
