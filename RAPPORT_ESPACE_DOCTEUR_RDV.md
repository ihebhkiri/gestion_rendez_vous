# Rapport technique - Espace Docteur et gestion des rendez-vous

## 1. Objectif de la modification

Cette modification ajoute un vrai espace docteur dans l'application **MediRendezVous**.

Avant cette modification, `DocteurActivity` existait mais l'ecran etait vide.

Maintenant, le docteur peut :

- voir les rendez-vous qui lui sont destines ;
- consulter le nom du patient ;
- voir le motif, la date, l'heure, la specialite et le statut ;
- accepter un rendez-vous ;
- refuser un rendez-vous.

Cette fonctionnalite complete le cycle principal du projet :

```text
Patient cree un rendez-vous
        |
        v
Firestore appointments avec status = "pending"
        |
        v
Docteur consulte la demande
        |
        v
Docteur accepte ou refuse
        |
        v
Patient voit le nouveau statut
```

---

## 2. Fichiers ajoutes ou modifies

| Fichier | Type | Role |
|---|---|---|
| `DocteurActivity.java` | Modifie | Charge les rendez-vous du docteur et met a jour leur statut |
| `Appointment.java` | Ajoute | Modele Java simple d'un rendez-vous |
| `AppointmentAdapter.java` | Ajoute | Adapter RecyclerView pour afficher les rendez-vous |
| `activity_docteur.xml` | Remplace | Interface principale de l'espace docteur |
| `item_appointment_docteur.xml` | Ajoute | Design XML d'une carte de rendez-vous |
| `PatientHomeActivity.java` | Modifie | Affiche maintenant les statuts `accepted` et `refused` en francais |

---

## 3. Nouveau modele `Appointment.java`

Un nouveau modele Java a ete ajoute :

```java
public class Appointment
```

Ce modele represente un rendez-vous charge depuis Firestore.

Il contient :

| Champ | Role |
|---|---|
| `id` | Identifiant du document Firestore |
| `patientName` | Nom du patient |
| `reason` | Motif du rendez-vous |
| `date` | Date du rendez-vous |
| `time` | Heure du rendez-vous |
| `status` | Etat du rendez-vous |
| `specialty` | Specialite du docteur |

### Pourquoi creer un modele ?

Le modele permet de transporter les donnees Firestore vers le `RecyclerView`.

Au lieu de manipuler directement des `DocumentSnapshot` partout, l'application transforme chaque document Firestore en objet Java simple.

Exemple :

```java
new Appointment(id, patientName, reason, date, time, status, specialty)
```

Cela rend l'adapter plus simple a lire.

---

## 4. Nouvel adapter `AppointmentAdapter.java`

Un adapter RecyclerView a ete ajoute pour afficher les rendez-vous dans `DocteurActivity`.

L'adapter sert a transformer une liste de :

```java
List<Appointment>
```

en cartes visibles a l'ecran.

### Role de l'adapter

L'adapter fait trois choses principales :

1. Il cree chaque carte avec `item_appointment_docteur.xml`.
2. Il met les donnees du rendez-vous dans les `TextView`.
3. Il gere les boutons `Accepter` et `Refuser`.

### Informations affichees

Chaque carte affiche :

- nom du patient ;
- motif ;
- date et heure ;
- specialite ;
- statut.

### Boutons

Chaque rendez-vous contient deux boutons :

```text
Accepter
Refuser
```

Ces boutons sont actifs seulement si :

```text
status = "pending"
```

Si le rendez-vous est deja accepte ou refuse, les boutons sont desactives.

### Callback vers `DocteurActivity`

L'adapter ne modifie pas directement Firestore.

Il utilise une interface :

```java
public interface OnAppointmentActionListener
```

Cette interface contient :

```java
void onAccept(Appointment appointment);
void onRefuse(Appointment appointment);
```

Cela permet a `DocteurActivity` de recevoir l'action et de faire la mise a jour Firestore.

C'est plus propre, car l'adapter reste responsable de l'affichage, et l'Activity reste responsable de Firebase.

---

## 5. Nouvelle interface `activity_docteur.xml`

L'ancien fichier `activity_docteur.xml` etait presque vide.

