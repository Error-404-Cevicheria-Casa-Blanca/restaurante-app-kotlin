package com.lacasablanca.mesero.core

/**
 * Resuelve la URL de una imagen del catalogo contra la URL base del servidor.
 *
 * El backend devuelve `imagen_url` como ruta relativa ("/static/..."); Glide no
 * la resolvia contra el origen. Las rutas absolutas (http/https) se respetan y
 * una imagen vacia o nula se descarta.
 *
 * La base debe ser la configuracion efectiva del equipo
 * (`equipoPreferencias.urlActual()`), con `BuildConfig.BASE_URL` (inyectada con
 * -PbaseUrl) como fallback. Glide no pasa por el interceptor de OkHttp, por eso
 * no basta con la constante. Nunca se escribe un dominio en el codigo. (PRB-99)
 */
fun resolverUrlImagen(baseUrl: String, imagenUrl: String?): String? {
    val ruta = imagenUrl?.trim().orEmpty()
    if (ruta.isEmpty()) return null

    val esAbsoluta = ruta.startsWith("http://", ignoreCase = true) ||
        ruta.startsWith("https://", ignoreCase = true)
    if (esAbsoluta) return ruta

    return baseUrl.trimEnd('/') + "/" + ruta.trimStart('/')
}
