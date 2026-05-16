# Rapport Global Detaille - Patient Home + Redirection Par Role

Ce rapport explique les changements realises autour de l'ecran **Patient Home** apres login, de la liste horizontale des medecins recents, des nouveaux drawables, de l'ajout de RecyclerView et de la redirection par role depuis `LoginActivity`.

Il couvre les fichiers principaux visibles dans le changement :

- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/layout/activity_patient_home.xml`
- `app/src/main/res/layout/item_recent_doctor.xml`
- `app/src/main/java/com/example/gestion_rendez_vous/PatientHomeActivity.java`
- `app/src/main/java/com/example/gestion_rendez_vous/RecentDoctor.java`
- `app/src/main/java/com/example/gestion_rendez_vous/RecentDoctorAdapter.java`
- `app/src/main/java/com/example/gestion_rendez_vous/LoginActivity.java`
- les nouveaux fichiers `res/drawable/bg_*.xml`

La compilation a ete verifiee avec :

```text
.\gradlew.bat :app:assembleDebug
BUILD SUCCESSFUL
```

---

## 1. Objectif General

L'objectif etait de convertir la page HTML/CSS **Patient Dashboard** en Android Java/XML, puis de connecter cette page au flux de login.

Le resultat attendu :

1. Creer un ecran Android `PatientHomeActivity`.
2. Creer un layout XML `activity_patient_home.xml`.
3. Reproduire le design HTML :
   - top app bar ;
   - message de bienvenue ;
   - recherche ;
   - bouton/card `Prendre RDV` ;
   - carte prochain rendez-vous ;
   - liste horizontale de medecins recents ;
   - bottom navigation.
4. Afficher dynamiquement le prenom du patient connecte.
5. Rediriger vers cet ecran apres login si `role = "patient"`.

---

## 2. Resume Des Fichiers Modifies ou Ajoutes

| Fichier | Type | Action | Role |
|---|---|---|---|
| `app/build.gradle.kts` | Gradle | Modifie | Ajout de RecyclerView |
| `AndroidManifest.xml` | Manifest | Modifie | Declaration de `PatientHomeActivity` |
| `activity_patient_home.xml` | Layout XML | Ajoute | Ecran d'accueil patient |
| `item_recent_doctor.xml` | Layout XML | Ajoute | Item pour le RecyclerView horizontal |
| `PatientHomeActivity.java` | Java Activity | Ajoute | Logique de l'ecran patient |
| `RecentDoctor.java` | Java model | Ajoute | Modele d'un medecin recent |
| `RecentDoctorAdapter.java` | RecyclerView adapter | Ajoute | Affichage des medecins dans RecyclerView |
| `LoginActivity.java` | Java Activity | Modifie | Login Firebase + redirection par role |
| `bg_appointment_card.xml` | Drawable | Ajoute | Fond bleu carte rendez-vous |
| `bg_bottom_nav.xml` | Drawable | Ajoute | Fond de la barre de navigation basse |
| `bg_bottom_nav_active.xml` | Drawable | Ajoute | Fond de l'onglet actif |
| `bg_card.xml` | Drawable | Ajoute | Fond blanc de carte |
| `bg_date_pill.xml` | Drawable | Ajoute | Badge date/heure |
| `bg_patient_avatar.xml` | Drawable | Ajoute | Cercle avatar patient/medecin |
| `bg_primary_circle.xml` | Drawable | Ajoute | Cercle bleu clair pour action principale |
| `bg_search_input.xml` | Drawable | Ajoute | Fond arrondi de la barre de recherche |

---

## 3. Modification Gradle

Fichier :

```text
app/build.gradle.kts
```

Ligne ajoutee :

```kotlin
implementation("androidx.recyclerview:recyclerview:1.4.0")
```

### Pourquoi ?

La page HTML contient une section :

```text
Medecins consultes recemment
```

avec plusieurs cartes horizontales.

Pour respecter cette structure de liste horizontale, on a choisi un `RecyclerView`.

RecyclerView est le composant Android standard pour afficher :

- des listes ;
- des grilles ;
- des listes horizontales ;
- des donnees dynamiques.

---

## 4. Declaration Dans AndroidManifest

Fichier :

```text
app/src/main/AndroidManifest.xml
```

Activity ajoutee :

```xml
<activity
    android:name=".PatientHomeActivity"
    android:exported="false" />
