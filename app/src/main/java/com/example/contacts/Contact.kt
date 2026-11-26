package com.example.contacts

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Contact(
    val id: Int,
    var nom: String,
    var prenom: String,
    var telephone: String,
    var email: String,
    var photoPath: String? = null   // chemin absolu d'un fichier dans le stockage interne
) : Parcelable
