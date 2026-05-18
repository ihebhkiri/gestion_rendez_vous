# Rapport technique - Page patient "Mes rendez-vous"

## 1. Objectif de la modification

Cette modification ajoute une nouvelle page patient qui affiche **tous les rendez-vous du patient connecte**.

Avant cette modification, le bouton **Details** dans l'accueil patient affichait seulement un message temporaire.

Maintenant, quand le patient clique sur **Details**, l'application ouvre une nouvelle page :

```text
Mes rendez-vous
```

Cette page affiche la liste complete des rendez-vous du patient connecte.

---

## 2. Fichiers ajoutes ou modifies

| Fichier | Type | Role |
|---|---|---|
| `PatientAppointmentsActivity.java` | Ajoute | Activity qui charge et affiche les rendez-vous du patient |
| `PatientAppointmentAdapter.java` | Ajoute | Adapter RecyclerView cote patient |
| `activity_patient_appointments.xml` | Ajoute | Interface de la page Mes rendez-vous |
| `item_appointment_patient.xml` | Ajoute | Design d'une carte rendez-vous patient |
| `PatientHomeActivity.java` | Modifie | Le bouton Details ouvre la nouvelle page |
| `Appointment.java` | Modifie | Ajout du champ `doctorName` |
| `AndroidManifest.xml` | Modifie | Declaration de la nouvelle Activity |

---

## 3. Modification de `PatientHomeActivity`

Avant, le bouton **Details** faisait seulement :

```java
Toast.makeText(this, "Details du rendez-vous a ajouter", Toast.LENGTH_SHORT).show()
```

Cela voulait dire que le bouton n'ouvrait encore aucun ecran.

Maintenant, il ouvre la nouvelle page :

```java
Intent intent = new Intent(PatientHomeActivity.this, PatientAppointmentsActivity.class);
startActivity(intent);
```

### Pourquoi utiliser `Intent` ?

Un `Intent` permet de naviguer d'une Activity vers une autre.

Ici, la navigation devient :

```text
PatientHomeActivity
        |
        | clic sur Details
        v
PatientAppointmentsActivity
```

---

## 4. Nouvelle Activity `PatientAppointmentsActivity`

Le fichier `PatientAppointmentsActivity.java` a ete cree.

Son role est de :

1. Verifier que le patient est connecte.
2. Recuperer son UID avec FirebaseAuth.
3. Lire ses rendez-vous depuis Firestore.
4. Trier les rendez-vous du plus recent au plus ancien.
5. Les afficher dans un RecyclerView.
6. Afficher un message vide si aucun rendez-vous n'existe.

---

## 5. Recuperation du patient connecte

La page utilise :

```java
FirebaseUser currentUser = firebaseAuth.getCurrentUser();
```

Si `currentUser == null`, cela signifie qu'aucun utilisateur n'est connecte.

Dans ce cas, l'application redirige vers :

```text
LoginActivity
```

Cela protege la page, car seuls les patients connectes doivent pouvoir voir leurs rendez-vous.

---

## 6. Requete Firestore utilisee

La page lit la collection :

```text
appointments
```

avec le filtre :

```java
whereEqualTo("patientId", currentUser.getUid())
```

Cela signifie :

```text
Afficher seulement les rendez-vous du patient connecte
```

Exemple :

```text
patientId = uid du patient connecte
```

---

## 7. Pourquoi le tri est fait cote Java ?

Au lieu de faire :

```java
whereEqualTo("patientId", uid)
orderBy("createdAt")
```

le code fait seulement :

```java
whereEqualTo("patientId", uid)
```

puis trie les resultats en Java.

### Pourquoi ?

Firestore peut demander un **index composite** si on combine :

```text
whereEqualTo + orderBy
```

Pour garder le projet simple et eviter les erreurs d'index, le tri est fait dans Android.

La methode utilisee est :

```java
sortAppointmentsByCreatedAt(...)
```

Elle trie avec le champ :

```text
createdAt
```

du plus recent au plus ancien.

---

## 8. Nouveau layout `activity_patient_appointments.xml`

Ce fichier cree l'interface de la page **Mes rendez-vous**.

Il contient :

- une barre superieure ;
- un bouton retour ;
- un titre ;
- un sous-titre ;
- un message vide ;
- un `RecyclerView`.

### Titre

```text
Mes rendez-vous
```

### Sous-titre

```text
Historique de vos demandes
```

### Message vide

Si le patient n'a aucun rendez-vous, la page affiche :

```text
Aucun rendez-vous trouve
```

---

## 9. Nouveau RecyclerView

La page utilise :

```xml
<androidx.recyclerview.widget.RecyclerView>
```

Son id est :

```xml
@+id/recyclerPatientAppointments
```

Le RecyclerView permet d'afficher une liste dynamique.

Dans ce cas, il affiche tous les rendez-vous du patient.

---

## 10. Nouvel adapter `PatientAppointmentAdapter`

Le fichier `PatientAppointmentAdapter.java` a ete cree.

