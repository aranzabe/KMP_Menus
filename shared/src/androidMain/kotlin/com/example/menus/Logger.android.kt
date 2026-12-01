package com.example.menus

import android.util.Log

actual fun registrarLog(tag: String, mensaje: String) {
    Log.d(tag, mensaje)
}