```

### Pourquoi ?

Android doit connaitre chaque Activity que l'application peut ouvrir.

`exported="false"` signifie :

- cette Activity n'est pas ouverte directement par le systeme ;
- elle est ouverte depuis l'application, par exemple depuis `LoginActivity`.

---

## 5. Layout Principal : `activity_patient_home.xml`

Fichier :

```text
app/src/main/res/layout/activity_patient_home.xml
```

Ce fichier correspond a la conversion de la page HTML/CSS patient dashboard.

### Structure generale

La racine est :

```xml
<androidx.constraintlayout.widget.ConstraintLayout>
```

Pourquoi `ConstraintLayout` ?

Parce qu'il permet de fixer :

- la top app bar en haut ;
- la bottom navigation en bas ;
- le contenu scrollable entre les deux.

Structure simplifiee :

```text
ConstraintLayout
├── LinearLayout topAppBar
├── NestedScrollView contentScroll
│   └── LinearLayout content
│       ├── greetingSection
│       ├── searchContainer
│       ├── cardBookAppointment
│       ├── cardNextAppointment
│       └── recyclerRecentDoctors
└── LinearLayout bottomNav
```

---

## 6. Top App Bar

Dans le HTML :

```html
<header>
    avatar
    MediRendezVous
    notifications
</header>
```

En XML Android :

```xml
<LinearLayout
    android:id="@+id/topAppBar"
    android:layout_height="64dp"
    android:background="@color/medir_surface"
    android:elevation="3dp">
```

Elle contient :

- un avatar placeholder ;
- le titre `MediRendezVous` ;
- un bouton notification.

### Avatar

Le HTML utilisait une image web.

Dans Android XML, les URLs web ne sont pas chargees directement sans bibliotheque comme Glide/Picasso.

Donc l'image a ete remplacee par :

```xml
<FrameLayout android:background="@drawable/bg_patient_avatar">
    <ImageView android:src="@drawable/ic_signup_patient_person" />
</FrameLayout>
```

Cela donne un cercle bleu clair avec une icone locale.

### Notification

L'icone exacte `notifications` n'existait pas dans `res/drawable`.

Le XML contient donc un commentaire :

```xml
<!-- Icone exacte "notifications" absente : ic_info est utilisee comme icone locale proche. -->
```

et utilise :

```xml
@drawable/ic_info
```

---

## 7. Section Greeting Dynamique

Dans le HTML :

```html
Bonjour, Jean !
```

Dans Android, ce texte ne reste pas statique.

Le layout contient :

```xml
<TextView
    android:id="@+id/textGreeting"
    android:text="Bonjour, Patient !" />
```

Le texte par defaut est :

```text
Bonjour, Patient !
```

Puis `PatientHomeActivity` remplace dynamiquement ce texte apres lecture Firestore.

### Comportement voulu

Si Firestore contient :

```text
fullName = "Jean Dupont"
```

alors l'ecran affiche :

```text
Bonjour, Jean !
```

---

## 8. Barre De Recherche

Dans le HTML :

```html
placeholder="Rechercher un médecin ou une spécialité"
```

En XML :

```xml
<EditText
    android:id="@+id/editTextSearch"
    android:hint="Rechercher un médecin ou une spécialité" />
```

Le fond de la recherche est :

```xml
android:background="@drawable/bg_search_input"
```

### Pourquoi un drawable ?

Le HTML avait :

- fond blanc ;
- coins tres arrondis ;
- bordure claire ;
- ombre legere.

Android reproduit cela avec `bg_search_input.xml`.

---

## 9. Carte `Prendre RDV`

Dans le HTML :

```html
button
└── calendar_add_on
└── Prendre RDV
```

En XML :

```xml
<com.google.android.material.card.MaterialCardView
    android:id="@+id/cardBookAppointment">
