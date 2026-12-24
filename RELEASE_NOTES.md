## 🎵 Now Playing IRL 3.1.2 — Correctif crash au démarrage (1.21.9 → 1.21.11 uniquement)

**Choisis le `.jar` qui correspond à ta version de Minecraft** et place-le dans ton dossier `mods/` (Fabric Loader + Fabric API requis).

### 🐛 Corrigé dans la 3.1.2
- **Crash au démarrage sur Minecraft 1.21.9, 1.21.10 et 1.21.11** (`Cannot create key binding key.nowplayingirl.toggle` → `NoSuchMethodException … Category.create`) : la recherche de la fabrique de catégorie de touches par son nom Yarn (`"create"`) n'est pas remappée en Intermediary dans les jars de production (`method_74698`), donc elle ne fonctionnait qu'en environnement de développement. Elle se fait maintenant par signature (type uniquement, sans nom), la catégorie n'est créée qu'une seule fois (sinon le second raccourci plantait aussi sur doublon), avec repli sur le constructeur plutôt qu'un crash. Le libellé de la catégorie dans l'écran des touches est aussi corrigé (`key.category.nowplayingirl.category`).

### ⚠️ Release limitée aux versions concernées
Cette 3.1.2 ne contient que **3 jars : `mc1.21.9`, `mc1.21.10`, `mc1.21.11`**. Les autres versions (1.21.6, 1.21.7, 1.21.8 et 26.1 → 26.3) n'étaient pas touchées par ce bug : elles restent sur la 3.1.1, inutile de les retélécharger.

### Rappel
11 versions supportées au total : **1.21.6 → 1.21.11** (Java 21) et **26.1 → 26.3** (Java 25, Loader 0.20.1+). 193 applications musicales reconnues (Spotify, TIDAL, AIMP, VLC, YouTube…), 12 thèmes, barre de progression, pochettes d'album.
