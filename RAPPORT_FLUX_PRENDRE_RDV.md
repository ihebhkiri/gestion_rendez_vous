# Rapport technique - Flux "Prendre RDV" Patient

## 1. Objectif de la modification

Cette modification ajoute un flux simple de prise de rendez-vous pour le patient dans l'application Android **MediRendezVous**.

Le but est de permettre a un patient connecte de :

- ouvrir un formulaire depuis l'ecran d'accueil patient ;
- choisir un docteur existant dans Firestore ;
- saisir un motif, une date et une heure ;
- confirmer le rendez-vous ;
- creer un document dans la collection Firestore `appointments`.

La solution reste volontairement simple, adaptee a un mini-projet etudiant :

- pas de MVVM ;
- pas de Repository ;
- pas de ViewModel ;
- pas de calendrier avance ;
- pas de verification de disponibilite ;
- pas de notifications ;
- logique Firebase directement dans l'Activity.

---

## 2. Fichiers ajoutes ou modifies

| Fichier | Type de changement | Role |
|---|---|---|
| `BookAppointmentActivity.java` | Nouveau fichier | Contient la logique Java du formulaire de prise de rendez-vous |
| `activity_book_appointment.xml` | Nouveau fichier | Contient l'interface XML du formulaire |
| `PatientHomeActivity.java` | Modification | Le clic sur `Prendre RDV` ouvre maintenant `BookAppointmentActivity` |
| `Doctor.java` | Modification | Ajout de `uid` et de `toString()` pour utiliser le modele dans un `Spinner` |
| `AndroidManifest.xml` | Modification | Declaration de la nouvelle Activity |

---

## 3. Nouvelle Activity : `BookAppointmentActivity`

Le fichier `BookAppointmentActivity.java` a ete cree pour gerer toute la logique de reservation d'un rendez-vous.

Cette Activity fait plusieurs choses importantes :

1. Elle verifie que le patient est connecte avec Firebase Authentication.
2. Elle lit le nom complet du patient depuis Firestore.
3. Elle charge les docteurs depuis la collection `users`.
4. Elle affiche ces docteurs dans un `Spinner`.
5. Elle valide les champs du formulaire.
6. Elle cree un document dans la collection `appointments`.
7. Elle affiche un message de succes et ferme l'ecran.

### FirebaseAuth

La ligne importante est :

```java
FirebaseUser currentUser = firebaseAuth.getCurrentUser();
```

Elle permet de recuperer l'utilisateur actuellement connecte.

Si `currentUser == null`, cela veut dire qu'aucun utilisateur n'est connecte. Dans ce cas, l'application redirige vers `LoginActivity`.

### Lecture du patient connecte

L'Activity lit le document :

```text
users/{patientUid}
```

Le champ lu est :

```text
fullName
```

Ce nom est ensuite enregistre dans la variable :

```java
patientFullName
```

Cette valeur sera sauvegardee plus tard dans le document du rendez-vous.

### Chargement des docteurs

Les docteurs sont charges depuis la collection `users` avec ce filtre :

```java
.whereEqualTo("role", "docteur")
```

Cela signifie que l'application ne cherche pas dans une collection separee `doctors`.

Elle utilise uniquement :

```text
users
```

avec :

```text
role = "docteur"
```

Pour chaque docteur, l'application recupere :

- `uid`
- `fullName`
- `specialty`

Si le champ `uid` est absent dans le document, le code utilise l'identifiant du document Firestore avec :

```java
document.getId()
```

C'est une securite utile, car parfois le champ `uid` n'est pas stocke dans le document.

---

## 4. Interface XML : `activity_book_appointment.xml`

Le fichier XML cree un ecran simple et propre.

La structure principale est :

```xml
<ScrollView>
    <LinearLayout>
        ...
    </LinearLayout>
</ScrollView>
```

### Pourquoi `ScrollView` ?

`ScrollView` permet a l'ecran de rester utilisable sur les petits telephones ou quand le clavier est ouvert.

Sans `ScrollView`, les champs en bas de l'ecran pourraient etre caches.

### Composants principaux

