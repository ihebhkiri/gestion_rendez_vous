# Rapport technique - Correction du champ date du rendez-vous

## 1. Probleme constate

Dans l'ecran **Prendre rendez-vous**, le champ date etait defini avec :

```xml
android:inputType="date"
```

Le probleme est que ce type de champ ne force pas automatiquement un format de date lisible.

Sur certains claviers Android, l'utilisateur peut saisir uniquement des chiffres.

Exemple :

```text
20052026
```

Au lieu de :

```text
20/05/2026
```

Dans Firestore, la date etait donc sauvegardee comme une suite de chiffres :

```text
date: "20052026"
```

Ce format est moins clair pour l'utilisateur et plus difficile a relire plus tard dans l'application.

---

## 2. Cause technique

`android:inputType="date"` ne cree pas automatiquement un calendrier.

Il indique seulement a Android que le champ attend une date, mais :

- il ne bloque pas toujours la saisie manuelle ;
- il ne met pas automatiquement les `/` ;
- il ne garantit pas le format `jj/MM/aaaa` ;
- le comportement peut changer selon le clavier du telephone.

Donc, pour un projet simple mais propre, la meilleure correction est d'utiliser un `DatePickerDialog`.

---

## 3. Fichiers modifies

| Fichier | Modification |
|---|---|
| `BookAppointmentActivity.java` | Ajout d'un `DatePickerDialog` pour choisir la date |
| `activity_book_appointment.xml` | Le champ date est devenu non saisissable au clavier |

---

## 4. Modification dans `activity_book_appointment.xml`

Avant, le champ date utilisait :

```xml
android:inputType="date"
```

Maintenant, il utilise :

```xml
android:clickable="true"
android:focusable="false"
android:inputType="none"
```

### Explication

| Attribut | Role |
|---|---|
| `android:clickable="true"` | Le champ peut recevoir un clic |
| `android:focusable="false"` | Le clavier ne s'ouvre pas automatiquement |
| `android:inputType="none"` | Le champ n'est plus saisi directement au clavier |

Le patient clique donc sur le champ, puis choisit la date dans un calendrier Android.

---

## 5. Modification dans `BookAppointmentActivity.java`

Un import a ete ajoute :

```java
import android.app.DatePickerDialog;
```

Deux autres imports sont utilises pour gerer et formater la date :

```java
import java.util.Calendar;
import java.util.Locale;
```

Dans `setupClickListeners()`, le champ date ouvre maintenant le calendrier :

```java
editTextDate.setOnClickListener(view -> showDatePicker());
```

La methode ajoutee est :

```java
private void showDatePicker() {
    Calendar calendar = Calendar.getInstance();
    int year = calendar.get(Calendar.YEAR);
    int month = calendar.get(Calendar.MONTH);
    int day = calendar.get(Calendar.DAY_OF_MONTH);

    DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, selectedYear, selectedMonth, selectedDay) -> {
                String formattedDate = String.format(
                        Locale.FRANCE,
                        "%02d/%02d/%04d",
                        selectedDay,
                        selectedMonth + 1,
                        selectedYear
                );
                editTextDate.setText(formattedDate);
            },
            year,
            month,
            day
    );

    datePickerDialog.show();
}
```

---

## 6. Format final de la date

La date est maintenant formatee avec :

```java
"%02d/%02d/%04d"
```

Cela signifie :

| Partie | Signification | Exemple |
|---|---|---|
| `%02d` | Jour sur 2 chiffres | `05`, `20` |
| `%02d` | Mois sur 2 chiffres | `01`, `12` |
| `%04d` | Annee sur 4 chiffres | `2026` |

Exemple final :

```text
20/05/2026
```

Dans Firestore, le champ devient :

```text
date: "20/05/2026"
```

---

## 7. Pourquoi `selectedMonth + 1` ?

Dans Android, les mois commencent a `0`.

Cela signifie :

| Valeur Android | Mois reel |
|---|---|
| `0` | Janvier |
| `1` | Fevrier |
| `4` | Mai |
| `11` | Decembre |

Donc, pour afficher le vrai mois, il faut faire :

```java
selectedMonth + 1
```

Sans cela, mai pourrait etre affiche comme avril.

---

## 8. Resultat pour l'utilisateur

Avant :

1. L'utilisateur tapait une date au clavier.
2. La date pouvait etre sauvegardee comme `20052026`.

Maintenant :

1. L'utilisateur clique sur le champ date.
2. Un calendrier Android s'ouvre.
3. L'utilisateur choisit une date.
4. Le champ affiche automatiquement une date propre.
5. Firestore recoit une valeur lisible.

Exemple :

```text
20/05/2026
```

---

## 9. Test effectue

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
- `DatePickerDialog` est correctement importe ;
- le champ date est bien reconnu dans `BookAppointmentActivity`.

---

## 10. Points a verifier manuellement

Sur emulateur ou telephone :

1. Ouvrir l'application.
2. Se connecter avec un compte patient.
3. Aller dans **Prendre RDV**.
4. Cliquer sur le champ **Date**.
5. Verifier qu'un calendrier s'ouvre.
6. Choisir une date.
7. Verifier que le champ affiche une valeur comme :

```text
20/05/2026
```

8. Confirmer le rendez-vous.
9. Verifier dans Firestore que le champ `date` contient bien une date lisible avec les `/`.

---

## 11. Limite actuelle

La date est encore stockee comme texte dans Firestore.

Pour un mini-projet etudiant, c'est acceptable et simple.

Plus tard, pour une application plus avancee, on pourrait stocker la date sous forme de `Timestamp` Firestore afin de faciliter :

- le tri par date ;
- les recherches par periode ;
- la comparaison entre plusieurs rendez-vous ;
- la verification de disponibilite.

