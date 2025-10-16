package com.example.appserver // Asegúrate de que el paquete sea correcto

import java.io.*
import java.net.ServerSocket
import java.net.Socket
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color // Para usar colores directamente

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var resetButton: Button
    private val PORT = 8080
    // Variable para enviar datos al Cliente, accesible por el botón de Reset.
    private var output: PrintWriter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Asegúrate de que tu archivo XML se llama activity_main.xml
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.txtStatus) // ID del TextView
        resetButton = findViewById(R.id.btnReset) // ID del Button

        // 1. Definir la acción del botón de RESET (FUERA DEL HILO DE RED)
        resetButton.setOnClickListener {
            // El envío debe hacerse en un nuevo hilo para no bloquear la UI.
            Thread {
                try {
                    // Envía el comando al Cliente
                    output?.println("RESET")
                    runOnUiThread {
                        statusText.text = "Sistema Restablecido"
                        statusText.setTextColor(Color.GREEN)
                        // Opcional: Cambia el color de fondo de la vista si lo tienes
                        // findViewById<View>(android.R.id.content).setBackgroundColor(Color.WHITE)
                        Toast.makeText(this, "Comando RESET enviado.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "Error al enviar RESET: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }.start()
        }

        // 2. Iniciar el hilo del Servidor para escuchar la conexión
        Thread {
            try {
                val serverSocket = ServerSocket(PORT)
                runOnUiThread {
                    statusText.text = "Servidor iniciado. Esperando conexión..."
                    statusText.setTextColor(Color.GRAY)
                }

                val clientSocket = serverSocket.accept() // Bloquea hasta que el Cliente se conecta

                // Inicializar el output y el input después de aceptar el cliente
                output = PrintWriter(clientSocket.getOutputStream(), true)
                val input = BufferedReader(InputStreamReader(clientSocket.getInputStream()))

                runOnUiThread {
                    statusText.text = "Cliente conectado. Esperando ALERTA..."
                    statusText.setTextColor(Color.BLUE)
                }

                var message: String?
                // Ciclo de escucha infinito
                while (true) {
                    message = input.readLine()
                    if (message == "ALERTA") {
                        // Lógica de Alarma
                        runOnUiThread {
                            statusText.text = "¡ALARMA ACTIVADA! ¡INTRUSIÓN!"
                            statusText.setTextColor(Color.RED)
                            // Opcional: Cambia el color de fondo para la alerta visual
                            // findViewById<View>(android.R.id.content).setBackgroundColor(Color.YELLOW)
                            Toast.makeText(this, "¡ALERTA RECIBIDA!", Toast.LENGTH_LONG).show()
                        }
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread { statusText.text = "Error del Servidor: ${e.message}" }
            }
        }.start()
    }
}