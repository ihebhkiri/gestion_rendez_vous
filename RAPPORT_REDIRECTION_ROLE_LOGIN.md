# Rapport Detaille - Redirection Par Role Apres Login

Ce rapport explique les modifications realisees pour connecter l'utilisateur avec Firebase Authentication, lire son role depuis Firestore, puis rediriger vers l'ecran patient si le role est `patient`.

---

## 1. Objectif

Avant cette modification, `LoginActivity` contenait encore un comportement placeholder :

```java
Toast.makeText(this, "Connexion Firebase a ajouter", Toast.LENGTH_SHORT).show();
```

Cela voulait dire que le bouton **Se connecter** ne faisait pas encore une vraie connexion Firebase.

L'objectif etait maintenant de faire :

1. Connexion avec Firebase Authentication.
2. Recuperation du `uid` de l'utilisateur connecte.
3. Lecture du document Firestore :

```text
users/{uid}
```

4. Lecture du champ :

```text
role
```

5. Si le role est :

```text
patient
```

alors ouvrir :

```text
PatientHomeActivity
```

---

## 2. Fichier Modifie

| Fichier | Type | Modification |
|---|---|---|
| `app/src/main/java/com/example/gestion_rendez_vous/LoginActivity.java` | Java Activity | Remplacement du placeholder par une vraie connexion Firebase + redirection par role |

Aucun layout XML n'a ete modifie pour cette etape.

Aucun fichier Gradle n'a ete modifie pendant cette etape, car les dependances necessaires etaient deja presentes :

```kotlin
implementation("com.google.firebase:firebase-auth")
implementation("com.google.firebase:firebase-firestore")
```

---

## 3. Imports Ajoutes Dans `LoginActivity`

Les imports Firebase suivants sont maintenant utilises :

```java
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
```

### Role de chaque import

| Import | Role |
|---|---|
| `FirebaseAuth` | Permet de connecter l'utilisateur avec email et mot de passe |
| `FirebaseUser` | Represente l'utilisateur Firebase connecte |
| `FirebaseAuthInvalidCredentialsException` | Detecte email ou mot de passe incorrect |
| `FirebaseAuthInvalidUserException` | Detecte un compte inexistant ou desactive |
| `FirebaseFirestore` | Permet de lire le role dans la base Firestore |

---

## 4. Variables Firebase Ajoutees

Dans `LoginActivity`, deux variables ont ete ajoutees :

```java
private FirebaseAuth firebaseAuth;
private FirebaseFirestore firestore;
```

### Pourquoi ?

- `firebaseAuth` sert a verifier l'email et le mot de passe.
- `firestore` sert a lire le profil utilisateur dans la collection `users`.

Elles sont initialisees dans `onCreate()` :

```java
firebaseAuth = FirebaseAuth.getInstance();
firestore = FirebaseFirestore.getInstance();
```

Cela signifie :

- recuperer l'instance Firebase Authentication ;
- recuperer l'instance Firestore ;
- les utiliser dans cette Activity.

---

## 5. Nouvelle Methode `loginUser()`

La methode `loginUser()` fait maintenant un vrai login.

Elle commence par recuperer les textes :

```java
String email = getText(editTextEmail);
String password = getText(editTextPassword);
```

Puis elle verifie :

- email non vide ;
- mot de passe non vide.

Si les champs sont valides, elle lance :

```java
firebaseAuth.signInWithEmailAndPassword(email, password)
```

### Explication

`signInWithEmailAndPassword(email, password)` demande a Firebase Authentication :

```text
Est-ce qu'un utilisateur existe avec cet email et ce mot de passe ?
```

Si oui :

- Firebase connecte l'utilisateur ;
- on recupere l'utilisateur avec `authResult.getUser()`;
- on recupere son `uid`;
- on lit son role dans Firestore.

Si non :

- une erreur est affichee.

---

## 6. Recuperation Du UID

Apres connexion reussie :

```java
FirebaseUser user = authResult.getUser();
```

Puis :

```java
loadUserRoleAndRedirect(user.getUid());
```