Il a ete remplace par une interface simple contenant :

- un titre ;
- un sous-titre ;
- un message vide ;
- un `RecyclerView`.

### Structure generale

Le root layout est :

```xml
<androidx.constraintlayout.widget.ConstraintLayout>
```

Il contient :

```xml
<LinearLayout android:id="@+id/headerContainer">
```

pour l'en-tete, puis :

```xml
<TextView android:id="@+id/textEmptyAppointments">
```

pour l'etat vide, puis :

```xml
<androidx.recyclerview.widget.RecyclerView android:id="@+id/recyclerAppointments">
```

pour la liste.

### Message vide

Si le docteur n'a aucun rendez-vous, l'ecran affiche :

```text
Aucun rendez-vous recu pour le moment
```

Cela evite d'avoir un ecran blanc.

---

## 6. Nouvelle carte `item_appointment_docteur.xml`

Ce fichier represente une seule carte de rendez-vous dans la liste.

Le root est :

```xml
<com.google.android.material.card.MaterialCardView>
```

Cela donne une carte propre avec :

- fond blanc ;
- coins arrondis ;
- petite elevation ;
- bordure legere.

### Composants de la carte

| Vue | Role |
|---|---|
| `textPatientName` | Nom du patient |
| `textReason` | Motif du rendez-vous |
| `textDateTime` | Date et heure |
| `textSpecialty` | Specialite |
| `textStatus` | Statut du rendez-vous |
| `buttonAccept` | Accepter le rendez-vous |
| `buttonRefuse` | Refuser le rendez-vous |

---

## 7. Modification de `DocteurActivity.java`

`DocteurActivity` a ete completement remplacee par une vraie logique d'ecran docteur.

### Initialisation

L'Activity initialise :

```java
firebaseAuth = FirebaseAuth.getInstance();
firestore = FirebaseFirestore.getInstance();
```

`FirebaseAuth` sert a connaitre le docteur connecte.

`FirebaseFirestore` sert a lire et modifier les rendez-vous.

### Verification du docteur connecte

La methode `loadAppointments()` commence par :

```java
FirebaseUser currentUser = firebaseAuth.getCurrentUser();
```

Si `currentUser == null`, l'utilisateur est redirige vers `LoginActivity`.

Cela evite d'afficher l'espace docteur sans session connectee.

### Requete Firestore

La requete utilise :

```java
firestore.collection("appointments")
        .whereEqualTo("doctorId", currentUser.getUid())
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .get()
```

Cela signifie :

- chercher dans `appointments` ;
- garder seulement les rendez-vous du docteur connecte ;
- trier du plus recent au plus ancien.

### Pourquoi `doctorId == uid` ?

Quand le patient cree un rendez-vous, l'application enregistre :

```text
doctorId = UID du docteur choisi
```

Quand le docteur se connecte, FirebaseAuth donne :

```text
currentUser.getUid()
```

Donc l'application peut retrouver uniquement les rendez-vous de ce docteur.

---

## 8. Acceptation et refus d'un rendez-vous

Quand le docteur clique sur **Accepter**, la methode suivante est appelee :

```java
onAccept(Appointment appointment)
```

Elle appelle :

```java
updateAppointmentStatus(appointment, "accepted")
```

Quand le docteur clique sur **Refuser**, la methode suivante est appelee :

```java
onRefuse(Appointment appointment)
```

Elle appelle :

```java
updateAppointmentStatus(appointment, "refused")
```

### Mise a jour Firestore

La mise a jour se fait avec :

```java
firestore.collection("appointments")
        .document(appointment.getId())
        .update("status", newStatus)
```

Seul le champ `status` est modifie.

Les autres champs du rendez-vous restent inchanges.

### Apres la mise a jour

Si la mise a jour reussit :

1. un Toast s'affiche ;
2. la liste est rechargee avec `loadAppointments()`.

Cela permet de desactiver les boutons du rendez-vous deja traite.

---

## 9. Statuts utilises

Les statuts techniques restent en anglais dans Firestore :

| Statut Firestore | Signification |
|---|---|
| `pending` | En attente |
| `accepted` | Accepte |
| `refused` | Refuse |

