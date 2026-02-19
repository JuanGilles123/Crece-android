import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import java.io.File

// Script para subir el APK a Supabase Storage
// Ejecutar desde el directorio del proyecto Android

fun main() {
    val supabaseUrl = "https://ywilkhfkuwhsjvojocso.supabase.co"
    val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inl3aWxraGZrdXdoc2p2b2pvY3NvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTgwNjk5ODEsImV4cCI6MjA3MzY0NTk4MX0.QoFH7xBN9vYDZXAu_uOdUr8gHhCoFoW6Fz1SFSK5XuI"
    
    val client = createSupabaseClient(supabaseUrl, supabaseKey) {
        install(Storage)
    }
    
    val apkFile = File("crece-v1.0.apk")
    val bucket = client.storage.from("app-updates")
    
    println("Subiendo APK a Supabase Storage...")
    bucket.upload("crece-v1.0.apk", apkFile.readBytes()) {
        upsert = true
    }
    
    val publicUrl = bucket.publicUrl("crece-v1.0.apk")
    println("✅ APK subido exitosamente!")
    println("URL pública: $publicUrl")
}
