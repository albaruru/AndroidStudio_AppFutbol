package com.example.evaluable_3.ui.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.evaluable_3.R
import com.example.evaluable_3.databinding.FragmentInicioBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment() {

    // binding nos permite acceder a los elementos del XML sin hacer findViewById
    private lateinit var binding: FragmentInicioBinding

    // auth es el objeto que se comunica con Firebase para gestionar usuarios
    private lateinit var auth: FirebaseAuth

    // onAttach es lo PRIMERO que se ejecuta cuando aparece el fragment
    // Aquí inicializamos todo lo lógico (sin pantalla todavía)
    override fun onAttach(context: Context) {
        super.onAttach(context)
        // Le decimos a Firebase "oye, voy a usar tu sistema de usuarios"
        auth = FirebaseAuth.getInstance()
    }

    // onCreateView es donde "dibujamos" la pantalla
    // Aquí conectamos el XML con el código Kotlin mediante el binding
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflamos el layout fragment_inicio.xml y lo guardamos en binding
        binding = FragmentInicioBinding.inflate(layoutInflater, container, false)
        // Devolvemos la pantalla ya construida
        return binding.root
    }

    // onResume se ejecuta cuando la pantalla ya es visible y el usuario puede interactuar
    // Aquí ponemos la lógica de los botones
    override fun onResume() {
        super.onResume()

        // Comprobamos si ya hay un usuario logueado (por ejemplo si volvemos a abrir la app)
        // auth.currentUser es null si no hay nadie logueado
        if (auth.currentUser != null) {
            // Si ya hay sesión, saltamos directamente a la pantalla de ligas
            // No tiene sentido mostrar el login si ya estás dentro
            findNavController().navigate(R.id.action_loginFragment_to_ligasFragment)
            return // Salimos del onResume para que no ejecute el resto del código
        }

        // Botón ENTRAR - cuando el usuario pulsa "Entrar"
        binding.btnEntrar.setOnClickListener {

            // Le pedimos a Firebase que compruebe si el correo y contraseña son correctos
            // text.toString() convierte lo que ha escrito el usuario en texto
            auth.signInWithEmailAndPassword(
                binding.etCorreo.text.toString(), // correo que escribió el usuario
                binding.etPass.text.toString()    // contraseña que escribió el usuario
            ).addOnCompleteListener {
                // addOnCompleteListener espera a que Firebase termine de comprobar
                // "it" contiene el resultado de la operación

                if (it.isSuccessful) {

                    // Navegamos directamente
                    findNavController().navigate(R.id.action_loginFragment_to_ligasFragment)

                    // Mensaje solo informativo (opcional)
                    Snackbar.make(
                        binding.root,
                        "Login correcto",
                        Snackbar.LENGTH_SHORT
                    ).show()

                } else {
                    Snackbar.make(
                        binding.root,
                        "Usuario o contraseña incorrectos",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Botón REGISTRARSE - cuando el usuario pulsa "Registrarse"
        binding.btnRegistrarse.setOnClickListener {
            // Navegamos a la pantalla de registro
            // findNavController() es el GPS que nos lleva de un fragment a otro
            findNavController().navigate(R.id.action_loginFragment_to_registroFragment)
        }
    }
}