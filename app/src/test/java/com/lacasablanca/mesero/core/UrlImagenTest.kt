package com.lacasablanca.mesero.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Resolvedor de imagenes relativas contra la URL base de la app (PRB-99). */
class UrlImagenTest {

    private val baseUrl = "https://casa-blanca.example/"

    @Test
    fun `una url absoluta https se respeta sin cambios`() {
        val absoluta = "https://cdn.example/platos/ceviche.jpg"

        assertEquals(absoluta, resolverUrlImagen(baseUrl, absoluta))
    }

    @Test
    fun `una url absoluta http se respeta sin cambios`() {
        val absoluta = "http://192.168.1.10:8080/static/platos/ceviche.jpg"

        assertEquals(absoluta, resolverUrlImagen(baseUrl, absoluta))
    }

    @Test
    fun `una ruta static se resuelve contra la base`() {
        val resultado = resolverUrlImagen(baseUrl, "/static/catalogo/img/platos/ceviche.jpg")

        assertEquals(
            "https://casa-blanca.example/static/catalogo/img/platos/ceviche.jpg",
            resultado
        )
    }

    @Test
    fun `una ruta relativa sin barra inicial tambien se resuelve`() {
        val resultado = resolverUrlImagen(baseUrl, "static/platos/tiradito.jpg")

        assertEquals("https://casa-blanca.example/static/platos/tiradito.jpg", resultado)
    }

    @Test
    fun `la base con prefijo de ruta se conserva`() {
        val resultado = resolverUrlImagen(
            "https://casa-blanca.example/servidor/",
            "/static/platos/ceviche.jpg"
        )

        assertEquals(
            "https://casa-blanca.example/servidor/static/platos/ceviche.jpg",
            resultado
        )
    }

    @Test
    fun `respeta base dinamica distinta a buildconfig`() {
        val resultado = resolverUrlImagen(
            "https://otro-servidor/",
            "/static/catalogo/img/platos/ceviche.png"
        )

        assertEquals(
            "https://otro-servidor/static/catalogo/img/platos/ceviche.png",
            resultado
        )
    }

    @Test
    fun `una imagen vacia devuelve null`() {
        assertNull(resolverUrlImagen(baseUrl, ""))
    }

    @Test
    fun `una imagen nula devuelve null`() {
        assertNull(resolverUrlImagen(baseUrl, null))
    }

    @Test
    fun `una imagen con solo espacios devuelve null`() {
        assertNull(resolverUrlImagen(baseUrl, "   "))
    }
}
