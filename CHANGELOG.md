# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.4.0] - 2026-12-04

### Added
- **The expedition dog (#2):** Argo – Odysseus' dog, renamable – grows with your cleanings: a puppy, a helper at 60, a sniffer at 250, the keeper of the dig at 700, with more expedition kit on him at each stage. At milestones from 10 to 700 cleanings he digs up twelve things – a bone, a bandana, a brush, a trowel… up to a scarab – each with a line of its own. His card is in the journal, his page shows the stages and the collection, and the end of a cleaning shows him digging when he found something. At night he sleeps. The dog and his things are drawn in the app's muted palette.
- **A word widget (#3):** «A find» puts one of your finds with its meaning and dig on the home screen – a new one every hour, the next one on ↻, and a tap on the card starts a cleaning.

### Changed
- **The bottom menu:** «+» is no longer a ball sunk below the tabs but a filled pill in the same row, with the word «Add» under it.

<!-- tg
В Стеле появился пёс экспедиции Арго: он растёт вместе с твоими расчистками и откапывает 12 вещей для экспедиции – от косточки до скарабея.
Новый виджет «Находка»: слово с переводом на главном экране, каждый час новое.
Кнопка «+» в нижнем меню теперь стоит ровно в ряд с вкладками.
-->

## [1.3.1] - 2026-11-08

### Added
- Support Stele: Settings → StillCraft has a fifth line, «Поддержать Стелу · на новые раскопы и кисточки», which opens the StillCraft support page in the browser.

<!-- tg
В настройках, в блоке StillCraft, появилась строчка «Поддержать Стелу» – на новые раскопы и кисточки.
-->

## [1.3.0] - 2026-11-08

### Added
- Dark theme (#1): the museum after closing – umber dark, text in limestone, accents fired lighter to read on the dark. Settings → Theme: System, Light or Dark; the status and navigation bar icons follow.

<!-- tg
Тёмная тема: музей после закрытия. Включается в Настройках → Тема – как в системе, светлая или тёмная.
-->

## [1.2.1] - 2026-10-25

### Added
- Community links in settings: report a bug, suggest an idea or follow updates through the StillCraft bot on Telegram, and the StillCraft chat.

<!-- tg skip -->

## [1.2.0]

- Anki import asks which field is the front, the back and the example, showing what each field holds and a preview. The first guess skips fields that are only a sound, so dictionary decks come in with their meanings.
- The import runs on the app's own time: leaving the screen no longer cuts a big deck short. Sounds are skipped while unpacking.
- Importing an Anki deck is offered on the empty Digs screen too.
- Long answers (dictionary definitions) are set in a smaller, plain hand so they fit; pictures show whole instead of cropped.

## [1.1.2]

- A big dig no longer stalls the museum for a moment on opening.

## [1.1.1]

- Fixed a crash on start with a big dig (an imported Anki deck): the forgeries were shuffled inside a sort.

## [1.1.0]

- Every screen explains itself on a first visit: a placard with what happens there and what to do, put away with "Got it". Settings → Hints shows them all again.

## [1.0.0]

- First release: a museum you fill yourself. Digs for each collection; finds as pairs, terms, phrases with [gaps] and questions, with your own sentence, an association, where you met it and a picture.
- Cleanings scheduled by FSRS-4.5: recall first (typed answers are checked, typos forgiven), stake one to three chisel strikes, then the brush sweeps the dust off the answer. Pairs asked both ways and, in a language dig, by ear.
- Five stages from the ground to the showcase, drawn on each shard; a green patina on what has gathered dust.
- Vessels that glue together with gold seams once every shard is clean; the workshop for finds cracked by a confident mistake; the restorer's eye for calibration.
- Today's test pit with a rare find, the sealed door once a month that opens a new hall, forgeries built from the finds you confuse.
- Sift a text: what share of it you know, finds confirmed with a real sentence, new words taken into a dig.
- Quick ways in: share or select text in any app, a quick-settings tile, launcher shortcuts, voice, lists, CSV and Anki decks (.apkg, including the newest zstd packages).
- The evening bell, the field journal, a backup to one file with pictures. English and Russian; Russian addresses you as he or she.
