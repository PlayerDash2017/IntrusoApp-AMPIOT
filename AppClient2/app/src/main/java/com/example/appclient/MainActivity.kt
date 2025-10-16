package com.example.appclient // Asegúrate de que el paquete sea correcto

import java.io.*
import java.net.Socket
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color

class MainActivity : AppCompatActivity() {

    private lateinit var detectButton: Button
    private lateinit var statusText: TextView
    // CRUCIAL: Reemplaza ESTA IP por la IP real del dispositivo que ejecuta AppServer
    private val SERVER_IP = "10.0.2.16"//"192.168.1.100"
    private val PORT = 8080

    private var socket: Socket? = null
    private var output: PrintWriter? = null
    private var input: BufferedReader? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Asegúrate de que tu archivo XML se llama activity_main.xml
        setContentView(R.layout.activity_main)

        detectButton = findViewById(R.id.btnDetect) // ID del Button
        statusText = findViewById(R.id.txtStatus) // ID del TextView

        // 1. Iniciar el hilo del Cliente para conectarse y escuchar
        Thread {
            try {
                runOnUiThread {
                    statusText.text = "Conectando a Servidor..."
                    statusText.setTextColor(Color.GRAY)
                }

                socket = Socket(SERVER_IP, PORT)
                output = PrintWriter(socket!!.getOutputStream(), true)
                input = BufferedReader(InputStreamReader(socket!!.getInputStream()))

                runOnUiThread {
                    statusText.text = "Conexión Exitosa."
                    statusText.setTextColor(Color.BLUE)
                }

                // Ciclo de escucha para el comando "RESET"
                var response: String?
                while (true) {
                    response = input!!.readLine()
                    if (response == "RESET") {
                        runOnUiThread {
                            statusText.text = "Alarma Restablecida por Dashboard"
                            statusText.setTextColor(Color.GREEN)
                            Toast.makeText(this, "Comando RESET recibido.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread { statusText.text = "Error de Conexión: ${e.message}" }
            }
        }.start()

        // 2. Listener para el botón de detección
        detectButton.setOnClickListener {
            // Envía la alerta si el output está inicializado (si la conexión fue exitosa)
            if (output != null) {
                output?.println("ALERTA")
                statusText.text = "Movimiento Detectado (ALERTA ENVIADA)"
                statusText.setTextColor(Color.RED)
                Toast.makeText(this, "ALERTA enviada.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Error: No conectado al servidor.", Toast.LENGTH_LONG).show()
            }
        }
    }
}