```

Le bouton HTML a ete converti en `MaterialCardView` cliquable pour garder l'effet de carte large.

L'icone exacte `calendar_add_on` n'existe pas.

Donc le XML utilise :

```xml
@drawable/ic_medical_services
```

avec un commentaire explicatif.

---

## 10. Carte Prochain Rendez-vous

Dans le HTML :

```text
Prochain Rendez-vous
15 Oct à 10:30
Dr. Sophie Martin
Cardiologue
Détails
```

En Android XML, cette section est reproduite avec :

- un titre ;
- une card bleue ;
- un badge date ;
- un avatar medecin placeholder ;
- nom du medecin ;
- specialite ;
- bouton `Détails`.

Fond principal :

```xml
@drawable/bg_appointment_card
```

Badge date :

```xml
@drawable/bg_date_pill
```

Bouton detail :

```xml
<com.google.android.material.button.MaterialButton
    android:id="@+id/buttonAppointmentDetails"
    android:text="Détails" />
```

---

## 11. RecyclerView Des Medecins Recents

Le HTML contient plusieurs cartes horizontales :

```text
Dr. Dubois - Generaliste
Dr. Leroux - Dermatologue
Trouver - un specialiste
```

Pour reproduire cela, un `RecyclerView` horizontal a ete ajoute.

Dans `activity_patient_home.xml` :

```xml
<androidx.recyclerview.widget.RecyclerView
    android:id="@+id/recyclerRecentDoctors" />
```

Dans Java :

```java
recyclerRecentDoctors.setLayoutManager(
    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
);
```

Cela signifie :

- liste horizontale ;
- defilement gauche/droite ;
- comportement propre pour plusieurs cartes.

---

## 12. Item RecyclerView : `item_recent_doctor.xml`

Fichier :

```text
app/src/main/res/layout/item_recent_doctor.xml
```

Ce layout represente une carte medecin.

Structure :

```text
MaterialCardView
└── LinearLayout vertical
    ├── avatar rond
    ├── nom du medecin
    └── specialite
```

IDs importants :

```xml
@+id/textDoctorName
@+id/textDoctorSpecialty
```

Ces IDs sont utilises dans l'adapter Java pour afficher les donnees.

---

## 13. Modele Java : `RecentDoctor.java`

Fichier :

```text
app/src/main/java/com/example/gestion_rendez_vous/RecentDoctor.java
```

Role :

Representer un medecin recent.

Champs :

```java
private final String name;
private final String specialty;
```

Exemple :

```java
new RecentDoctor("Dr. Dubois", "Generaliste")
```

Pourquoi un modele ?

Parce que RecyclerView a besoin d'une liste d'objets a afficher.

---

## 14. Adapter Java : `RecentDoctorAdapter.java`

Fichier :

```text
app/src/main/java/com/example/gestion_rendez_vous/RecentDoctorAdapter.java
```

Role :

Faire le lien entre :

```text
List<RecentDoctor>
```

et :

```text
item_recent_doctor.xml
```

Methodes importantes :

| Methode | Role |
|---|---|
| `onCreateViewHolder()` | Cree une vue item depuis XML |
| `onBindViewHolder()` | Remplit l'item avec les donnees |
| `getItemCount()` | Indique le nombre d'elements |

Dans `onBindViewHolder()` :

```java
RecentDoctor doctor = doctors.get(position);
holder.textDoctorName.setText(doctor.getName());
holder.textDoctorSpecialty.setText(doctor.getSpecialty());
```

Cela affiche le nom et la specialite.

---

## 15. Activity Patient : `PatientHomeActivity.java`

Fichier :

```text
app/src/main/java/com/example/gestion_rendez_vous/PatientHomeActivity.java
```

Role :

- charger le layout patient ;
- initialiser Firebase Auth et Firestore ;
- connecter les vues XML avec `findViewById` ;
- afficher la liste horizontale des medecins ;
- charger le prenom du patient connecte ;
- gerer les clics simples avec des Toast.

### Initialisation

```java
firebaseAuth = FirebaseAuth.getInstance();
firestore = FirebaseFirestore.getInstance();
```

### Binding

```java
textGreeting = findViewById(R.id.textGreeting);
recyclerRecentDoctors = findViewById(R.id.recyclerRecentDoctors);
```

### Ordre logique

Dans `onCreate()` :

```java
bindViews();
setupRecentDoctors();
setupClickListeners();
loadConnectedPatientName();
```

Cela signifie :

1. Lier les vues.
2. Configurer la liste de medecins.
3. Ajouter les clics.
4. Charger le nom du patient.

---

## 16. Nom Patient Dynamique

Methode :

```java
private void loadConnectedPatientName()
```

Elle fait :

```java
FirebaseUser currentUser = firebaseAuth.getCurrentUser();
```

Si aucun utilisateur n'est connecte :

```java
redirectToLogin();
```

Sinon :

```java
firestore.collection("users")
        .document(currentUser.getUid())
        .get()
