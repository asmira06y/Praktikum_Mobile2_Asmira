package com.example.onlineservice

import com.example.onlineservice.helpers.Config
import com.example.onlineservice.models.DefaultResponse
import com.example.onlineservice.models.JasaResponse
import com.example.onlineservice.models.LoginResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    private val gson = Gson()

    @Test
    fun configUrls_areWellFormed() {
        assertTrue(Config.BASE_URL.endsWith("/"))
        assertEquals(Config.BASE_URL + "profile_images/", Config.PROFILE_IMAGE_URL)
        assertEquals(Config.BASE_URL + "service_images/", Config.IMAGE_URL)
    }

    @Test
    fun loginResponse_deserializesUserFields() {
        val json = """
            {
              "message": "Login berhasil",
              "error": false,
              "data": {
                "id": 1,
                "nama": "Depandi Enda",
                "tanggal_lahir": "22 Mei 1990",
                "jenis_kelamin": "Pria",
                "nomor_hp": "085274472585",
                "alamat": "Bengkalis",
                "email": "depandienda@gmail.com",
                "password": "secret",
                "gambar": "avatar.jpg"
              }
            }
        """.trimIndent()
        val parsed = gson.fromJson(json, LoginResponse::class.java)
        assertFalse(parsed.error)
        assertNotNull(parsed.data)
        assertEquals(1, parsed.data?.id)
        assertEquals("Depandi Enda", parsed.data?.nama)
        assertEquals("22 Mei 1990", parsed.data?.tanggalLahir)
        assertEquals("Pria", parsed.data?.jenisKelamin)
        assertEquals("085274472585", parsed.data?.nomorHP)
        assertEquals("avatar.jpg", parsed.data?.gambar)
    }

    @Test
    fun jasaResponse_deserializesList() {
        val json = """
            {
              "message": "Sukses menampilkan semua data jasa",
              "error": false,
              "data": [
                {
                  "id": 3,
                  "nama_penyedia": "Danu",
                  "nomor_hp": "085233333333",
                  "nama_jasa": "Service AC Danu",
                  "deskripsi_singkat": "Service AC Berkualitas",
                  "uraian_deskripsi": "Contoh Uraian Deskripsi",
                  "rating": 4,
                  "gambar": "file-1586609394527.jpg"
                }
              ]
            }
        """.trimIndent()
        val parsed = gson.fromJson(json, JasaResponse::class.java)
        assertFalse(parsed.error)
        assertEquals(1, parsed.data.size)
        assertEquals(3, parsed.data[0].idJasa)
        assertEquals("Danu", parsed.data[0].namaPenyedia)
        assertEquals("Service AC Danu", parsed.data[0].namaJasa)
        assertEquals(4, parsed.data[0].rating)
    }

    @Test
    fun defaultResponse_deserializesStatus() {
        val json = """{"message":"Berhasil menambahkan jasa","error":false}"""
        val parsed = gson.fromJson(json, DefaultResponse::class.java)
        assertFalse(parsed.error)
        assertEquals("Berhasil menambahkan jasa", parsed.message)
    }
}
