# TP Android — Liste de contacts (V2)

Application Kotlin / XML : `MainActivity` (ListView personnalisée) et `DetailActivity`
(édition, appel, e-mail, photo galerie/caméra, enregistrer/annuler).

## Ouvrir le projet
Android Studio > File > Open > dossier `List_Contacts_V2` > Sync Gradle > Run (émulateur ou téléphone, API 24+).

## Points clés
- Intent explicite + `Parcelable` pour transmettre le contact
- `registerForActivityResult` (StartActivityForResult) pour renvoyer les modifications
- Intents implicites : `ACTION_DIAL` (tel:) et `ACTION_SENDTO` (mailto:)
- Galerie : `GetContent("image/*")` ; caméra : `TakePicture` + `FileProvider` + permission CAMERA
- Cas gérés : champs vides, sélection photo annulée, aucune appli compatible, caméra absente/refusée
