# Rapport technique - Espace Admin et creation des docteurs

## 1. Objectif de la modification

Cette modification ajoute un vrai **espace admin** dans l'application **MediRendezVous**.

Avant cette modification, `AdminActivity` existait, mais son ecran etait vide.

Maintenant, l'admin peut creer un compte docteur directement depuis l'application.

Le compte docteur est cree dans :

- **Firebase Authentication** pour permettre la connexion avec email et mot de passe ;
- **Firestore** dans la collection `users` pour stocker le profil et le role `docteur`.

---

## 2. Fichiers modifies

| Fichier | Type de changement | Role |
|---|---|---|
| `AdminActivity.java` | Remplace | Ajoute toute la logique de creation d'un docteur |
| `activity_admin.xml` | Remplace | Ajoute le formulaire admin pour creer un docteur |

---

## 3. Nouvelle interface `activity_admin.xml`

L'ancien fichier `activity_admin.xml` etait vide.

Il a ete remplace par un formulaire complet.

### Structure generale

Le layout utilise :

```xml
<ScrollView>
    <LinearLayout>
        ...
    </LinearLayout>
</ScrollView>
```

### Pourquoi `ScrollView` ?

Le formulaire contient plusieurs champs.

Sur un petit ecran ou quand le clavier est ouvert, `ScrollView` permet de faire defiler la page.

Cela evite que les champs du bas soient caches.

---

## 4. Champs du formulaire admin

Le formulaire contient :

| Champ XML | Role |
|---|---|
| `editTextFullName` | Nom complet du docteur |
| `editTextEmail` | Email du docteur |
| `editTextPhone` | Telephone du docteur |
| `editTextSpecialty` | Specialite medicale |
| `editTextPassword` | Mot de passe |
| `editTextConfirmPassword` | Confirmation du mot de passe |
| `buttonCreateDoctor` | Bouton de creation |

Le titre affiche :

```text
Espace Admin
```

Le sous-titre affiche :

```text
Creer un compte docteur
```

---

## 5. Composants XML utilises

Le formulaire utilise principalement des composants Material :

```xml
com.google.android.material.textfield.TextInputLayout
com.google.android.material.textfield.TextInputEditText
com.google.android.material.button.MaterialButton
```

### Pourquoi `TextInputLayout` ?

`TextInputLayout` donne un champ moderne avec :

- bordure ;
- hint ;
- icone ;
- coins arrondis ;
- style Material Components.

### Pourquoi `MaterialButton` ?

`MaterialButton` permet d'avoir un bouton propre avec :

- couleur principale ;
- coins arrondis ;
- texte lisible ;
- style coherent avec le reste de l'application.

---

## 6. Couleurs et style

Le layout reutilise les couleurs existantes du projet :

| Couleur | Utilisation |
|---|---|
| `@color/medir_background` | Fond de l'ecran |
| `@color/medir_surface` | Fond clair des champs/cartes |
| `@color/medir_primary` | Couleur principale bleue |
| `@color/medir_text_primary` | Texte principal |
| `@color/medir_text_secondary` | Texte secondaire |
| `@color/medir_grey` | Icones secondaires |

Cela garde une coherence visuelle avec les pages patient, login et docteur.

---

## 7. Nouvelle logique dans `AdminActivity.java`

`AdminActivity.java` a ete remplace par une vraie Activity fonctionnelle.

Elle fait les etapes suivantes :

1. Initialiser FirebaseAuth.
2. Initialiser FirebaseFirestore.
3. Lier les vues XML avec `findViewById`.
4. Lire les valeurs saisies.
5. Valider les champs.
6. Creer le compte docteur dans Firebase Authentication.
7. Recuperer le `uid` du docteur cree.
8. Creer le document `users/{uid}` dans Firestore.
9. Deconnecter l'utilisateur courant.
10. Rediriger vers `LoginActivity`.

---

## 8. Initialisation Firebase

Dans `onCreate()`, l'Activity initialise :

```java
firebaseAuth = FirebaseAuth.getInstance();
firestore = FirebaseFirestore.getInstance();
```

### `FirebaseAuth`

`FirebaseAuth` sert a creer le compte email/password du docteur.

