package com.example.contacts

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import java.io.File
import java.io.IOException

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CONTACT = "extra_contact"
        private const val STATE_PHOTO = "state_photo"
        private const val STATE_TMP = "state_tmp"
    }

    private lateinit var contact: Contact
    private lateinit var imgPhoto: ImageView
    private lateinit var edtNom: EditText
    private lateinit var edtPrenom: EditText
    private lateinit var edtTel: EditText
    private lateinit var edtEmail: EditText

    private var photoPath: String? = null     // photo courante (peut être modifiée)
    private var pendingCameraFile: File? = null

    // --- Galerie ---
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) {
            toast(R.string.msg_photo_cancelled)        // sélection annulée
            return@registerForActivityResult
        }
        val copy = copyToInternalStorage(uri)
        if (copy != null) setPhoto(copy.absolutePath) else toast(R.string.err_photo)
    }

    // --- Caméra ---
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null && file.length() > 0) {
            setPhoto(file.absolutePath)
        } else {
            file?.delete()
            toast(R.string.msg_photo_cancelled)
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera() else toast(R.string.err_camera_denied)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        title = getString(R.string.title_detail)

        val received = IntentCompat.getParcelableExtra(intent, EXTRA_CONTACT, Contact::class.java)
        if (received == null) { finish(); return }
        contact = received

        imgPhoto = findViewById(R.id.imgPhoto)
        edtNom = findViewById(R.id.edtNom)
        edtPrenom = findViewById(R.id.edtPrenom)
        edtTel = findViewById(R.id.edtTel)
        edtEmail = findViewById(R.id.edtEmail)

        photoPath = savedInstanceState?.getString(STATE_PHOTO) ?: contact.photoPath
        pendingCameraFile = savedInstanceState?.getString(STATE_TMP)?.let { File(it) }

        if (savedInstanceState == null) {
            edtNom.setText(contact.nom)
            edtPrenom.setText(contact.prenom)
            edtTel.setText(contact.telephone)
            edtEmail.setText(contact.email)
        }
        ImageUtils.show(imgPhoto, photoPath, 600)

        findViewById<Button>(R.id.btnGallery).setOnClickListener { pickFromGallery() }
        findViewById<Button>(R.id.btnCamera).setOnClickListener { onCameraClicked() }
        findViewById<Button>(R.id.btnCall).setOnClickListener { call() }
        findViewById<Button>(R.id.btnEmail).setOnClickListener { sendEmail() }
        findViewById<Button>(R.id.btnSave).setOnClickListener { save() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            setResult(RESULT_CANCELED)      // aucune modification renvoyée
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_PHOTO, photoPath)
        outState.putString(STATE_TMP, pendingCameraFile?.absolutePath)
    }

    // ---------- Intents implicites ----------

    private fun call() {
        val tel = edtTel.text.toString().trim()
        if (tel.isEmpty()) { edtTel.error = getString(R.string.msg_fill_phone); return }
        // ACTION_DIAL : ouvre le composeur, ne nécessite aucune permission
        safeStart(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(tel))))
    }

    private fun sendEmail() {
        val mail = edtEmail.text.toString().trim()
        if (mail.isEmpty()) { edtEmail.error = getString(R.string.msg_fill_email); return }
        if (!Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            edtEmail.error = getString(R.string.err_email); return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$mail"))
            .putExtra(Intent.EXTRA_EMAIL, arrayOf(mail))
        safeStart(intent)
    }

    private fun safeStart(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            toast(R.string.err_no_app)
        }
    }

    // ---------- Photo ----------

    private fun pickFromGallery() {
        try {
            galleryLauncher.launch("image/*")
        } catch (e: ActivityNotFoundException) {
            toast(R.string.err_no_app)
        }
    }

    private fun onCameraClicked() {
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            toast(R.string.err_no_camera); return
        }
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun launchCamera() {
        try {
            val file = newPhotoFile()
            pendingCameraFile = file
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            cameraLauncher.launch(uri)
        } catch (e: ActivityNotFoundException) {
            toast(R.string.err_no_app)
        } catch (e: IOException) {
            toast(R.string.err_photo)
        }
    }

    private fun newPhotoFile(): File {
        val dir = File(filesDir, "photos").apply { mkdirs() }
        return File(dir, "contact_${contact.id}_${System.currentTimeMillis()}.jpg")
    }

    /** Copie l'image choisie dans le stockage interne pour qu'elle reste disponible. */
    private fun copyToInternalStorage(uri: Uri): File? = try {
        val out = newPhotoFile()
        val input = contentResolver.openInputStream(uri)
        if (input == null) {
            null
        } else {
            input.use { src -> out.outputStream().use { src.copyTo(it) } }
            out
        }
    } catch (e: Exception) {
        null
    }

    private fun setPhoto(path: String) {
        photoPath = path
        ImageUtils.show(imgPhoto, path, 600)
    }

    // ---------- Enregistrer ----------

    private fun save() {
        val nom = edtNom.text.toString().trim()
        val prenom = edtPrenom.text.toString().trim()
        val tel = edtTel.text.toString().trim()
        val mail = edtEmail.text.toString().trim()

        var ok = true
        if (nom.isEmpty()) { edtNom.error = getString(R.string.err_required); ok = false }
        if (prenom.isEmpty()) { edtPrenom.error = getString(R.string.err_required); ok = false }
        if (tel.isEmpty()) { edtTel.error = getString(R.string.err_required); ok = false }
        if (mail.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            edtEmail.error = getString(R.string.err_email); ok = false
        }
        if (!ok) return

        val updated = contact.copy(
            nom = nom, prenom = prenom, telephone = tel, email = mail, photoPath = photoPath
        )
        setResult(RESULT_OK, Intent().putExtra(EXTRA_CONTACT, updated))
        toast(R.string.msg_saved)
        finish()
    }

    private fun toast(resId: Int) = Toast.makeText(this, resId, Toast.LENGTH_SHORT).show()
}