| Composant | Role |
|---|---|
| `ImageButton` | Bouton retour |
| `TextView` | Titre et sous-titre |
| `Spinner` | Liste deroulante des docteurs |
| `TextInputLayout` | Conteneur Material pour les champs |
| `TextInputEditText` | Champs motif, date et heure |
| `MaterialButton` | Bouton de confirmation |

### Champs du formulaire

Le formulaire contient :

- `spinnerDoctors` : choix du docteur ;
- `editTextReason` : motif du rendez-vous ;
- `editTextDate` : date du rendez-vous ;
- `editTextTime` : heure du rendez-vous ;
- `buttonConfirmAppointment` : confirmation.

Les couleurs existantes du projet sont reutilisees :

- `@color/medir_background`
- `@color/medir_surface`
- `@color/medir_primary`
- `@color/medir_text_primary`
- `@color/medir_text_secondary`
- `@color/medir_grey`

---

## 5. Modification de `PatientHomeActivity`

Avant la modification, le clic sur la carte **Prendre RDV** affichait seulement un `Toast` :

```java
Toast.makeText(this, "Prise de rendez-vous a ajouter", Toast.LENGTH_SHORT).show()
```

Maintenant, ce clic ouvre la nouvelle Activity :

```java
Intent intent = new Intent(PatientHomeActivity.this, BookAppointmentActivity.class);
startActivity(intent);
```

### Pourquoi utiliser `Intent` ?

Un `Intent` sert a ouvrir un autre ecran Android.

Ici, il permet de passer de :

```text
PatientHomeActivity
```

vers :

```text
BookAppointmentActivity
```

---

## 6. Modification du modele `Doctor.java`

Le modele `Doctor` existait deja dans le projet.

Il contenait deja :

- `name`
- `specialty`

La modification ajoute :

- `uid`
- un constructeur avec `uid`
- `getUid()`
- `toString()`

### Pourquoi ajouter `uid` ?

Quand le patient choisit un docteur, il ne suffit pas de connaitre son nom.

Il faut aussi sauvegarder son identifiant Firestore dans le rendez-vous :

```text
doctorId
```

Cet identifiant permet plus tard de retrouver facilement les rendez-vous d'un docteur.

### Pourquoi ajouter `toString()` ?

Le `Spinner` Android affiche automatiquement le resultat de la methode `toString()` pour chaque objet.

Grace a cette methode, le `Spinner` peut afficher :

```text
Dr Sami - Cardiologue
```

au lieu d'afficher une representation Java peu lisible comme :

```text
com.example.gestion_rendez_vous.Doctor@123abc
```

Le constructeur existant :

```java
Doctor(String name, String specialty)
```

a ete conserve pour ne pas casser `DoctorAdapter` et la liste des medecins recents dans `PatientHomeActivity`.

---

## 7. Declaration dans `AndroidManifest.xml`

La nouvelle Activity a ete declaree dans le manifest :

```xml
<activity
    android:name=".BookAppointmentActivity"
    android:exported="false" />
```

### Pourquoi declarer une Activity ?

Android doit connaitre toutes les Activities de l'application.

Si une Activity n'est pas declaree dans `AndroidManifest.xml`, elle peut provoquer une erreur au moment de l'ouverture.

### Pourquoi `exported="false"` ?

Cette Activity est seulement utilisee a l'interieur de l'application.

Elle ne doit pas etre ouverte directement par une autre application.

---

## 8. Structure Firestore utilisee

### Collection `users`

Les docteurs sont stockes dans la collection `users`.

Un docteur doit avoir :

```text
role = "docteur"
```

Exemple :

```json
{
  "uid": "docteurUid",
  "fullName": "Dr Sami",
  "email": "docteur@gmail.com",
  "phone": "12345678",
  "role": "docteur",
  "specialty": "Cardiologue"
}
```

### Collection `appointments`

Quand le patient confirme, un document est cree dans :

```text
appointments
```

Le document contient :

| Champ | Valeur |
|---|---|
| `id` | Identifiant du document Firestore |
| `patientId` | UID du patient connecte |
| `patientName` | Nom complet du patient |
| `doctorId` | UID du docteur choisi |
| `doctorName` | Nom du docteur choisi |
| `specialty` | Specialite du docteur |
| `reason` | Motif saisi par le patient |
| `date` | Date saisie |
| `time` | Heure saisie |
| `status` | `"pending"` |
| `createdAt` | Date serveur Firestore |