Dans l'interface, ces statuts sont affiches en francais.

Exemple :

```text
Statut : En attente
Statut : Accepte
Statut : Refuse
```

---

## 10. Modification cote patient

`PatientHomeActivity.java` a aussi ete legerement modifie.

Avant, la carte patient affichait seulement :

```text
En attente
```

pour le statut `pending`.

Maintenant, elle gere aussi :

```text
accepted
refused
```

Donc le patient peut voir :

```text
Cardiologue - En attente
Cardiologue - Accepte
Cardiologue - Refuse
```

Cela relie directement l'action du docteur a l'affichage patient.

---

## 11. Cycle complet apres cette modification

Le cycle fonctionnel devient :

```text
1. Patient se connecte
2. Patient prend rendez-vous
3. Firestore cree appointments/{id} avec status = "pending"
4. Docteur se connecte
5. Docteur voit le rendez-vous dans DocteurActivity
6. Docteur clique sur Accepter ou Refuser
7. Firestore met a jour status
8. Patient voit le nouveau statut dans PatientHomeActivity
```

---

## 12. Compilation effectuee

La compilation a ete lancee avec :

```powershell
.\gradlew.bat :app:assembleDebug
```

Resultat :

```text
BUILD SUCCESSFUL
```

Cela confirme que :

- les nouveaux fichiers Java compilent ;
- les nouveaux layouts XML sont valides ;
- les ids XML correspondent bien au code Java ;
- RecyclerView et MaterialButton sont correctement utilises ;
- FirebaseAuth et Firestore sont bien disponibles.

---

## 13. Points a verifier manuellement

Ces points doivent etre testes sur emulateur ou telephone avec Firebase :

1. Se connecter avec un compte docteur.
2. Verifier que le compte docteur a bien :

```text
role = "docteur"
```

3. Verifier que le document rendez-vous contient :

```text
doctorId = UID du docteur connecte
```

4. Creer un rendez-vous cote patient avec ce docteur.
5. Retourner dans l'espace docteur.
6. Verifier que le rendez-vous apparait.
7. Cliquer sur **Accepter**.
8. Verifier dans Firestore :

```text
status = "accepted"
```

9. Creer un autre rendez-vous.
10. Cliquer sur **Refuser**.
11. Verifier dans Firestore :

```text
status = "refused"
```

12. Revenir cote patient et verifier que le statut s'affiche correctement.

---

## 14. Attention : index Firestore possible

La requete docteur utilise :

```java
whereEqualTo("doctorId", uid)
orderBy("createdAt", Query.Direction.DESCENDING)
```

Firestore peut demander un index composite.

Si cela arrive, l'erreur apparait dans Logcat avec un lien.

Il faut cliquer sur ce lien pour creer l'index automatiquement dans Firebase Console.

Ce n'est pas une erreur de code, c'est une configuration Firestore normale.

---

## 15. Limites actuelles

La fonctionnalite reste simple pour un projet etudiant.

Elle ne gere pas encore :

- confirmation avec boite de dialogue ;
- suppression de rendez-vous ;
- modification de date ;
- notification patient ;
- filtrage par statut ;
- recherche dans les rendez-vous ;
- affichage detaille dans un ecran separe ;
- tri par vraie date medicale.

Ces ameliorations peuvent etre ajoutees plus tard.

---

## 16. Resume pedagogique

Cette modification montre plusieurs notions Android importantes :

- une `Activity` peut charger des donnees Firebase ;
- un `RecyclerView` affiche une liste dynamique ;
- un `Adapter` transforme des objets Java en vues XML ;
- un modele Java represente les donnees Firestore ;
- un bouton peut declencher une mise a jour Firestore ;
- `update()` modifie seulement un champ du document ;
- `FirebaseAuth` donne le UID de l'utilisateur connecte ;
- Firestore permet de filtrer avec `whereEqualTo()`;
- `orderBy()` trie les documents ;
- un statut permet de suivre l'etat d'un rendez-vous.

Le resultat est un vrai mini workflow patient-docteur :

```text
Demande de rendez-vous
        |
        v
Traitement par le docteur
        |
        v
Statut visible par le patient
```

