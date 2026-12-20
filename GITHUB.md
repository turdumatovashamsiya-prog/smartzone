# Как выложить проект на GitHub

## 1. Один раз: установить и настроить git

Проверьте, что git установлен (на macOS он ставится вместе с Xcode Command Line Tools):

```bash
git --version
```

Укажите имя и e-mail, которые будут видны в коммитах:

```bash
git config --global user.name "Ваше Имя"
```

```bash
git config --global user.email "you@example.com"
```

## 2. Создать репозиторий на github.com

1. Войдите на https://github.com → **New repository**.
2. Name: `smartzone` (или `shamsiiaoop`), Public или Private — как требует преподаватель.
3. **Не** ставьте галочки README, .gitignore и license: они уже есть в проекте.
4. Нажмите **Create repository** и скопируйте адрес вида `https://github.com/turdumatovashamsiya-prog/smartzone.git`.

## 3. Первый коммит и загрузка

В терминале перейдите в папку проекта:

```bash
cd ~/IdeaProjects/shamsiiaoop
```

```bash
git init
```

```bash
git add .
```

```bash
git commit -m "SmartZone: online store, stages 1-5"
```

```bash
git branch -M main
```

```bash
git remote add origin https://github.com/turdumatovashamsiya-prog/smartzone.git
```

```bash
git push -u origin main
```

При первом `push` GitHub попросит войти. Вместо пароля нужен **Personal Access Token**:
GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic) → Generate new token,
галочка `repo`. Вставьте токен, когда терминал спросит пароль.

Другой путь: войти через GitHub CLI (`brew install gh`, затем `gh auth login`) или через IntelliJ IDEA
(Settings → Version Control → GitHub → Add account).

## 4. Что не попадёт в репозиторий

Файл `.gitignore` уже исключает `target/` (сборка), `data/` (локальная база H2), `uploads/` (загруженные фото)
и файлы IDE. Перед первым коммитом проверьте список файлов:

```bash
git status
```

## 5. Последующие изменения

```bash
git add .
```

```bash
git commit -m "Коротко: что изменили"
```

```bash
git push
```

## 6. Через IntelliJ IDEA без терминала

1. **VCS → Enable Version Control Integration → Git**.
2. **Git → Commit** (Cmd+K): отметьте файлы, напишите сообщение, нажмите Commit.
3. **Git → GitHub → Share Project on GitHub**: укажите имя репозитория, и IDEA сама создаст его и загрузит код.

## 7. Как проверить

Откройте страницу репозитория. Там должны быть `README.md` (GitHub покажет его на главной), `pom.xml`,
`mvnw` и `src/`. Преподаватель может склонировать проект и запустить его так:

```bash
git clone https://github.com/turdumatovashamsiya-prog/smartzone.git
```

```bash
cd smartzone && ./mvnw spring-boot:run
```