### Qu'est-ce que le UID ?

Le UID est l'identifiant unique de l'utilisateur Firebase.

Il permet de faire le lien entre :

```text
Firebase Authentication
```

et :

```text
Firestore
```

Dans ce projet, la structure choisie est :

```text
users/{uid}
```

Donc si Firebase Auth donne :

```text
uid = abc123
```

alors l'application lit :

```text
users/abc123
```

---

## 7. Lecture Du Role Dans Firestore

Nouvelle methode :

```java
private void loadUserRoleAndRedirect(String uid)
```

Code principal :

```java
firestore.collection("users")
        .document(uid)
        .get()
```

### Explication

Cette ligne lit le document Firestore correspondant a l'utilisateur connecte.

Structure attendue :

```text
users
└── uid_utilisateur
    ├── fullName: "Jean Dupont"
    ├── email: "jean@email.com"
    ├── phone: "0612345678"
    └── role: "patient"
```

Le champ important ici est :

```java
String role = documentSnapshot.getString("role");
```

---

## 8. Redirection Si Role Patient

Si le role est `patient` :

```java
if ("patient".equals(role)) {
    Intent intent = new Intent(LoginActivity.this, PatientHomeActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
    startActivity(intent);
    finish();
    return;
}
```

### Explication

`Intent` sert a ouvrir une autre Activity.

Ici :

```java
new Intent(LoginActivity.this, PatientHomeActivity.class)
```

signifie :

```text
Depuis LoginActivity, ouvrir PatientHomeActivity.
```

`startActivity(intent)` lance le nouvel ecran.

`finish()` ferme l'ecran login pour eviter que l'utilisateur revienne dessus avec le bouton retour.

Les flags :

```java
Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK
```

aident a nettoyer la pile de navigation.

---

## 9. Cas Profil Firestore Introuvable

Si le document `users/{uid}` n'existe pas :

```java
if (!documentSnapshot.exists()) {
    Toast.makeText(this, "Profil utilisateur introuvable", Toast.LENGTH_LONG).show();
    firebaseAuth.signOut();
    return;
}
```

### Pourquoi deconnecter ?

Parce que l'utilisateur existe dans Firebase Auth, mais son profil avec role n'existe pas dans Firestore.

Sans role, l'application ne sait pas vers quel espace rediriger.

Donc elle deconnecte l'utilisateur pour eviter un etat incomplet.

---

## 10. Cas Role Non Supporte

Pour le moment, seul le role `patient` est implemente.

Si le role est autre chose :

```java
Toast.makeText(this, "Role non pris en charge pour le moment : " + role, Toast.LENGTH_LONG).show();
firebaseAuth.signOut();
```

### Pourquoi ?

L'application aura plus tard :

- patient ;
- doctor ;
- admin.

Mais actuellement, seuls les patients ont un ecran d'accueil.

Donc les roles `doctor` et `admin` seront ajoutes plus tard.

---

## 11. Gestion Des Erreurs Login

Nouvelle methode :

```java
private void showLoginError(Exception exception)
```

Cas geres :

| Erreur Firebase | Message affiche |
|---|---|
| `FirebaseAuthInvalidCredentialsException` | Email ou mot de passe incorrect |
| `FirebaseAuthInvalidUserException` | Aucun compte trouve avec cet email |
| Autre erreur | Erreur de connexion + message Firebase |

Cela donne des messages plus clairs pour l'utilisateur.

---

## 12. Etat Loading Du Bouton

Nouvelle methode :

```java
private void setLoading(boolean isLoading)
```

Code :

```java
buttonLogin.setEnabled(!isLoading);
buttonLogin.setText(isLoading ? "Connexion..." : "Se connecter");
```

### Role

Quand la connexion commence :

```java
setLoading(true);
```

Le bouton est desactive et affiche :

```text
Connexion...
```

Quand une erreur arrive :

```java
setLoading(false);
```

Le bouton redevient cliquable.

Cela evite les doubles clics pendant la connexion.

---

## 13. Methode Helper `getText()`

Nouvelle methode :