### `FirebaseFirestore`

`FirebaseFirestore` sert a enregistrer les informations du docteur dans la collection `users`.

---

## 9. Liaison XML avec Java

La methode :

```java
bindViews()
```

recupere tous les champs du formulaire :

```java
editTextFullName = findViewById(R.id.editTextFullName);
editTextEmail = findViewById(R.id.editTextEmail);
editTextPhone = findViewById(R.id.editTextPhone);
editTextSpecialty = findViewById(R.id.editTextSpecialty);
editTextPassword = findViewById(R.id.editTextPassword);
editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
buttonCreateDoctor = findViewById(R.id.buttonCreateDoctor);
```

### Pourquoi `findViewById` ?

`findViewById` permet au code Java d'utiliser les composants crees dans XML.

Sans `findViewById`, Java ne peut pas lire les champs ni reagir au clic du bouton.

---

## 10. Validation des champs

Avant de creer le compte docteur, le code verifie :

- nom complet non vide ;
- email non vide ;
- telephone non vide ;
- specialite non vide ;
- mot de passe non vide ;
- confirmation non vide ;
- les deux mots de passe identiques ;
- mot de passe de 6 caracteres minimum.

Firebase impose au moins 6 caracteres pour les mots de passe email/password.

Exemple :

```java
if (password.length() < 6) {
    editTextPassword.setError("Le mot de passe doit contenir au moins 6 caracteres");
    return false;
}
```

---

## 11. Creation du compte Firebase Authentication

La creation du compte docteur se fait avec :

```java
firebaseAuth.createUserWithEmailAndPassword(email, password)
```

Cette methode cree un utilisateur dans **Firebase Authentication**.

Cela permet ensuite au docteur de se connecter avec :

```text
email + mot de passe
```

Si la creation reussit, Firebase retourne un utilisateur :

```java
FirebaseUser doctorUser = authResult.getUser();
```

Puis on recupere son UID :

```java
doctorUser.getUid()
```

Ce UID est tres important, car il devient aussi l'identifiant du document Firestore.

---

## 12. Creation du document Firestore `users/{uid}`

Apres la creation Auth, l'application cree un document dans :

```text
users/{uid}
```

Le document contient :

| Champ | Valeur |
|---|---|
| `uid` | UID FirebaseAuth du docteur |
| `fullName` | Nom complet saisi |
| `email` | Email saisi |
| `phone` | Telephone saisi |
| `specialty` | Specialite saisie |
| `role` | `"docteur"` |
| `createdAt` | Date serveur Firestore |

Le code utilise :

```java
doctor.put("role", "docteur");
```

Ce champ est essentiel.

Sans `role = "docteur"`, le login ne pourra pas rediriger vers `DocteurActivity`.

---

## 13. Pourquoi le role est `"docteur"` ?

Dans ton projet, les roles sont :

```text
patient
admin
docteur
```

Le login utilise deja :

```java
if ("docteur".equals(role)) {
    Intent intent = new Intent(LoginActivity.this, DocteurActivity.class);
}
```

Donc le document Firestore du docteur doit avoir exactement :

```text
role = "docteur"
```

Attention :

```text
doctor
```

ne fonctionnera pas si le code attend :

```text
docteur
```

---

## 14. Point important : session Firebase apres creation

Quand on appelle :

```java
createUserWithEmailAndPassword(email, password)
```

Firebase cree le compte, mais il connecte aussi automatiquement ce nouveau compte.

Donc apres la creation, la session courante n'est plus l'admin.

Elle devient le nouveau docteur.

Pour garder le projet simple, le choix fait est :

1. creer le docteur ;
2. enregistrer son profil Firestore ;
3. appeler :

```java
firebaseAuth.signOut();
```

4. retourner vers `LoginActivity`.

Cela evite les problemes de session.

---

## 15. Redirection apres creation

Apres succes, le code appelle :

```java
redirectToLoginAfterDoctorCreation();
```

Cette methode fait :

```java
firebaseAuth.signOut();
Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
startActivity(intent);
finish();
```

### Pourquoi `signOut()` ?

Pour deconnecter le nouveau docteur automatiquement connecte par Firebase.

