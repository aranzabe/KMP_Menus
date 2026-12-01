package com.example.menus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun registrarLog(tag: String, mensaje: String)