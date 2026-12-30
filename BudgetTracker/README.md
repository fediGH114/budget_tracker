# Budget Tracker (Android, Java)

Application de suivi de budget : ajout, modification et suppression de dépenses / revenus,
solde en temps réel et camembert des dépenses par catégorie.

## Ouvrir le projet
1. Android Studio → **Open** → dossier `BudgetTracker`.
2. Laisser Gradle se synchroniser (Android Studio propose de créer le wrapper si besoin).
3. Lancer sur un AVD ou un smartphone (minSdk 24).

## Structure (liée aux cours)
| Fichier | Notion du cours |
|---|---|
| `AndroidManifest.xml` | Manifeste, activité MAIN/LAUNCHER, activités déclarées |
| `data/BudgetContract` | Définition du modèle (interface héritant de BaseColumns) |
| `data/BudgetDbHelper` | SQLiteOpenHelper : onCreate / onUpgrade |
| `data/TransactionDao` | DAO + Cursor (moveToNext, getString...) |
| `model/Transaction` | JavaBean (POJO) |
| `ui/MainActivity` | RecyclerView, LayoutManager, onResume, menu, Intent |
| `ui/TransactionAdapter` + `TransactionViewHolder` | Adaptateur, ViewHolder, écouteur de clics personnalisé |
| `ui/EditActivity` | Intent + extras (putExtra / getLongExtra), Spinner, DatePickerDialog, finish() |
| `ui/PieChartView` | Vue personnalisée, Canvas, Paint (aucun `new` dans onDraw) |
| `res/values/strings.xml` | Ressources texte et tableaux (localisables) |

## Utilisation
- Bouton **Ajouter** : nouvelle opération.
- Clic sur une ligne : modifier. Clic long : supprimer.
- Menu **Statistiques** : camembert des dépenses par catégorie.

## Idées d'extensions
Filtre par mois, budget mensuel par catégorie, export CSV, traduction (`values-en/strings.xml`).