### Pourquoi `FLAG_ACTIVITY_CLEAR_TOP` et `FLAG_ACTIVITY_NEW_TASK` ?

Pour nettoyer la pile de navigation.

Cela evite de revenir a l'ecran admin avec le bouton retour apres creation.

---

## 16. Gestion des erreurs

Le code gere plusieurs erreurs possibles.

### Email deja utilise

Si Firebase retourne :

```java
FirebaseAuthUserCollisionException
```

Alors le champ email affiche :

```text
Cet email est deja utilise
```

### Email invalide

Si Firebase retourne :

```java
FirebaseAuthInvalidCredentialsException
```

Alors le champ email affiche :

```text
Adresse email invalide
```

### Erreur Firestore

Si le compte Auth est cree mais que Firestore echoue, un Toast affiche :

```text
Erreur Firestore : ...
```

Attention : dans ce cas, le compte peut exister dans Authentication mais ne pas avoir de document `users/{uid}`.

Il faudra alors corriger manuellement ou supprimer/recreer le compte.

---

## 17. Protection contre les doubles clics

Pendant la creation, le bouton est desactive :

```java
buttonCreateDoctor.setEnabled(!isLoading);
```

Et son texte change :

```text
Creation du docteur...
```

Cela evite que l'admin clique plusieurs fois et cree plusieurs comptes.

---

## 18. Compilation effectuee

La compilation a ete lancee avec :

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
- les ids XML correspondent bien au Java ;
- FirebaseAuth et Firestore sont disponibles ;
- Material Components est correctement utilise.

---

## 19. Tests a faire manuellement

### Test 1 : connexion admin

1. Creer un admin dans Firebase Authentication.
2. Creer son document Firestore dans `users/{adminUid}`.
3. Mettre :

```text
role = "admin"
```

4. Se connecter dans l'application.
5. Verifier que l'application ouvre `AdminActivity`.

### Test 2 : creation docteur

Dans l'espace admin, saisir :

```text
Nom complet : Dr Sami
Email : docteur@email.com
Telephone : 12345678
Specialite : Cardiologue
Mot de passe : 123456
Confirmation : 123456
```

Puis cliquer :

```text
Creer le docteur
```

Resultat attendu :

- Toast de succes ;
- retour vers `LoginActivity`.

### Test 3 : verification Firebase Authentication

Dans Firebase Console :

```text
Authentication > Users
```

Verifier que le compte docteur existe.

### Test 4 : verification Firestore

Dans Firestore :

```text
users/{uidDocteur}
```

Verifier les champs :

```text
role = "docteur"
specialty = "Cardiologue"
fullName = "Dr Sami"
email = "docteur@email.com"
phone = "12345678"
```

### Test 5 : connexion docteur

Se connecter avec :

```text
docteur@email.com
123456
```

Resultat attendu :

```text
DocteurActivity
```

---

## 20. Limites actuelles

Cette implementation est simple et adaptee au projet etudiant.

Elle ne gere pas encore :

- la suppression d'un docteur ;
- la modification d'un docteur ;
- la liste des docteurs existants ;
- la conservation de la session admin apres creation ;
- la creation via Firebase Admin SDK ;
- la verification avancee du format telephone ;
- la verification avancee de la specialite.

Pour garder le projet simple, la creation du docteur est faite directement dans l'application Android.

---

## 21. Resume pedagogique

Cette modification montre plusieurs concepts importants :

- une Activity peut contenir un formulaire ;
- XML sert a construire l'interface ;
- Java sert a lire les champs et executer la logique ;
- `FirebaseAuth` cree les comptes de connexion ;
- `Firestore` stocke les profils et les roles ;
- le UID FirebaseAuth peut etre utilise comme ID du document Firestore ;
- `role` permet de rediriger vers le bon espace apres login ;
- `createUserWithEmailAndPassword()` connecte automatiquement le nouveau compte ;
- `signOut()` est necessaire ici pour revenir a une situation propre.

Le cycle devient :

```text
Admin se connecte
        |
        v
AdminActivity
        |
        v
Creation compte docteur
        |
        v
Firebase Authentication + Firestore users/{uid}
        |
        v
Retour LoginActivity
        |
        v
Docteur peut se connecter
```