### Pourquoi `FieldValue.serverTimestamp()` ?

`FieldValue.serverTimestamp()` demande a Firestore de mettre l'heure du serveur.

C'est mieux que l'heure du telephone, car l'heure du telephone peut etre fausse.

---

## 9. Validation du formulaire

Avant de creer le rendez-vous, le code verifie :

- le motif n'est pas vide ;
- la date n'est pas vide ;
- l'heure n'est pas vide ;
- un docteur est selectionne.

Si une erreur existe, le rendez-vous n'est pas cree.

Exemples de messages :

```java
editTextReason.setError("Motif obligatoire");
editTextDate.setError("Date obligatoire");
editTextTime.setError("Heure obligatoire");
Toast.makeText(this, "Selectionnez un docteur", Toast.LENGTH_SHORT).show();
```

---

## 10. Protection contre le double clic

Pendant l'enregistrement, le bouton est desactive :

```java
buttonConfirmAppointment.setEnabled(false);
```

Cela evite que le patient clique plusieurs fois et cree plusieurs rendez-vous identiques.

Si l'enregistrement echoue, le bouton est reactive :

```java
buttonConfirmAppointment.setEnabled(true);
```

---

## 11. Navigation apres succes

Apres creation du rendez-vous :

```java
Toast.makeText(this, "Rendez-vous créé avec succès", Toast.LENGTH_SHORT).show();
finish();
```

`finish()` ferme `BookAppointmentActivity`.

Comme l'ecran precedent etait `PatientHomeActivity`, le patient revient automatiquement a son espace patient.

---

## 12. Tests effectues

La compilation Android a ete lancee avec :

```powershell
.\gradlew.bat :app:assembleDebug
```

Resultat :

```text
BUILD SUCCESSFUL
```

Cela confirme que :

- le Java compile ;
- le XML est valide ;
- la nouvelle Activity est bien reconnue ;
- les imports Firebase et Material sont corrects ;
- le manifest ne contient pas d'erreur de declaration.

---

## 13. Points a verifier manuellement

Ces points dependent de Firebase et doivent etre verifies dans la console Firebase ou pendant un test sur emulateur :

1. Les documents docteurs doivent etre dans `users`.
2. Le champ role doit etre exactement :

```text
docteur
```

3. Chaque docteur doit avoir au minimum :

```text
fullName
specialty
```

4. Les regles Firestore doivent autoriser :

- la lecture de `users` pour charger les docteurs ;
- la lecture de `users/{patientUid}` pour charger le nom du patient ;
- l'ecriture dans `appointments` pour creer un rendez-vous.

5. Tester avec un vrai patient connecte.
6. Verifier que le document cree dans `appointments` contient bien `status = "pending"`.

---

## 14. Limites actuelles

Cette implementation est volontairement simple.

Elle ne gere pas encore :

- la disponibilite du docteur ;
- les rendez-vous deja pris ;
- un vrai calendrier ;
- un TimePicker ;
- la modification d'un rendez-vous ;
- l'annulation d'un rendez-vous ;
- les notifications ;
- la validation du format exact de la date et de l'heure.

Ces fonctionnalites peuvent etre ajoutees plus tard, mais elles ne sont pas necessaires pour ce flux de base.

---

## 15. Resume pedagogique

Ce travail montre plusieurs concepts Android importants :

- une Activity Java controle un ecran ;
- un fichier XML definit l'interface ;
- `findViewById` relie Java aux vues XML ;
- `Intent` permet d'ouvrir un autre ecran ;
- `Spinner` permet de choisir un element dans une liste ;
- FirebaseAuth donne l'utilisateur connecte ;
- Firestore permet de lire et ecrire des donnees dans le cloud ;
- `Toast` affiche des messages simples ;
- `finish()` ferme l'ecran courant ;
- un modele Java comme `Doctor` sert a transporter les donnees dans l'application.

Le nouveau flux est donc :

```text
PatientHomeActivity
        |
        | clic sur "Prendre RDV"
        v
BookAppointmentActivity
        |
        | choix docteur + motif + date + heure
        v
Firestore appointments
        |
        | succes
        v
retour a PatientHomeActivity
```

