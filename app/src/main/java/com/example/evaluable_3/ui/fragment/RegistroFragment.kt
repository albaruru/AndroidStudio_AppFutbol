package com.example.evaluable_3.ui.fragment

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.evaluable_3.R
import com.example.evaluable_3.databinding.FragmentRegistroBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

class RegistroFragment : Fragment() {

    // binding nos permite acceder a los elementos del XML sin hacer findViewById
    private lateinit var binding: FragmentRegistroBinding

    // auth es el objeto que se comunica con Firebase para gestionar usuarios
    private lateinit var auth: FirebaseAuth

    // onAttach es lo PRIMERO que se ejecuta
    // Inicializamos Firebase Auth aquí porque es lógica, no pantalla
    override fun onAttach(context: Context) {
        super.onAttach(context)
        auth = FirebaseAuth.getInstance()
    }

    // onCreateView conecta el XML con el código Kotlin
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Cargamos el layout fragment_registro.xml
        binding = FragmentRegistroBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    // onResume es donde ponemos la lógica de los botones
    override fun onResume() {
        super.onResume()

        // Botón CALENDARIO - abre un selector de fecha
        binding.ibCalendar.setOnClickListener {

            // Calendar.getInstance() nos da la fecha actual
            val calendario = Calendar.getInstance()

            // DatePickerDialog muestra un calendario para elegir fecha
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    // Cuando el usuario elige una fecha, la mostramos en el TextView
                    // month + 1 porque los meses empiezan en 0 (enero = 0)
                    binding.tvFecha.text = "$day/${month + 1}/$year"
                },
                calendario.get(Calendar.YEAR),  // año actual por defecto
                calendario.get(Calendar.MONTH), // mes actual por defecto
                calendario.get(Calendar.DAY_OF_MONTH) // día actual por defecto
            ).show()
        }

        // Botón GUARDAR - registra el usuario en Firebase
        binding.btnGuardar.setOnClickListener {

            // Recogemos lo que ha escrito el usuario
            // trim() elimina los espacios en blanco al principio y al final
            val correo = binding.etCorreo.text.toString().trim()
            val pass = binding.etPass.text.toString().trim()
            val nombre = binding.etNombre.text.toString().trim()

            // Comprobamos que no haya campos vacíos
            if (correo.isEmpty() || pass.isEmpty() || nombre.isEmpty()) {
                Snackbar.make(
                    binding.root,
                    "Rellena todos los campos",
                    Snackbar.LENGTH_SHORT
                ).show()
                return@setOnClickListener // Salimos sin hacer nada más
            }

            // La contraseña debe tener al menos 6 caracteres (requisito de Firebase)
            if (pass.length < 6) {
                Snackbar.make(
                    binding.root,
                    "La contraseña debe tener al menos 6 caracteres",
                    Snackbar.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Le pedimos a Firebase que cree el usuario con correo y contraseña
            auth.createUserWithEmailAndPassword(correo, pass)
                .addOnCompleteListener {
                    // Esperamos a que Firebase termine de crear el usuario

                    if (it.isSuccessful) {
                        // Usuario creado correctamente
                        Snackbar.make(
                            binding.root,
                            "Usuario registrado correctamente",
                            Snackbar.LENGTH_SHORT
                        ).show()

                        // Volvemos a la pantalla de login para que inicie sesión
                        findNavController().navigate(R.id.action_registroFragment_to_loginFragment)

                    } else {
                        // Algo ha salido mal (correo ya existe, sin internet, etc.)
                        Snackbar.make(
                            binding.root,
                            "Error: ${it.exception?.message}",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
        }

        // Botón VOLVER - vuelve a la pantalla de login sin registrarse
        binding.btnVolver.setOnClickListener {
            // popBackStack() es como pulsar el botón atrás del móvil
            findNavController().popBackStack()
        }
    }
}