# Novel Hub — Java Swing Novel Reader

![Java](https://img.shields.io/badge/Java-11%2B-00D9A0?style=flat-square) ![Swing](https://img.shields.io/badge/GUI-Java_Swing-11191B?style=flat-square) ![OOP](https://img.shields.io/badge/OOP-2nd_Semester_Project-00D9A0?style=flat-square)

A novel reading desktop app built as a second-semester Object-Oriented Programming project — 18 public-domain novels with real covers, accounts, reading progress, favorites, search and author publishing. No external libraries; everything is stored as plain `.txt` files.

![Novel Hub preview — the 18 bundled novels](docs/preview-v2.png)

## Highlights

- **18 public-domain novels** (Project Gutenberg texts) with chapter-by-chapter reading
- **Home** with search and recommendations based on what you read
- **Library** with Continue Reading and Favorites; reader resumes where you stopped
- **Explore:** live name search + up to 4 combined tag filters
- **Authors** can publish, edit and delete their own novels; import any `.txt` book
- **Profile ranks I–V** from reading/publishing points, keyboard-controlled reader

## Where the OOP is

| Idea | Where |
|---|---|
| Abstraction | `User` and `Page` are abstract classes; `NovelRepository` is an interface |
| Inheritance | `Reader` and `Author` extend `User`; every screen extends `Page` |
| Polymorphism | `Author.getPoints()` / `canPublish()`; `Page.canLeave()` / `onLeave()` per screen |
| Encapsulation | Private fields in `User` and `Novel`; file handling inside the `data` package |

## Run

Download **`NovelHub.zip`** from this repo (full app including novel texts and covers), unzip, then:

- Windows: double-click `run.bat`
- macOS / Linux: `sh run.sh`
- IDE: mark `src` as source folder, working directory = project folder, run `novelhub.Main`

Needs JDK 11+. Demo account: **Saif / 1234** (Author), or create your own Reader/Author account.

## Author

**Muhammad Khubaib** — Software Engineering, COMSATS University Islamabad · [GitHub](https://github.com/ikhubaibktk) · [LinkedIn](https://www.linkedin.com/in/ikhubaibktk/)
