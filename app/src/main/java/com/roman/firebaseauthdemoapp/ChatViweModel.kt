package com.roman.firebaseauthdemoapp


import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    val messageList by lazy {
        mutableStateListOf<MessageModel>()
    }

    // 🔄 Actualizado a Gemini 2.5 Flash y SDK 0.9.1
    private val generativeModel: GenerativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = Constants.apiKey
    )

    fun sendMessage(question: String) {
        viewModelScope.launch {
            try {
                // Crear historial de conversación
                val chatHistory: List<Content> = messageList.map {
                    content(it.role) { text(it.message) }
                }

                // Iniciar sesión de chat con historial
                val chat = generativeModel.startChat(
                    history = chatHistory
                )

                // Agregar mensaje del usuario
                messageList.add(MessageModel(question, "user"))
                // Mostrar indicador temporal
                messageList.add(MessageModel("Typing...", "model"))

                // Enviar mensaje al modelo
                val response = chat.sendMessage(question)

                // Actualizar lista con respuesta
                messageList.removeLast()
                messageList.add(
                    MessageModel(
                        response.text.orEmpty(),
                        "model"
                    )
                )
            } catch (e: Exception) {
                // Manejo de errores mejorado
                if (messageList.isNotEmpty() && messageList.last().message == "Typing...") {
                    messageList.removeLast()
                }
                messageList.add(MessageModel("Error: ${e.message ?: "Error desconocido"}", "model"))
            }
        }
    }
}