```java
private String getText(TextInputEditText editText)
```

Role :

- eviter les erreurs si le champ est vide ou `null` ;
- convertir le contenu en `String` ;
- supprimer les espaces au debut et a la fin.

Code :

```java
if (editText.getText() == null) {
    return "";
}

return editText.getText().toString().trim();
```

---

## 14. Flux Complet Apres Modification

Flux actuel :

```text
Utilisateur entre email + mot de passe
        |
        v
Clique sur "Se connecter"
        |
        v
FirebaseAuth.signInWithEmailAndPassword()
        |
        v
Connexion reussie ?
        |
        v
Recuperer UID Firebase
        |
        v
Lire users/{uid} dans Firestore
        |
        v
Lire le champ role
        |
        v
role == "patient" ?
        |
        v
Ouvrir PatientHomeActivity
```

---

## 15. Exemple Firestore Attendu

Pour que la redirection fonctionne, Firestore doit contenir un document comme :

```text
Collection: users
Document ID: UID Firebase Auth

Fields:
fullName: "Jean Dupont"
email: "jean@example.com"
phone: "0612345678"
role: "patient"
createdAt: timestamp
uid: "UID Firebase"
```

Le plus important pour la redirection est :

```text
role: "patient"
```

Attention :

```text
"patient" != "Patient"
```

Le code verifie exactement :

```java
"patient".equals(role)
```

Donc la valeur doit etre en minuscules.

---

## 16. Verification Compilation

Commande executee :

```text
.\gradlew.bat :app:assembleDebug
```

Resultat :

```text
BUILD SUCCESSFUL
```

Cela confirme que :

- les imports Firebase sont corrects ;
- `PatientHomeActivity` existe ;
- le code Java compile ;
- le manifest est coherent ;
- les dependances Firebase sont presentes.

---

## 17. Tests A Faire Dans L'Application

### Test 1 : Patient valide

Conditions :

- utilisateur existe dans Firebase Authentication ;
- document `users/{uid}` existe ;
- champ `role = "patient"`.

Resultat attendu :

```text
LoginActivity -> PatientHomeActivity
```

### Test 2 : Mauvais mot de passe

Resultat attendu :

```text
Email ou mot de passe incorrect
```

### Test 3 : Compte Auth existe mais profil Firestore absent

Resultat attendu :

```text
Profil utilisateur introuvable
```

Puis deconnexion.

### Test 4 : Role non supporte

Exemple :

```text
role = "doctor"
```

Resultat attendu :

```text
Role non pris en charge pour le moment : doctor
```

Puis deconnexion.

---

## 18. Ce Qui Reste A Faire Plus Tard

| Fonction | A faire |
|---|---|
| Redirection doctor | Creer `DoctorHomeActivity`, puis ajouter `role = "doctor"` |
| Redirection admin | Creer `AdminHomeActivity`, puis ajouter `role = "admin"` |
| Mot de passe oublie | Implementer `sendPasswordResetEmail()` |
| Messages UI plus beaux | Remplacer certains Toast par TextInputLayout errors ou Snackbar |
| Securite Firestore | Configurer les rules Firestore par role |

---

## 19. Resume Pedagogique

Avant, le login ne faisait rien de reel.

Maintenant, il suit la logique complete :

```text
Firebase Authentication = verifie l'identite
Firestore = indique le role
Intent = ouvre le bon ecran
```

Dans une application avec plusieurs types d'utilisateurs, il ne suffit pas de connecter l'utilisateur.

Il faut aussi savoir :

```text
Qui est-il ?
```

C'est pour cela que le champ `role` est important.

Pour le moment :

```text
role = patient -> PatientHomeActivity
```

Plus tard :

```text
role = doctor -> DoctorHomeActivity
role = admin -> AdminHomeActivity
```

---

## 20. Conclusion

La redirection par role est maintenant implementee pour le role `patient`.

Le login Firebase est reel :

- email + mot de passe ;
- lecture Firestore ;
- verification du role ;
- navigation vers l'espace patient.

Le projet compile correctement.
