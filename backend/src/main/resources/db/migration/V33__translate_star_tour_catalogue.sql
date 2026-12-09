INSERT INTO tourism_collection_translation (collection_id, language_code, name)
SELECT p.id, t.language_code, t.name
FROM (VALUES
    ('77c8da33-d2bc-5b44-a35c-a9247353b658',
     'ro',
     'De-a lungul Mureșului'),
    ('77c8da33-d2bc-5b44-a35c-a9247353b658',
     'en',
     'Along the Mureș River'),
    ('b02bcebf-aa81-513d-a9df-2be49d365a00',
     'ro',
     'Pe urmele aurului'),
    ('b02bcebf-aa81-513d-a9df-2be49d365a00',
     'en',
     'On the Trail of Gold'),
    ('e4b76131-d997-51e2-a1d7-c64a2f10c2d2',
     'ro',
     'Moștenirea Huniazilor și Depresiunea Hațegului'),
    ('e4b76131-d997-51e2-a1d7-c64a2f10c2d2',
     'en',
     'The Hunyadi Legacy and the Hațeg Basin')
) AS t(id, language_code, name)
JOIN tourism_collection p ON p.id = CAST(t.id AS UUID)
ON CONFLICT (collection_id, language_code) DO NOTHING;

INSERT INTO star_tour_translation (star_tour_id, language_code, name, short_description, detailed_description)
SELECT p.id, t.language_code, t.name, t.short_description, t.detailed_description
FROM (VALUES
    ('1cb58299-6d38-5e68-a571-594b1c6bd5dd',
     'ro',
     'Munții Parâng și Depresiunea Hațegului',
     'Excursie de o zi printre peisaje montane, monumente ale naturii și locuri istorice.',
     'Traseul pornește de la priveliștile Munților Parâng și trece prin Cheile Băniței și Peștera Bolii înainte de a ajunge la Castelul Corvinilor. Dacă timpul permite, puteți vizita și biserica reformată din Sântămăria-Orlea și biserica de piatră din Densuș.'),
    ('1cb58299-6d38-5e68-a571-594b1c6bd5dd',
     'en',
     'The Parâng Mountains and the Hațeg Basin',
     'A day trip through mountain scenery, natural landmarks and historic sites.',
     'From the panoramic views of the Parâng Mountains, the route leads through Bănița Gorge and Bolii Cave to Corvin Castle. If time allows, you can also visit the Reformed church in Sântămăria-Orlea and the stone church in Densuș.'),
    ('4605e0e9-e5d6-5082-a0fc-c0ec24e16802',
     'ro',
     'Valea Mureșului și Alba Iulia',
     'Circuit istoric și cultural de o zi, de la Deva la Alba Iulia.',
     'Traseul leagă Cetatea Devei, vestigiile romane și cascada din Geoagiu-Băi de cetatea și catedralele din Alba Iulia. La muzeul sătesc din Cristur puteți descoperi moștenirea secuilor bucovineni.'),
    ('4605e0e9-e5d6-5082-a0fc-c0ec24e16802',
     'en',
     'The Mureș Valley and Alba Iulia',
     'A one-day historical and cultural circuit from Deva to Alba Iulia.',
     'The route takes in Deva Fortress, the Roman remains and waterfall at Geoagiu-Băi, and the citadel and cathedrals of Alba Iulia. The village museum in Cristur offers a glimpse of the heritage of the Bukovina Székely community.')
) AS t(id, language_code, name, short_description, detailed_description)
JOIN star_tour p ON p.id = CAST(t.id AS UUID)
ON CONFLICT (star_tour_id, language_code) DO NOTHING;

