package com.example.onlineservice.helpers

class Config {
    companion object {
        const val SPLASH_SCREEN_DELAY: Long = 3500
        // Gunakan http://10.0.2.2:3000/ untuk Android Emulator,
        // atau IP LAN PC (http://192.168.1.174:3000/) untuk perangkat fisik di Wi-Fi yang sama.
        const val BASE_URL = "http://192.168.1.10:3000/"
        const val PROFILE_IMAGE_URL = BASE_URL + "profile_images/"
        const val IMAGE_URL = BASE_URL + "service_images/"
        const val EXTRA_JASA = "SEND_JASA"
    }
}
