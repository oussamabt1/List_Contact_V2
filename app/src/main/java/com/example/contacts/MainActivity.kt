package com.example.contacts

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat

class MainActivity : AppCompatActivity() {

    private val contacts = mutableListOf(
        Contact(1, "Ben Ali", "Ahmed", "+216 20 123 456", "ahmed.benali@example.com"),
        Contact(2, "Trabelsi", "Sarra", "+216 21 234 567", "sarra.trabelsi@example.com"),
        Contact(3, "Gharbi", "Mohamed", "+216 22 345 678", "m.gharbi@example.com"),
        Contact(4, "Jlassi", "Yasmine", "+216 23 456 789", "yasmine.jlassi@example.com"),
        Contact(5, "Mansouri", "Karim", "+216 24 567 890", "karim.mansouri@example.com")
    )
    private lateinit var adapter: ContactAdapter

    // Mécanisme moderne de retour de résultat d'activité
    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) return@registerForActivityResult   // « Annuler » : rien à faire
        val data = result.data ?: return@registerForActivityResult
        val updated = IntentCompat.getParcelableExtra(
            data, DetailActivity.EXTRA_CONTACT, Contact::class.java
        ) ?: return@registerForActivityResult

        val index = contacts.indexOfFirst { it.id == updated.id }
        if (index >= 0) {
            contacts[index] = updated
            adapter.notifyDataSetChanged()      // actualisation immédiate (texte + photo)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        adapter = ContactAdapter(this, contacts)
        val list = findViewById<ListView>(R.id.listContacts)
        list.adapter = adapter

        list.setOnItemClickListener { _, _, position, _ ->
            // Intent explicite
            val intent = Intent(this, DetailActivity::class.java)
                .putExtra(DetailActivity.EXTRA_CONTACT, contacts[position])
            detailLauncher.launch(intent)
        }
    }
}