INSERT INTO attraction_translation (attraction_id, language_code, name, short_description, detailed_description, admission_information, practical_information)
SELECT p.id, t.language_code, t.name, t.short_description, t.detailed_description, t.admission_information, t.practical_information
FROM (VALUES
    ('5a09d762-ae0a-520e-a0da-b99d9a958a14',
     'ro',
     'Munții Parâng',
     'Al treilea masiv ca mărime din Carpații Meridionali, cu lacuri glaciare și o stațiune de schi.',
     '„…Coliba mea de păstor era ridicată la poalele unei pajiști alpine abrupte. Coasta muntelui îmi amintea de acoperișul unei biserici mărețe, deasupra căruia un perete de stâncă înalt de câteva sute de metri se înălța ca o clopotniță spre cerul înstelat. Lângă colibă străjuiau zâmbri, iar mai jos se întindea un codru întunecat de conifere, o pădure virgină…” (Viktor Maderspach, citat de Péter Pál Váradi)
În cartea sa Erdély, Kárpátok koronája, Váradi citează aceste rânduri ale lui Maderspach, care evocă sălbăticia neatinsă a Parângului.
Modelat de ghețari, Parângul este al treilea masiv ca mărime din Carpații Meridionali. Creasta își păstrează altitudinea pe distanțe mari, iar vârful Parângul Mare atinge 2.519 m.
Masivul se află pe malul stâng al Jiului și este ușor accesibil din Depresiunea Petroșani, cunoscută odinioară pentru minerit. În nord îl străbat văile afluenților Jiului și Lotrului. Spre est, creasta principală se leagă de Munții Căpățânii. În jur se află Munții Vâlcan, Retezat și munții Cugirului și ai Sibiului.
Pe versantul vestic se află o stațiune de schi. Turismul a început să se dezvolte la începutul secolului XX, când s-a construit primul refugiu. Telescaunul construit între 1969 și 1972 urcă de la 1.073 la 1.685 m. De aici se ajunge ușor pe Parângul Mic (2.074 m). Stațiunea oferă aproximativ 6,8 km de pârtii și numeroase locuri de cazare. (Balázs Nagy, 2010, pp. 9–23)',
     'Telescaun până la altitudinea de 1.700 m, 42 lei de persoană dus-întors.',
     NULL),
    ('5a09d762-ae0a-520e-a0da-b99d9a958a14',
     'en',
     'Parâng Mountains',
     'The third-largest range in the Southern Carpathians, with glacial lakes and a ski resort.',
     '“…My shepherd’s hut stood at the foot of a steep alpine meadow. The mountainside reminded me of the roof of a great church, above which a cliff hundreds of metres high rose like a steeple towards the starry sky. Stone pines stood guard beside the hut, and below it stretched a dark conifer forest, untouched old growth…” (Viktor Maderspach, quoted by Péter Pál Váradi)
In his book Erdély, Kárpátok koronája, Váradi quotes these lines by Maderspach, evoking the unspoilt wilderness of the Parâng Mountains.
Shaped by glaciers, Parâng is the third-largest range in the Southern Carpathians. Its ridge stays at a fairly even elevation, and its highest peak, Parângul Mare, reaches 2,519 metres.
The range lies on the left bank of the Jiu, within easy reach of the Petroșani Basin, once famous for mining. In the north, tributaries of the Jiu and Lotru cut valleys through the mountains. The main ridge joins the Căpățânii Mountains to the east. The surrounding ranges include the Vâlcan and Retezat Mountains and the highlands of Cugir and Sibiu.
A ski resort occupies the western slope. Tourism took root in the early 1900s, when the first mountain hut was built. The chairlift, built between 1969 and 1972, takes visitors from 1,073 to 1,685 metres. From there it is easy to reach Parângul Mic at 2,074 metres. The resort has around 6.8 km of ski runs and numerous places to stay. (Balázs Nagy, 2010, pp. 9–23)',
     'Return chairlift ride to an elevation of 1,700 metres, 42 lei per person.',
     NULL),
    ('05a8713a-edea-5469-a55b-dcda7e94ac5c',
     'ro',
     'Cheile Băniței',
     'Defileu îngust, lung de 100 m, săpat de pârâul Buta în Parcul Natural Grădiștea Muncelului-Cioclovina.',
     'Înainte de vărsarea în Jiu, pârâul Buta a săpat aceste chei din Parcul Natural Grădiștea Muncelului-Cioclovina. Pe cei 100 m ai defileului, pereții înalți de stâncă, modelați de apă de-a lungul timpului, se apropie până la doar câțiva metri unul de altul. (Dorina Niță, 2015, p. 130)',
     'Intrare 5 lei de persoană.',
     'Dacă vremea permite, puteți străbate cheile în sandale sau desculți. Evitați șlapii, pe care curentul pârâului îi poate lua ușor.'),
    ('05a8713a-edea-5469-a55b-dcda7e94ac5c',
     'en',
     'Bănița Gorge',
     'A narrow, 100-metre gorge carved by the Buta stream in Grădiștea Muncelului-Cioclovina Nature Park.',
     'Before it reaches the Jiu, the Buta stream has carved a remarkable passage through the rock in Grădiștea Muncelului-Cioclovina Nature Park. The gorge is 100 metres long and only a few metres wide. High walls rise on either side, sculpted by the water over time. (Dorina Niță, 2015, p. 130)',
     'Admission is 5 lei per person.',
     'Weather permitting, you can walk through the gorge in sandals or barefoot. Avoid flip-flops, as the stream has a current.'),
    ('34fe6663-359b-5f14-a950-a3714a5d352d',
     'ro',
     'Peștera Bolii',
     'Una dintre cele mai mari peșteri din Transilvania, lungă de 455 m și cu o acustică deosebită.',
     'Se spune că numele peșterii vine de la familia Boli, atestată în zonă în secolul al XV-lea. Peștera se află lângă șoseaua care duce de la Hațeg spre Valea Jiului, în Parcul Natural Grădiștea Muncelului-Cioclovina. Una dintre cele mai mari peșteri din Transilvania, are 455 m lungime și o diferență de nivel de numai 2–3 m. Un pârâu a săpat-o de-a lungul mileniilor, iar înălțimea medie este de 10–12 m.
Datorită acusticii deosebite, peștera găzduiește uneori evenimente. Minerii din Valea Jiului veneau adesea aici în pelerinaj. În peșteră se găsește și un altar al Sfintei Rozalia. (Dorina Niță, 2015, p. 132)',
     'Intrare 10 lei pentru adulți și 5 lei pentru pensionari și copii.',
     NULL),
    ('34fe6663-359b-5f14-a950-a3714a5d352d',
     'en',
     'Bolii Cave',
     'One of Transylvania’s largest caves, 455 metres long and known for its excellent acoustics.',
     'The cave is thought to take its name from the Boli family, recorded in the area in the 15th century. It lies beside the main road from Hațeg to the Jiu Valley, in Grădiștea Muncelului-Cioclovina Nature Park. One of Transylvania’s largest caves, it extends for 455 metres with a change in elevation of only 2–3 metres. A stream carved the passage over thousands of years, leaving an average ceiling height of 10–12 metres.
Its excellent acoustics make the cave an occasional venue for events. Miners from the Jiu Valley often came here on pilgrimage, and an altar dedicated to Saint Rosalia stands inside. (Dorina Niță, 2015, p. 132)',
     'Admission is 10 lei for adults and 5 lei for pensioners and children.',
     NULL),
    ('b1fd7575-3c9d-5797-af08-1739252b8936',
     'ro',
     'Castelul Corvinilor',
     'Castelul gotic și renascentist al Huniazilor, unul dintre cele mai frumoase monumente ale Transilvaniei.',
     '„Dacă Visegrád este cetatea regilor, atunci Hunedoara este regele cetăților!” (Kálmán Mikszáth)
Numele Hunedoarei apare pentru prima dată în documente din 1265. István Bóna considera că numele cetății ar putea proveni de la un comite numit Hunod. Géza Kuun a sugerat că ar putea păstra numele hunilor lui Attila.
În secolul al XIII-lea, pe locul actualului castel exista deja o fortificație simplă. Aici și-a ridicat castelul Ioan de Hunedoara. Drumul roman ducea tot în această direcție, ceea ce sugerează că așezarea ar fi putut avea și un fort roman. În minele de deasupra orașului se mai găsesc urme ale exploatărilor romane.
În 1409, printr-un act de donație, regele Sigismund a acordat cetatea ostașului regal Wajk Buthi, familiei sale și fiului său, numit Hunyadi în document.
Ioan de Hunedoara a construit în două etape. Între 1441 și 1446 a întărit sistemul de apărare, iar între 1446 și 1453 a extins cetatea pentru a o transforma în reședință. Din această a doua etapă datează capela, aripa palatului, Sala Cavalerilor și sala de ceremonii cunoscută drept Sala Dietei.
În secolul al XVII-lea, Gabriel Bethlen a continuat lucrările, amenajând castelul după gustul său și adăugând aripa care îi poartă numele. Istoricul István Schreiber enumeră 22 de stăpâni ai castelului, primul fiind Ioan de Hunedoara. Domeniul a trecut la Matia Corvin și apoi la Ioan Corvin. Mai mulți membri ai familiei Török au stăpânit castelul, iar familia Bethlen l-a deținut timp de decenii. Printre proprietari s-au numărat și Mihail Apafi I și al II-lea. După moartea ultimei proprietare, Kata Bethlen, castelul a revenit fiscului.
Castelul a fost restaurat în mai multe rânduri în secolul al XIX-lea. La 13 aprilie 1854, un incendiu izbucnit din neglijența administratorului districtual Dombrády a mistuit castelul. Administrația din Sibiu a finanțat lucrările urgente, apoi profesorul universitar budapestan Lajos Arányi a susținut cauza restaurării. Lucrările au continuat sub ministrul culturii Ágost Trefort și responsabilul pentru monumente Lajos Candid Hegedüs. István Möller a restaurat Sala Cavalerilor și aripa Matia. (István Schreiber, 2006, pp. 5–25)',
     'Bilete individuale pentru adulți 55 lei, pensionari 30 lei, copii 15 lei. Pentru grupuri de peste 20 de persoane, tarifele sunt de 45 lei pentru adulți, 25 lei pentru pensionari și 10 lei pentru copii.',
     NULL),
    ('b1fd7575-3c9d-5797-af08-1739252b8936',
     'en',
     'Corvin Castle',
     'The Hunyadi family’s Gothic and Renaissance castle, one of Transylvania’s finest historic monuments.',
     '“If Visegrád is the castle of kings, then Hunedoara is the king of castles!” (Kálmán Mikszáth)
The name Hunyad first appears in documents from 1265. István Bóna suggested that the fortress took its name from a county governor called Hunod. Géza Kuun thought it might preserve the name of Attila’s Huns.
A simple fortress already stood here in the 13th century. John Hunyadi built his castle on its site. A Roman road led here, suggesting that the settlement may once have had a Roman fort. The mines above the town also show traces of Roman workings.
In a deed of 1409, King Sigismund granted the fortress to the royal soldier Wajk Buthi, his family and his son, whom the deed calls Hunyadi.
John Hunyadi built in two stages. Between 1441 and 1446 he strengthened the defences, then from 1446 to 1453 he enlarged the castle to make it a comfortable residence. The chapel, palace wing, Knights’ Hall and ceremonial chamber known as the Diet Hall date from this second phase.
In the 17th century Gabriel Bethlen remodelled the castle to his own taste, adding the wing that bears his name. Historian István Schreiber counts 22 lords of the castle, beginning with John Hunyadi. The estate passed to Matthias Hunyadi and then to John Corvinus. The Török family supplied several lords, and the Bethlens held it for decades. Michael Apafi I and II also owned the castle. On the death of its last owner, Kata Bethlen, the estate passed to the treasury.
The castle underwent several restorations in the 19th century. On 13 April 1854 a fire caused by the negligence of district official Dombrády gutted the castle. The administration in Sibiu funded the most urgent repairs, and Budapest professor Lajos Arányi then took up its cause. Culture minister Ágost Trefort and monuments official Lajos Candid Hegedüs continued the work. István Möller oversaw the restoration of the Knights’ Hall and the Matthias wing. (István Schreiber, 2006, pp. 5–25)',
     'Individual tickets are 55 lei for adults, 30 lei for pensioners and 15 lei for children. For groups of more than 20, admission is 45 lei for adults, 25 lei for pensioners and 10 lei for children.',
     NULL),
    ('b1b23035-5d21-561c-a6f3-09ca7c551656',
     'ro',
     'Biserica reformată din Sântămăria-Orlea',
     'Biserică medievală aflată vizavi de castelul Kendeffy, cu unele dintre cele mai vechi picturi murale din Transilvania.',
     'Localitatea este menționată pentru prima dată în secolul al XIV-lea. În 1447, Ioan de Hunedoara a dăruit-o familiei Kende. Biserica deservea cetatea regală a Hațegului. Istoricii de artă o datează în secolul al XIII-lea, într-o perioadă de trecere de la romanic la gotic. Deasupra portalului romanic cu arc semicircular al bisericii cu o singură navă se deschide o fereastră gotică târzie.
În interior s-au păstrat picturi murale datate între 1311 și 1400, printre cele mai vechi din Transilvania. Inițial, pe pereți s-au pictat numai cruci de consacrare, apoi a fost zugrăvită întreaga biserică. Scenele în nuanțe de roșu și alb amintesc de tehnica maeștrilor italieni. În registrul superior al peretelui nordic este evocată natura divină a lui Isus. Pe laturile nordică și sudică apar Întruparea și Fecioara Maria, iar pe peretele sudic se află Cina cea de Taină. La sfârșitul secolului al XIV-lea, în cor au fost adăugate alte picturi. Inițial catolică, biserica a aparținut ordinului benedictin. Din secolul al XVIII-lea aparține Bisericii Reformate. Frescele au fost probabil acoperite atunci cu var. Flóris Rómer le-a redescoperit, iar István Möller le-a decopertat în 1908.
În secolul XX s-au efectuat puține lucrări de întreținere. La data studiului citat, picturile murale încă așteptau o conservare de specialitate. (István Schreiber, 2010, pp. 8–11)
Vizavi se află castelul familiei Kendeffy, care deținea întinse domenii în Depresiunea Hațegului și în Valea Jiului. Familia și-a câștigat titlurile prin sacrificii în campanii militare.
Într-o scrisoare din 1447, guvernatorul Ioan de Hunedoara enumeră campaniile în care s-au remarcat membrii familiei și le dăruiește Sântămăria-Orlea și alte proprietăți. În 1462, la Baia de Criș, regele Matia Corvin le recunoaște meritele militare și le acordă domeniul Várallja.
În 1493, regele Vladislav al II-lea îi dăruiește lui Mihály Kendeffy din Râu de Mori terenurile arabile, fânețele și pășunile de pe Jiu numite Pterela, Malee, Ratond, Mwrylowar și Nyak-mezew.
În anii 1870, Árpád Kendeffy a ridicat castelul neogotic de la Sântămăria-Orlea, înconjurându-l cu un parc englezesc. (Ferencz Sólyom-Fekete, 1888, pp. 75–94)',
     'Intrare 10 lei de persoană.',
     'Merită o oprire dacă vă mai rămâne timp pe traseu.'),
    ('b1b23035-5d21-561c-a6f3-09ca7c551656',
     'en',
     'Reformed Church of Sântămăria-Orlea',
     'A medieval church opposite Kendeffy Castle, with some of Transylvania’s oldest wall paintings.',
     'The village first appears in records in the 14th century. In 1447 John Hunyadi granted it to the Kende family. The church served the royal fortress of Hațeg. Art historians date it to the 13th century, when Romanesque architecture was giving way to Gothic. A late Gothic window rises above the rounded Romanesque doorway of the single-nave church.
The medieval paintings inside, dated between 1311 and 1400, are among Transylvania’s oldest. At first only consecration crosses were painted on the walls. Later, the entire interior was painted. The scenes, in shades of red paired with white, recall the techniques of Italian masters. The upper north wall emphasises Christ’s divinity. The Incarnation and the Virgin Mary appear on the north and south sides, and the south wall also depicts the Last Supper. More paintings were added to the choir in the late 14th century. Originally a Roman Catholic church of the Benedictine order, it has belonged to the Reformed Church since the 18th century. The frescoes were probably whitewashed at that time. Flóris Rómer rediscovered them and István Möller uncovered them in 1908.
The church received little maintenance in the 20th century. At the time of the cited study, the wall paintings still awaited professional conservation. (István Schreiber, 2010, pp. 8–11)
Opposite stands the castle of the Kendeffy family, whose extensive holdings covered much of the Hațeg Basin and the Jiu Valley. The family earned its titles through sacrifices on military campaigns.
In a letter of 1447, Governor John Hunyadi listed the campaigns in which the Kendeffys had distinguished themselves and granted them Sântămăria-Orlea and other estates. In 1462, at Baia de Criș, King Matthias Corvinus recognised their military service and granted them the Várallja estate.
In 1493 King Vladislaus II granted Mihály Kendeffy of Râu de Mori the arable lands, hay meadows and pastures along the Jiu known as Pterela, Malee, Ratond, Mwrylowar and Nyak-mezew.
Árpád Kendeffy built the Neo-Gothic castle at Sântămăria-Orlea in the 1870s and surrounded it with an English landscape park. (Ferencz Sólyom-Fekete, 1888, pp. 75–94)',
     'Admission is 10 lei per person.',
     'Worth a stop if time allows on the tour.'),
    ('abd59608-8785-5474-a43c-edd686d9065d',
     'ro',
     'Biserica de piatră din Densuș',
     'Una dintre cele mai neobișnuite biserici istorice din Transilvania, cu elemente de origine romană.',
     'În scrisorile familiei Kendeffy, satul apare sub numele Domsos, Demses și Damsus. În secolul al XVII-lea, printre proprietarii din Densuș figurează familia Lukács de Demptes, înrudită cu familiile Zeyk, Kenderesi, Mara, Macsesdi, Csongrád, Naláczi și cu baronii Kemény.
Data construirii bisericii rămâne incertă. Inscripțiile și reliefurile romane încorporate în ziduri i-au făcut pe unii istorici de artă să îi plaseze originile în epoca romană. Edificiul are plan central, de inspirație bizantină, dar prezintă și trăsături romanice. Turnul central sugerează o datare în secolul al XIII-lea. Istoricul Gábor Téglás considera că frescele subliniază caracterul catolic al bisericii. Partea cea mai neobișnuită și totodată cea mai veche este spațiul central pătrat, în care patru stâlpi susțin turnul. În secolul al XIX-lea s-au adăugat contraforturi din coloane romane. Probabil atunci au fost așezați și leii romani de piatră pe acoperișul absidei.
Cea mai veche pictură, lângă intrare, îi înfățișează pe Sfântul Nicolae și pe Maica Domnului cu Pruncul, sugerând că biserica le-a fost închinată. Pe stâlpi apar Sfânta Marina, Sfânta Treime și Sfântul Bartolomeu. Sus pe peretele estic se văd Buna Vestire și sfinți militari. În jurul altarului apar Maica Domnului pe tron cu Pruncul, Împărtășirea Apostolilor, profeți, arhierei și Isus. O inscripție îl numește pe meșterul principal, Ștefan. Frescele ilustrează tradiția picturii murale medievale transilvănene.
Printre familiile de seamă ale ținutului se numărau cei din familia Muzsina de Densuș și Răchitova. După dispariția familiei, comunitatea s-a împărțit confesional și a apărut o nobilime calvină. Parohia era folosită cu rândul. În 1701 slujeau la Densuș doi preoți, unul greco-catolic și unul calvin. În 1902, Gábor Téglás consemna o anecdotă: „Întorceau icoanele cu fața la perete. După un ceas venea popa și le întorcea pe toate la loc…”
Biserica a fost restaurată în mai multe etape în secolul XX. (István Schreiber, 2010, pp. 22–26)',
     'Intrare liberă.',
     'Merită o oprire dacă vă mai rămâne timp pe traseu.'),
    ('abd59608-8785-5474-a43c-edd686d9065d',
     'en',
     'Densuș Stone Church',
     'One of Transylvania’s most unusual historic churches, with Roman stonework incorporated into its walls.',
     'Letters of the Kendeffy family record the village as Domsos, Demses and Damsus. In the 17th century the landowners included the Lukács de Demptes family, related to the Zeyk, Kenderesi, Mara, Macsesdi, Csongrád and Naláczi families and the Kemény barons.
The church’s date is uncertain. Roman inscriptions and reliefs in its walls led some art historians to trace its origins to Roman rule. It has a Byzantine-style central plan with Romanesque features, and its central tower suggests a 13th-century date. Historian Gábor Téglás saw the frescoes as evidence of the church’s Catholic character. Its most unusual and oldest feature is the square space in the middle, where four pillars support the tower. Buttresses made from Roman columns were added in the 19th century. The Roman stone lions were probably placed on the apse roof at the same time.
The oldest wall painting, at the entrance, shows Saint Nicholas and the Virgin Mary holding the Christ Child, suggesting the church was dedicated to them. The pillars depict Saint Marina, the Holy Trinity and Saint Bartholomew. High on the east wall are the Annunciation and warrior saints. Around the altar are the enthroned Virgin and Child, the Communion of the Apostles, prophets, bishops and Christ. An inscription names the principal painter, Master Ștefan. The frescoes exemplify the medieval Transylvanian tradition of wall painting.
The Muzsina family of Densuș and Răchitova was prominent in the area. After the family died out, the village became divided along religious lines and a Calvinist nobility emerged. The congregations took turns using the parish church. In 1701 a Greek Catholic priest and a Calvinist minister both served in Densuș. Gábor Téglás recorded an anecdote in 1902: “They turned the icons to face the wall. An hour later the priest came and turned them all back again…”
The church underwent several restorations in the 20th century. (István Schreiber, 2010, pp. 22–26)',
     'Free admission.',
     'Worth a stop if time allows on the tour.'),
    ('0548deb4-e82a-5c27-aa29-c393906bd11c',
     'ro',
     'Cetatea Devei',
     'Ruinele unei cetăți medievale care domină Valea Mureșului și a fost martora multor evenimente istorice.',
     '„Doisprezece zidari se sfătuiră
Cum să ridice sus cetatea Devei,
Cum s-o ridice pentru jumătate de măsură de argint,
Jumătate de măsură de argint și jumătate de aur.
La cetatea de pe înălțime lucrul începură.
Ce zideau până la amiază se surpa până seara,
Ce zideau până seara se surpa până-n zori.”
Fragment din balada soției zidarului Kelemen
Versiunea baladei din scaunul Odorheiului a contribuit la faima cetății. Poziția sa a făcut-o să joace un rol în numeroase lupte. Ridicată la 184 m deasupra împrejurimilor, cetatea se vede de departe, iar de pe deal se deschide priveliștea Văii Mureșului și a Depresiunii Devei. Descoperirile preistorice atestă importanța dealului încă din cele mai vechi timpuri. Dacii aveau aici un post de strajă. Romanii au ocupat apoi fortificația, pe sub care trecea drumul militar. Este posibil ca prima cetate regală a Transilvaniei să fi fost ridicată la Deva sub regii arpadieni Solomon și Ladislau cel Sfânt și să fi fost distrusă în timpul invaziei tătare. Primul document datează din 1269, din vremea regelui Béla al IV-lea, deși mai multe indicii sugerează că cetatea exista deja. Primul castelan cunoscut a fost magistrul László.
Sub regii din dinastiile următoare, cetatea și-a schimbat de mai multe ori stăpânul. În 1385 a intrat în patrimoniul fiscului și a servit drept reședință a voievozilor Transilvaniei. În 1440, regele Vladislav I a dăruit-o Huniazilor, care au păstrat-o până la moartea lui Ioan Corvin în 1504.
Următorul stăpân care s-a îngrijit de cetate a fost Ioan Zápolya. Domeniul a trecut la fiul său, Ioan Sigismund. Soția lui Ioan Zápolya, regina Isabella, a vizitat cetatea în mai multe rânduri. Cetatea și orașul au prosperat sub Huniazi și familia Zápolya, iar după dispariția acestora a început declinul orașului.
Oștile otomane care amenințau Transilvania au ajuns până la Deva. În 1550, János Török a atacat aici trupele care încercau să pătrundă în țară. Sebestyén Tinódi Lantos a cântat izbânda într-o cronică în versuri despre vitejia lui Török. Cetatea era atunci principalul punct de apărare al Transilvaniei împotriva otomanilor. În 1551 a trecut în slujba regelui Ferdinand, care a încercat timp îndelungat să-i alunge pe otomani din Transilvania. În 1557, sultanul Soliman a cucerit cetatea.
În 1571, Ștefan Báthory a devenit principe al Transilvaniei. În această perioadă, reformatorul Ferenc Dávid, întemeietorul și primul episcop al Bisericii Unitariene, a fost întemnițat și a murit în cetate.
Sub Gabriel Bethlen au înflorit atât Transilvania, cât și orașul Deva și cetatea sa. Principele a construit Magna Curia la poalele dealului și s-a îngrijit de fortificație. Aceasta a aparținut apoi principilor Gheorghe Rákóczi I și al II-lea și succesorilor lor.
Sub stăpânirea austriacă, generalul conte Stefan von Steinville a întărit cetatea. În timpul răscoalei țărănești conduse de Horea, Cloșca și Crișan în 1784, nobilii s-au refugiat între zidurile ei.
În 1817, împăratul Francisc I a dispus restaurarea cetății care începea să se ruineze.
În revoluția din 1848–1849, trupele imperiale au tras din cetate asupra honvezilor aflați în trecere. După retragerea imperialilor, honvezii au preluat zona.
La 13 august 1849, o explozie de cauză necunoscută a zguduit dealul și a pus capăt istoriei militare a cetății. (István Schreiber, 2005)',
     'Bilet 9 lei de persoană.',
     'Instalația de transport pe cablu nu funcționează momentan. Vizitatorii sunt transportați cu microbuzul până la prima poartă a cetății.'),
    ('0548deb4-e82a-5c27-aa29-c393906bd11c',
     'en',
     'Deva Fortress',
     'The ruins of a medieval fortress overlooking the Mureș Valley, the scene of many historic events.',
     '“Twelve masons gathered to take counsel
On how to build the lofty fortress of Deva.
They would raise it for half a measure of silver,
Half a measure of silver and half a measure of gold.
They set to work on the heights of Deva.
What they built by noon fell down by evening,
What they built by evening fell down by dawn.”
From the ballad of Kelemen the Mason’s Wife
The familiar version of the ballad from the Odorhei district helped make the fortress famous. Its strategic position drew it into many battles. Rising 184 metres above its surroundings, it can be seen from afar, and the hill commands views over the Mureș Valley and the Deva Basin. Prehistoric finds show that the hill was already important in early times. The Dacians maintained a lookout here. The Romans later occupied the fortification, and their military road passed below. Transylvania’s first royal castle may have stood here under the Árpád kings Solomon and Saint Ladislaus, before falling to the Mongol invasion. The earliest written evidence dates from 1269, in the reign of Béla IV, although several clues point to an earlier foundation. Its first known castellan was Master László.
Under later dynasties the fortress changed hands several times. From 1385 it belonged to the treasury and served as a seat of the voivodes of Transylvania. In 1440 King Vladislaus I granted it to the Hunyadi family, who held it until John Corvinus died in 1504.
John Zápolya was the next lord to take particular care of the fortress. The estate passed to his son John Sigismund, and John Zápolya’s wife, Queen Isabella, visited several times. Both castle and town flourished under the Hunyadi and Zápolya families. As the families disappeared, the town’s prosperity began to fade.
Ottoman armies threatening Transylvania reached Deva itself. In 1550 János Török attacked an army attempting to enter the country. Sebestyén Tinódi Lantos celebrated the successful raid in his verse chronicle on Török’s valour. Deva was then Transylvania’s principal stronghold against the Ottomans. In 1551 it entered the service of King Ferdinand, who long sought to drive the Ottomans from Transylvania. Sultan Suleiman took the fortress in 1557.
Stephen Báthory became prince of Transylvania in 1571. During this period the religious reformer Ferenc Dávid, founder and first bishop of the Unitarian Church, was imprisoned in the fortress and died in its dungeon.
Under Gabriel Bethlen the town and fortress prospered along with the rest of Transylvania. He built the Magna Curia at the foot of the hill and tended to the fortress itself. George Rákóczi I and II also held it, followed by later princes of Transylvania.
Under Austrian rule, General Count Stefan von Steinville strengthened the defences. Nobles took refuge here during the Romanian peasant uprising led by Horea, Cloșca and Crișan in 1784.
In 1817 Emperor Francis I ordered the restoration of the deteriorating fortress.
During the revolution of 1848–49, imperial troops fired from the fortress on passing Hungarian soldiers. After the imperial withdrawal, the Hungarian forces took possession of the area.
On 13 August 1849 an explosion of unknown cause shook the hill, bringing the fortress’s military history to an end. (István Schreiber, 2005)',
     'Tickets are 9 lei per person.',
     'The lift is currently out of service. A minibus takes visitors to the first gate of the fortress.'),
    ('a07eb1fb-5508-53da-a317-18e2d2b09108',
     'ro',
     'Geoagiu-Băi',
     'Stațiune cu patru izvoare terapeutice folosite încă din vremea romanilor și locul unde se află cascada Clocota.',
     'În apropiere de Geoagiu ies la suprafață patru izvoare. Bazinul antic din centrul stațiunii arată că romanii foloseau deja apele terapeutice. Bazinul nu mai conține apă caldă, deoarece astăzi se află mai sus decât izvorul. Apa își sapă continuu drum în munte, iar locul de ieșire coboară periodic. Temperatura apei se menține în jurul valorii de 31 °C. Pe alocuri, apele au lăsat depuneri de tuf calcaros. Aproape de centrul stațiunii, apele izvoarelor coboară o pantă abruptă și formează o cascadă, la baza căreia se văd aceste depuneri.
Stațiunea era îndrăgită încă din Evul Mediu. Mihail Apafi și Gabriel Bethlen obișnuiau să vină aici pentru odihnă. (Vilmos Hankó, 1884)',
     'Băile romane și cascada Clocota se pot vizita gratuit.',
     'Băile romane: https://maps.app.goo.gl/2fj1HtrgNfQpdVt96. Cascada Clocota: https://maps.app.goo.gl/61UupBL7wxYkLjm1A.'),
    ('a07eb1fb-5508-53da-a317-18e2d2b09108',
     'en',
     'Geoagiu-Băi',
     'A spa with four medicinal springs used since Roman times and the nearby Clocota Waterfall.',
     'Four springs emerge near Geoagiu. The ancient pool in the centre of the resort shows that the Romans already used the medicinal waters. It no longer holds warm water because it now lies above the spring. The water keeps cutting into the mountain, and its outlet periodically moves lower. Its temperature stays around 31 °C. In places the outflow has deposited limestone tufa. Near the centre of the resort the spring water tumbles down a steeper slope, forming a waterfall with distinctive tufa deposits at its base.
The spa was already popular in the Middle Ages and was a favourite retreat of Michael Apafi and Gabriel Bethlen. (Vilmos Hankó, 1884)',
     'Admission to the Roman baths and Clocota Waterfall is free.',
     'Roman baths: https://maps.app.goo.gl/2fj1HtrgNfQpdVt96. Clocota Waterfall: https://maps.app.goo.gl/61UupBL7wxYkLjm1A.'),
    ('b75d86ed-062e-5c4f-ad21-4907bf689da0',
     'ro',
     'Alba Iulia',
     'Fostă reședință a principilor Transilvaniei, cu o cetate de tip Vauban și o catedrală medievală.',
     'Orașul era locuit încă din epoca romană, când se numea Apulum. În 1007, voievodul Transilvaniei își avea deja aici reședința. Cetatea medievală a fost construită folosind ruinele castrului. Gabriel Bethlen i-a întărit zidurile și a amenajat un șanț cu apă și două bastioane de tip italian. Actuala cetate de tip Vauban a fost proiectată de arhitectul militar imperial Giovanni Morando Visconti. Construită între 1714 și 1738 în formă de stea cu șapte colțuri, este cea mai mare fortificație de acest tip din Transilvania. Pe bastioane se văd stemele lui Steinville, a lui Eugeniu de Savoia și a Habsburgilor. Deschiderile largi ale porților sugerează o cetate gândită să reziste artileriei de asediu. Porțile sunt bogat împodobite cu sculpturi ale meșterului Johannes König. Se remarcă Poarta a III-a, aflată pe linia curtinei de est. Deasupra celor trei deschideri se înalță statuia ecvestră a lui Carol al III-lea. Reliefurile înfățișează victoriile principelui Eugeniu de Savoia împotriva otomanilor.
Istoria catedralei este strâns legată de cea a episcopiei. Cea mai veche biserică este datată în secolul al XI-lea, în timpul regelui Ladislau cel Sfânt. În secolele XII–XIII, catedrala a fost reconstruită cu trei nave și două turnuri vestice. După invazia tătară din 1241, sanctuarul a fost prelungit, iar ferestrele au primit traforuri gotice. În 1277, sașii au atacat episcopia. Distrugerile au fost atât de mari încât documentele le mai aminteau în secolul al XV-lea. Tot în acel secol, Ioan de Hunedoara a finanțat lucrările. În 1512, János Lázói (Lászai) a transformat intrarea sudică într-o capelă, o creație aparte a Renașterii timpurii. La est de această intrare, Ferenc Várday a construit o altă capelă. În 1542, când otomanii amenințau Buda, regina Isabella s-a refugiat în Transilvania și s-a stabilit la Alba Iulia. O parte din capela episcopală a fost amenajată ca reședință pentru ea. Sub Ioan Sigismund, catedrala a trecut la protestanți, iar catolicii au redobândit-o în 1715. Printre elementele baroce se numără statuile celor patru sfinți de pe frontonul intrării, sacristia, stranele canonicilor și altarul principal. Înmormântările succesive în interior au lăsat aici unele dintre cele mai valoroase monumente funerare ale Transilvaniei, de la pietrele episcopale din secolul al XIV-lea și mormintele Huniazilor la sarcofagele lui Ioan Sigismund și al reginei Isabella. Catedrala se numără printre cele mai prețioase monumente ale Transilvaniei. (Attila Weisz, 2007, pp. 82–84, 174–176, 205–208)',
     'Intrarea în catedralele catolică și ortodoxă din cetatea habsburgică este liberă.',
     NULL),
    ('b75d86ed-062e-5c4f-ad21-4907bf689da0',
     'en',
     'Alba Iulia',
     'A former seat of the princes of Transylvania, with a Vauban-style citadel and a medieval cathedral.',
     'The city was already inhabited in Roman times, when it was called Apulum. By 1007 the voivode of Transylvania had his seat here. The medieval fortress incorporated remains of the Roman fort. Gabriel Bethlen strengthened its walls and added a moat and two Italian-style bastions. The imperial military architect Giovanni Morando Visconti designed the present Vauban-style citadel. Built between 1714 and 1738 in the shape of a seven-pointed star, it is the largest fortification of its kind in Transylvania. The bastions bear the arms of Steinville, Prince Eugene of Savoy and the Habsburgs. The broad gateways suggest a fortress designed primarily to withstand siege artillery. Master sculptor Johannes König richly decorated the gates. The Third Gate, set into the eastern curtain wall, is particularly striking. An equestrian statue of Charles III crowns its three openings, and reliefs depict Prince Eugene’s victories over the Ottomans.
The history of the cathedral is closely tied to that of the bishopric. The earliest church is dated to the 11th century, in the reign of Saint Ladislaus. In the 12th and 13th centuries the cathedral was rebuilt with a nave, two aisles and two western towers. After the Mongol invasion of 1241 the sanctuary was extended and Gothic tracery added to its windows. In 1277 the Saxons attacked the bishopric, causing destruction still recalled in 15th-century documents. John Hunyadi funded work in the 15th century. In 1512 János Lázói (Lászai) turned the south entrance into a chapel, a distinctive work of the early Renaissance. Ferenc Várday built another chapel east of this entrance. When the Ottomans threatened Buda in 1542, Queen Isabella fled to Transylvania and settled in Alba Iulia. Part of the episcopal chapel was fitted out as her residence. Under John Sigismund the cathedral passed to the Protestants. The Catholics regained it in 1715. Baroque features include the statues of four saints on the entrance pediment, the sacristy, the canons’ stalls and the high altar. Centuries of burials inside the cathedral have left some of Transylvania’s finest funerary monuments, including 14th-century bishops’ gravestones, the Hunyadi family tombs and the sarcophagi of John Sigismund and Queen Isabella. The cathedral ranks among Transylvania’s most treasured monuments. (Attila Weisz, 2007, pp. 82–84, 174–176, 205–208)',
     'Admission to the Catholic and Orthodox cathedrals inside the Habsburg citadel is free.',
     NULL),
    ('28c2ed0e-588f-514c-ab1d-98a2c4ba5d03',
     'ro',
     'Muzeul sătesc din Cristur',
     'Muzeu sătesc dedicat tradițiilor locale și obiectelor păstrate de secuii bucovineni.',
     'Muzeul sătesc din Cristur păstrează mărturii ale vieții de zi cu zi a secuilor bucovineni. Membrii asociației locale de păstrare a tradițiilor au alcătuit colecția din obiecte de uz casnic aduse din Bucovina și din piese păstrate în zonă.',
     'Intrare liberă.',
     NULL),
    ('28c2ed0e-588f-514c-ab1d-98a2c4ba5d03',
     'en',
     'Cristur Village Museum',
     'A village museum displaying Bukovina Székely artefacts and the traditions of the local community.',
     'Cristur Village Museum preserves objects from the daily lives of the Bukovina Székely community. Members of the local heritage association assembled the collection from household items brought from Bukovina and others preserved in the surrounding area.',
     'Free admission.',
     NULL)
) AS t(id, language_code, name, short_description, detailed_description, admission_information, practical_information)
JOIN attraction p ON p.id = CAST(t.id AS UUID)
ON CONFLICT (attraction_id, language_code) DO NOTHING;

CREATE TABLE star_tour_tag_translation (
    tag VARCHAR(80) NOT NULL,
    language_code VARCHAR(2) NOT NULL CHECK (language_code IN ('hu', 'ro', 'en')),
    label VARCHAR(80) NOT NULL,
    PRIMARY KEY (tag, language_code)
);

INSERT INTO star_tour_tag_translation (tag, language_code, label) VALUES
    ('egynapos', 'ro', 'de o zi'),
    ('egynapos', 'en', 'day trip'),
    ('örökség', 'ro', 'patrimoniu'),
    ('örökség', 'en', 'heritage'),
    ('természet', 'ro', 'natură'),
    ('természet', 'en', 'nature'),
    ('városnézés', 'ro', 'tur de oraș'),
    ('városnézés', 'en', 'sightseeing');
