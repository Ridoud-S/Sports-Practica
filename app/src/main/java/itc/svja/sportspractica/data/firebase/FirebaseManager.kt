package itc.svja.sportspractica.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirebaseManager {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    // Obtener el ID del usuario actual (o "invitado" si no está autenticado)
    val currentUserId: String?
        get() = auth.currentUser?.uid

    val isUserAuthenticated: Boolean
        get() = auth.currentUser != null

    // Registrar usuario
    suspend fun registerUser(email: String, pass: String): Boolean {
        return try {
            auth.createUserWithEmailAndPassword(email, pass).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // Iniciar Sesión
    suspend fun loginUser(email: String, pass: String): Boolean {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // Cerrar Sesión
    fun logout() {
        auth.signOut()
    }

    // Guardar favorito en la subcolección del usuario (Multi-usuario)
    suspend fun addFavorite(idExterno: String, tipo: String, titulo: String, imagenUrl: String, descripcion: String = ""): Boolean {
        val uid = currentUserId ?: return false // Si es invitado, no hace nada
        val fav = mapOf(
            "idExterno" to idExterno,
            "tipo" to tipo,
            "titulo" to titulo,
            "imagenUrl" to imagenUrl,
            "descripcion" to descripcion,
            "timestamp" to System.currentTimeMillis()
        )
        return try {
            db.collection("users")
                .document(uid)
                .collection("favorites")
                .document(idExterno)
                .set(fav)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // Eliminar favorito
    suspend fun removeFavorite(idExterno: String): Boolean {
        val uid = currentUserId ?: return false
        return try {
            db.collection("users")
                .document(uid)
                .collection("favorites")
                .document(idExterno)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // Verificar si un elemento ya es favorito
    suspend fun isFavorite(idExterno: String): Boolean {
        val uid = currentUserId ?: return false
        return try {
            val document = db.collection("users")
                .document(uid)
                .collection("favorites")
                .document(idExterno)
                .get()
                .await()
            document.exists()
        } catch (e: Exception) {
            false
        }
    }

    // Obtener la lista de favoritos del usuario autenticado
    suspend fun getFavorites(): List<itc.svja.sportspractica.data.model.SportElement> {
        val uid = currentUserId ?: return emptyList()
        return try {
            val snapshot = db.collection("users")
                .document(uid)
                .collection("favorites")
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                val idExterno = doc.getString("idExterno") ?: return@mapNotNull null
                val tipo = doc.getString("tipo") ?: "NOTICIA"
                val titulo = doc.getString("titulo") ?: ""
                val imagenUrl = doc.getString("imagenUrl") ?: ""
                val descripcion = doc.getString("descripcion") ?: "Elemento favorito"
                itc.svja.sportspractica.data.model.SportElement(
                    id = idExterno,
                    titulo = titulo,
                    descripcion = descripcion,
                    imagenUrl = imagenUrl,
                    tipo = tipo
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}