Il sert a transformer une liste de rendez-vous :

```java
List<Appointment>
```

en cartes visibles dans le RecyclerView.

Contrairement a l'adapter du docteur, cet adapter ne contient pas de boutons.

Le patient peut seulement consulter ses rendez-vous.

---

## 11. Nouvelle carte `item_appointment_patient.xml`

Chaque rendez-vous est affiche sous forme de carte.

La carte affiche :

| Element | Exemple |
|---|---|
| Docteur | `Dr Sami` |
| Specialite | `Cardiologue` |
| Motif | `Consultation de controle` |
| Date et heure | `20/05/2026 a 10:30` |
| Statut | `En attente` |

Le root du fichier est :

```xml
<com.google.android.material.card.MaterialCardView>
```

Cela donne un style propre avec :

- fond blanc ;
- coins arrondis ;
- elevation ;
- bordure legere.

---

## 12. Statuts affiches en francais

Firestore stocke les statuts en anglais technique :

```text
pending
accepted
refused
```

Mais l'interface patient les affiche en francais :

| Firestore | Affichage |
|---|---|
| `pending` | `En attente` |
| `accepted` | `Accepte` |
| `refused` | `Refuse` |

Cela rend l'interface plus claire pour l'utilisateur.

---

## 13. Modification du modele `Appointment`

Le modele `Appointment.java` existait deja pour l'espace docteur.

Il contenait deja :

- `id`
- `patientName`
- `reason`
- `date`
- `time`
- `status`
- `specialty`

Pour la page patient, il fallait aussi afficher le nom du docteur.

Donc le champ suivant a ete ajoute :

```java
doctorName
```

Un nouveau constructeur a ete ajoute, mais l'ancien constructeur a ete garde.

### Pourquoi garder l'ancien constructeur ?

L'ancien constructeur est encore utilise par l'espace docteur.

Le garder evite de casser :

```text
DocteurActivity
AppointmentAdapter
```

---

## 14. Declaration dans `AndroidManifest.xml`

La nouvelle Activity a ete declaree dans le manifest :

```xml
<activity
    android:name=".PatientAppointmentsActivity"
    android:exported="false" />
```

### Pourquoi `exported="false"` ?

Cette page est interne a l'application.

Elle ne doit pas etre ouverte directement par une autre application.

---

## 15. Cycle utilisateur apres modification

Le cycle devient :

```text
Patient se connecte
        |
        v
PatientHomeActivity
        |
        | clic sur Details
        v
PatientAppointmentsActivity
        |
        v
Affichage de tous les rendez-vous du patient
```

---

## 16. Compilation effectuee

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
- la nouvelle Activity est bien declaree ;
- le RecyclerView est correctement branche ;
- le modele `Appointment` reste compatible avec l'espace docteur.

---

## 17. Tests a faire manuellement

### Test 1 : patient sans rendez-vous

1. Se connecter avec un patient qui n'a aucun rendez-vous.
2. Aller dans l'accueil patient.
3. Cliquer sur **Details**.
4. Verifier que la page affiche :

```text
Aucun rendez-vous trouve
```

### Test 2 : patient avec rendez-vous

1. Se connecter avec un patient.
2. Creer un rendez-vous.
3. Revenir a l'accueil patient.
4. Cliquer sur **Details**.
5. Verifier que le rendez-vous apparait dans la liste.

### Test 3 : plusieurs rendez-vous

1. Creer plusieurs rendez-vous avec le meme patient.
2. Cliquer sur **Details**.
3. Verifier que tous les rendez-vous apparaissent.
4. Verifier que les plus recents sont en haut.

### Test 4 : changement de statut

1. Cote docteur, accepter ou refuser un rendez-vous.
2. Revenir cote patient.
3. Ouvrir **Mes rendez-vous**.
4. Verifier que le statut change :

```text
Accepte
Refuse
En attente
```

---

## 18. Limites actuelles

Cette page est volontairement simple.

Elle ne gere pas encore :

- annulation d'un rendez-vous par le patient ;
- filtre par statut ;
- recherche ;
- pagination ;
- detail complet dans une autre page ;
- modification de la date ;
- tri par vraie date medicale.

Pour un mini-projet etudiant, la fonctionnalite actuelle est suffisante pour consulter tous les rendez-vous.

---

## 19. Resume pedagogique

Cette modification montre plusieurs concepts Android importants :

- navigation avec `Intent` ;
- creation d'une nouvelle Activity ;
- declaration dans `AndroidManifest.xml` ;
- lecture de Firestore avec `whereEqualTo` ;
- utilisation de `FirebaseAuth` pour connaitre l'utilisateur connecte ;
- affichage d'une liste avec `RecyclerView` ;
- creation d'un Adapter dedie ;
- reutilisation d'un modele Java ;
- gestion d'un etat vide ;
- tri des donnees cote Java.

Le resultat final :

```text
Le patient peut maintenant cliquer sur Details
et voir tous ses rendez-vous dans une page dediee.
```

