-- Match both the edited Hungarian source and the V33 translation before updating.

UPDATE attraction_translation AS dest
SET name = changes.translated
FROM attraction AS a
JOIN attraction_translation AS hu ON hu.attraction_id = a.id AND hu.language_code = 'hu',
(VALUES
    ('ro', 'Munții Parâng', 'Telescaunul din Munții Parâng'),
    ('en', 'Parâng Mountains', 'Parâng Mountains Chairlift')
) AS changes(language_code, previous, translated)
WHERE a.slug = 'paring-hegyseg'
    AND COALESCE(hu.name, '') = 'Páring-hegység Libegőzés'
    AND dest.attraction_id = a.id
    AND dest.language_code = changes.language_code
    AND dest.name = changes.previous;

UPDATE attraction_translation AS dest
SET practical_information = changes.translated
FROM attraction AS a
JOIN attraction_translation AS hu ON hu.attraction_id = a.id AND hu.language_code = 'hu',
(VALUES
    ('ro', 'Instalația de transport pe cablu nu funcționează momentan. Vizitatorii sunt transportați cu microbuzul până la prima poartă a cetății.', 'Instalația de transport pe cablu nu funcționează momentan. Un microbuz duce vizitatorii până la prima poartă a cetății. Se poate ajunge acolo și cu o mașină mică.'),
    ('en', 'The lift is currently out of service. A minibus takes visitors to the first gate of the fortress.', 'The lift is currently out of service. A minibus takes visitors to the first gate of the fortress. You can also reach the gate in a small car.')
) AS changes(language_code, previous, translated)
WHERE a.slug = 'deva-vara'
    AND COALESCE(hu.practical_information, '') = 'A felvonó jelenleg nem működik, ezért a látogatókat kisbusz szállítja fel a vár első kapujához, de kis autóval is megközelíthető.'
    AND dest.attraction_id = a.id
    AND dest.language_code = changes.language_code
    AND dest.practical_information = changes.previous;

UPDATE attraction_translation AS dest
SET admission_information = changes.translated
FROM attraction AS a
JOIN attraction_translation AS hu ON hu.attraction_id = a.id AND hu.language_code = 'hu',
(VALUES
    ('ro', 'Intrarea în catedralele catolică și ortodoxă din cetatea habsburgică este liberă.', 'Intrare liberă.'),
    ('en', 'Admission to the Catholic and Orthodox cathedrals inside the Habsburg citadel is free.', 'Free admission.')
) AS changes(language_code, previous, translated)
WHERE a.slug = 'gyulafehervar'
    AND COALESCE(hu.admission_information, '') = 'ingyenes.'
    AND dest.attraction_id = a.id
    AND dest.language_code = changes.language_code
    AND dest.admission_information = changes.previous;

UPDATE attraction_translation AS dest
SET admission_information = changes.translated
FROM attraction AS a
JOIN attraction_translation AS hu ON hu.attraction_id = a.id AND hu.language_code = 'hu',
(VALUES
    ('ro', 'Intrare 10 lei de persoană.', 'Intrare 10 lei de persoană. Vă recomandăm să anunțați în prealabil îngrijitorul bisericii la +40733810887.'),
    ('en', 'Admission is 10 lei per person.', 'Admission is 10 lei per person. Please call the church caretaker in advance at +40733810887.')
) AS changes(language_code, previous, translated)
WHERE a.slug = 'oraljaboldogfalvi-reformatus-templom'
    AND COALESCE(hu.admission_information, '') = 'Belépő: 10 lej/fő.
Előre bejelentkezés ajánlott a gondnoknál: +40733810887'
    AND dest.attraction_id = a.id
    AND dest.language_code = changes.language_code
    AND dest.admission_information = changes.previous;

UPDATE attraction_translation AS dest
SET practical_information = changes.translated
FROM attraction AS a
JOIN attraction_translation AS hu ON hu.attraction_id = a.id AND hu.language_code = 'hu',
(VALUES
    ('ro', 'Merită o oprire dacă vă mai rămâne timp pe traseu.', NULL),
    ('en', 'Worth a stop if time allows on the tour.', NULL)
) AS changes(language_code, previous, translated)
WHERE a.slug = 'oraljaboldogfalvi-reformatus-templom'
    AND COALESCE(hu.practical_information, '') = ''
    AND dest.attraction_id = a.id
    AND dest.language_code = changes.language_code
    AND dest.practical_information = changes.previous;