```

Puis elle lit :

```java
String fullName = documentSnapshot.getString("fullName");
```

Ensuite :

```java
String firstName = extractFirstName(fullName);
textGreeting.setText("Bonjour, " + firstName + " !");
```

### Exemple

Firestore :

```text
fullName = "Jean Dupont"
```

Affichage :

```text
Bonjour, Jean !
```

Si `fullName` est vide :

```text
Bonjour, Patient !
```

---

## 17. Methode `extractFirstName()`

Code :

```java
private String extractFirstName(String fullName) {
    if (fullName == null || fullName.trim().isEmpty()) {
        return "Patient";
    }

    String[] parts = fullName.trim().split("\\s+");
    if (parts.length == 0 || parts[0].isEmpty()) {
        return "Patient";
    }

    return parts[0];
}
```

### Role

Extraire seulement le prenom depuis le nom complet.

Exemples :

| `fullName` | Resultat |
|---|---|
| `Jean Dupont` | `Jean` |
| `Sara` | `Sara` |
| vide | `Patient` |
| `null` | `Patient` |

---

## 18. Redirection Si Aucun Utilisateur Connecte

Methode :

```java
private void redirectToLogin()
```

Si `PatientHomeActivity` est ouverte sans session Firebase active, elle redirige vers `LoginActivity`.

Cela evite qu'un utilisateur non connecte voie l'espace patient.

---

## 19. Redirection Par Role Depuis Login

Fichier :

```text
LoginActivity.java
```

Avant, le login affichait seulement un Toast placeholder.

Maintenant, il fait :

1. Connexion Firebase :

```java
firebaseAuth.signInWithEmailAndPassword(email, password)
```

2. Recuperation du UID :

```java
user.getUid()
```

3. Lecture Firestore :

```java
firestore.collection("users").document(uid).get()
```

4. Lecture du role :

```java
String role = documentSnapshot.getString("role");
```

5. Si role patient :

```java
Intent intent = new Intent(LoginActivity.this, PatientHomeActivity.class);
startActivity(intent);
finish();
```

### Structure Firestore attendue

```text
users/{uid}
├── fullName: "Jean Dupont"
├── email: "jean@email.com"
├── phone: "0612345678"
└── role: "patient"
```

Le role doit etre exactement :

```text
patient
```

en minuscules.

---

## 20. Drawables Ajoutes

### `bg_appointment_card.xml`

Fond bleu de la carte prochain rendez-vous.

```xml
<solid android:color="@color/medir_primary" />
<corners android:radius="12dp" />
```

### `bg_bottom_nav.xml`

Fond blanc de la bottom navigation, avec coins arrondis en haut.

### `bg_bottom_nav_active.xml`

Fond vert clair de l'onglet actif `Home`.

### `bg_card.xml`

Fond blanc de carte avec bordure claire.

### `bg_date_pill.xml`

Badge semi-transparent pour la date du rendez-vous.

### `bg_patient_avatar.xml`

Cercle bleu clair pour avatar patient ou medecin.

### `bg_primary_circle.xml`

Cercle bleu clair utilise dans la card `Prendre RDV`.

### `bg_search_input.xml`

Fond blanc arrondi de la barre de recherche.

---

## 21. Pourquoi Les Images Web Ont Ete Remplacees

Le HTML utilise des images distantes :

```html
src="https://lh3.googleusercontent.com/..."
```

En Android XML natif, charger une image par URL n'est pas direct.

Il faudrait une bibliotheque comme :

- Glide ;
- Picasso ;
- Coil.

Pour respecter la contrainte de ne pas ajouter de dependances inutiles, les images web ont ete remplacees par :

- cercles de fond ;
- icones locales dans `res/drawable`.

---

## 22. Clics Placeholders Dans PatientHomeActivity

Les boutons ont des comportements simples pour l'instant :

| Vue | Action actuelle |
|---|---|
| Notifications | Toast `Notifications a ajouter` |
| Prendre RDV | Toast `Prise de rendez-vous a ajouter` |
| Details | Toast `Details du rendez-vous a ajouter` |
| Home | Toast `Accueil patient` |
| Schedule | Toast `Planning a ajouter` |
| Records | Toast `Dossiers a ajouter` |
| Profile | Toast `Profil a ajouter` |

Pourquoi ?

Parce que le but actuel est de convertir l'ecran et de preparer la structure, pas encore de creer tous les modules metier.

---

## 23. Tests Effectues

Commande :

```text
.\gradlew.bat :app:assembleDebug
```

Resultat :

```text
BUILD SUCCESSFUL
```

Cela confirme :

- RecyclerView est bien resolu ;
- les layouts XML sont valides ;
- les drawables existent ;
- `PatientHomeActivity` compile ;
- `RecentDoctorAdapter` compile ;
- `LoginActivity` compile avec FirebaseAuth et Firestore ;
- le manifest est coherent.

---

## 24. Tests A Faire Manuellement

### Test 1 : login patient

Firestore :

```text
users/{uid}.role = "patient"
users/{uid}.fullName = "Jean Dupont"
```

Resultat attendu :

```text
LoginActivity -> PatientHomeActivity
Bonjour, Jean !
```

### Test 2 : utilisateur non connecte

Ouvrir `PatientHomeActivity` sans session Firebase.

Resultat attendu :

```text
Redirection vers LoginActivity
```

### Test 3 : nom absent

Firestore sans `fullName`.

Resultat attendu :

```text
Bonjour, Patient !
```

### Test 4 : RecyclerView

Verifier que les 3 cartes s'affichent horizontalement :

```text
Dr. Dubois
Dr. Leroux
Trouver
```

### Test 5 : layout mobile

Verifier :

- top bar visible ;
- contenu scrollable ;
- bottom nav fixe ;
- pas de chevauchement visuel.

---

## 25. Points A Ameliorer Plus Tard

| Point | Description |
|---|---|
| Vraies icones bottom nav | Ajouter `home`, `calendar_today`, `folder_shared`, `person`, `notifications`, `search` |
| Vraies images medecins | Ajouter Glide/Picasso ou stocker images localement |
| Donnees rendez-vous dynamiques | Lire `appointments` depuis Firestore |
| Medecins recents dynamiques | Lire les medecins depuis Firestore |
| Navigation bottom nav | Creer les ecrans Schedule, Records, Profile |
| Prise de RDV | Creer l'ecran de reservation |
| Deconnexion patient | Ajouter un bouton logout si besoin |
| Textes dans `strings.xml` | Remplacer les textes hardcodes |
| Accents | Certains fichiers existants ont encore des caracteres mal encodes |

---

## 26. Resume Pedagogique

Ce changement montre plusieurs concepts Android importants :

### Activity

`PatientHomeActivity` est un ecran Java.

### Layout XML

`activity_patient_home.xml` definit l'apparence de l'ecran.

### Drawable

Les fichiers `bg_*.xml` definissent les formes :

- cartes ;
- cercles ;
- badges ;
- fonds arrondis.

### RecyclerView

RecyclerView permet d'afficher une liste horizontale de medecins.

Il utilise :

- un modele : `RecentDoctor`;
- un item XML : `item_recent_doctor.xml`;
- un adapter : `RecentDoctorAdapter`.

### FirebaseAuth

FirebaseAuth sait qui est connecte.

### Firestore

Firestore donne les informations du profil :

- `fullName`;
- `role`.

### Intent

Intent permet de naviguer :

```text
LoginActivity -> PatientHomeActivity
```

---

## 27. Conclusion

L'ecran Patient Home est maintenant integre au projet.

Le flux principal est en place :

```text
Login Firebase
    -> lire role dans Firestore
    -> si patient
    -> ouvrir PatientHomeActivity
    -> afficher Bonjour, {prenom} !
```

Le design HTML a ete converti en XML Android avec :

- top bar ;
- greeting dynamique ;
- barre de recherche ;
- card Prendre RDV ;
- card prochain rendez-vous ;
- RecyclerView horizontal ;
- bottom navigation.

Le projet compile correctement.
