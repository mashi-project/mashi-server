package com.mashiverse

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.mashiverse.discord.MashiBot
import io.ktor.server.application.*
import kotlinx.coroutines.launch
import org.koin.ktor.ext.inject
import java.io.File

fun Application.init() {

    val bot by inject<MashiBot>()
    bot.start()

    initFirebase()
}

fun initFirebase() {
    if (FirebaseApp.getApps().isEmpty()) {
        val serviceAccountFile = File("firebase-adminsdk.json")
        val options = FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccountFile.inputStream()))
            .build()
        FirebaseApp.initializeApp(options)
    }
}