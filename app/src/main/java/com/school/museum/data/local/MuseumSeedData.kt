package com.school.museum.data.local

/**
 * Curated, offline RAG corpus for the ten museums exposed by the app.
 * The recognition prompt requests catalogue English titles; aliases in tags cover common variants.
 */
object MuseumSeedData {
    const val REVISION = 4

    val topMuseums = listOf(
        MuseumEntity(1, 1, "Louvre Museum", "France", "Paris", "The Louvre is the world's most visited museum and a cornerstone of Western art history.", "Mona Lisa; Venus de Milo; Winged Victory of Samothrace", "Best visited early morning; reserve timed tickets; Denon Wing is usually busiest.", "Start at Denon for iconic masterpieces, continue to Sully for antiquities, finish at Richelieu for decorative arts.", "renaissance,sculpture,antiquities,paris"),
        MuseumEntity(2, 2, "The British Museum", "United Kingdom", "London", "The British Museum presents a global history of human culture through archaeological treasures.", "Rosetta Stone; Parthenon Sculptures; Egyptian mummies", "Free entry; popular galleries become crowded after noon.", "Begin with Egypt, move through Greece and Rome, then explore Asia collections.", "archaeology,history,egypt,greece,london"),
        MuseumEntity(3, 3, "Metropolitan Museum of Art", "United States", "New York", "The Met spans 5,000 years of art from every part of the world.", "Temple of Dendur; Washington Crossing the Delaware; Arms and Armor", "Large campus; choose 2-3 departments per visit.", "Open with the Great Hall, continue to Egyptian Art, then European Paintings.", "american,european,egyptian,newyork"),
        MuseumEntity(4, 4, "Vatican Museums", "Vatican City", "Vatican City", "The Vatican Museums combine papal collections, classical sculpture, and Renaissance masterpieces.", "Sistine Chapel; Raphael Rooms; Laocoön", "Dress modestly; evening slots are calmer.", "Move through Pio-Clementino, Raphael Rooms, and end at the Sistine Chapel.", "renaissance,chapel,sculpture,vatican"),
        MuseumEntity(5, 5, "Museo del Prado", "Spain", "Madrid", "The Prado is renowned for Spanish masters and major European paintings.", "Las Meninas; The Third of May 1808; The Garden of Earthly Delights", "Closed some holidays; morning light is ideal.", "Follow a Spanish masters route from Velázquez to Goya, then visit Bosch.", "spanish,painting,madrid,goya"),
        MuseumEntity(6, 6, "State Hermitage Museum", "Russia", "Saint Petersburg", "The Hermitage houses imperial collections across palaces and galleries.", "Peacock Clock; Rembrandt works; Winter Palace rooms", "Allow a full day; navigation can be complex.", "Start with the State Rooms, then move to Dutch and Italian masters.", "imperial,painting,stpetersburg,palace"),
        MuseumEntity(7, 7, "National Museum of China", "China", "Beijing", "The National Museum of China traces Chinese civilization from ancient bronzes to modern history.", "Houmuwu Ding; Four Sheep Square Zun; ancient bronzes", "ID may be required for entry; arrive before mid-day.", "Begin with Ancient China, then move to thematic civilization galleries.", "china,bronze,history,beijing"),
        MuseumEntity(8, 8, "National Palace Museum", "Taiwan", "Taipei", "The National Palace Museum preserves major treasures from imperial Chinese collections.", "Jadeite Cabbage; Meat-shaped Stone; Song dynasty painting", "Highlights rotate frequently; check display notices.", "See signature jade works first, then calligraphy and painting halls.", "chinese,imperial,jade,taipei"),
        MuseumEntity(9, 9, "Uffizi Gallery", "Italy", "Florence", "The Uffizi is a definitive museum of the Italian Renaissance.", "Birth of Venus; Primavera; Annunciation", "Timed reservations recommended; upper corridor can bottleneck.", "Follow the chronological Renaissance route from Giotto to Botticelli.", "renaissance,florence,botticelli,italy"),
        MuseumEntity(10, 10, "Rijksmuseum", "Netherlands", "Amsterdam", "The Rijksmuseum presents Dutch Golden Age painting, design, and national history.", "The Night Watch; The Milkmaid; The Jewish Bride", "Night Watch Gallery is busiest in afternoon.", "Start at the Gallery of Honour, then move to decorative arts and Asian Pavilion.", "dutch,amsterdam,painting,design")
    )

    private val coreArtworks = listOf(
        seed(1, "Mona Lisa", "Leonardo da Vinci", "c. 1503-1519", "High Renaissance portrait", "Oil on poplar portrait of Lisa Gherardini, known for its sfumato modelling and enigmatic expression.", "mona lisa,la gioconda,la joconde,portrait of lisa gherardini,lisa gherardini,leonardo"),
        seed(1, "Venus de Milo", "Alexandros of Antioch", "c. 150-125 BC", "Hellenistic marble sculpture", "Ancient Greek marble statue traditionally identified with Aphrodite and found on Melos.", "venus de milo,aphrodite of milos,venus,milos,greek sculpture"),
        seed(1, "Winged Victory of Samothrace", "Unknown", "c. 190 BC", "Hellenistic marble sculpture", "Monumental winged figure of Nike made for the sanctuary of Samothrace.", "winged victory of samothrace,nike of samothrace,victory of samothrace,nike,greek sculpture"),
        seed(1, "Liberty Leading the People", "Eugene Delacroix", "1830", "French Romantic painting", "Delacroix's allegory of Liberty leading armed Parisians during the July Revolution.", "liberty leading the people,july 28 liberty leading the people,delacroix,july revolution"),

        seed(2, "Rosetta Stone", "Ptolemaic Egyptian scribes", "196 BC", "Inscribed granodiorite stela", "A decree written in hieroglyphic, Demotic and Ancient Greek, crucial to deciphering Egyptian hieroglyphs.", "rosetta stone,rosetta,ptolemy v,egyptian hieroglyphs,demotic"),
        seed(2, "Parthenon Sculptures", "Ancient Greek sculptors", "447-432 BC", "Marble architectural sculpture", "Marble frieze, metopes and pediment figures made for the Parthenon in Athens.", "parthenon sculptures,elgin marbles,parthenon marbles,athens,acropolis"),
        seed(2, "Hoa Hakananai'a", "Rapa Nui artists", "c. AD 1000-1200", "Basalt moai sculpture", "A basalt moai from Orongo on Rapa Nui with birdman-cult carvings on its back.", "hoa hakananaia,moai,easter island,rapa nui,birdman"),
        seed(2, "Lewis Chessmen", "Norwegian or Icelandic makers", "c. AD 1150-1200", "Walrus ivory chess pieces", "Medieval chess pieces discovered on the Isle of Lewis, many carved in walrus ivory.", "lewis chessmen,lewis chess pieces,walrus ivory,chessmen,isle of lewis"),

        seed(3, "Temple of Dendur", "Roman Egyptian builders", "c. 15 BC", "Sandstone temple architecture", "A sandstone temple from Nubia, dismantled during the Aswan High Dam project and reconstructed at The Met.", "temple of dendur,dendur,nubia,egyptian temple,aswan"),
        seed(3, "Washington Crossing the Delaware", "Emanuel Leutze", "1851", "American history painting", "Large-scale painting of George Washington's crossing during the American Revolution.", "washington crossing the delaware,emanuel leutze,washington,american revolution"),
        seed(3, "Madame X", "John Singer Sargent", "1883-1884", "Portrait painting", "Portrait of Virginie Amelie Avegno Gautreau, notable for its dramatic black dress and pale profile.", "madame x,virginie amelie avegno gautreau,john singer sargent,sargent"),
        seed(3, "The Unicorn Rests in a Garden", "French cartoon makers and South Netherlandish weavers", "c. 1495-1505", "Tapestry", "The final panel of the Unicorn Tapestries, showing the unicorn enclosed within a small garden.", "the unicorn rests in a garden,unicorn tapestries,unicorn,cloisters,tapestry"),

        seed(4, "Sistine Chapel Ceiling", "Michelangelo", "1508-1512", "High Renaissance fresco cycle", "The Sistine Chapel vault's fresco cycle combines Genesis scenes, prophets and sibyls.", "sistine chapel ceiling,sistine ceiling,michelangelo,fresco,vault"),
        seed(4, "The Creation of Adam", "Michelangelo", "c. 1511-1512", "High Renaissance fresco", "Central Sistine Chapel scene in which God's and Adam's near-touching hands convey the gift of life.", "creation of adam,creation of man,creazione di adamo,michelangelo,sistine chapel"),
        seed(4, "The School of Athens", "Raphael", "1509-1511", "High Renaissance fresco", "Raphael fresco in the Stanza della Segnatura, gathering ancient philosophers in an ideal Renaissance architecture.", "school of athens,scuola di atene,raphael,raphael rooms,stanza della segnatura"),
        seed(4, "Laocoon and His Sons", "Agesander, Athenodoros and Polydorus of Rhodes", "1st century AD", "Marble sculpture group", "Ancient marble group of Laocoon and his sons attacked by serpents, rediscovered in Rome in 1506.", "laocoon and his sons,laocoon group,laocoon,vatcan sculpture,serpents"),

        seed(5, "Las Meninas", "Diego Velazquez", "1656", "Spanish Baroque painting", "Court scene that includes the Infanta Margarita, attendants, a mirror and Velazquez himself.", "las meninas,maids of honour,diego velazquez,velazquez,infanta margarita"),
        seed(5, "The Third of May 1808", "Francisco de Goya", "1814", "Spanish Romantic history painting", "Goya's painting of the execution of Spanish civilians after the uprising against Napoleonic occupation.", "the third of may 1808,third of may,el tres de mayo,goya,execution"),
        seed(5, "The Garden of Earthly Delights", "Hieronymus Bosch", "c. 1490-1500", "Northern Renaissance triptych", "Triptych moving from Eden through an imaginative earthly garden to a dark vision of Hell.", "garden of earthly delights,el jardin de las delicias,hieronymus bosch,bosch,triptych"),
        seed(5, "The Naked Maja", "Francisco de Goya", "c. 1797-1800", "Spanish portrait painting", "Reclining nude painted by Goya and paired historically with The Clothed Maja.", "the naked maja,la maja desnuda,goya,maja desnuda"),

        seed(6, "The Return of the Prodigal Son", "Rembrandt van Rijn", "c. 1668-1669", "Dutch Baroque painting", "Late Rembrandt painting of the biblical son's return and his father's embrace.", "return of the prodigal son,rembrandt,prodigal son,parable"),
        seed(6, "Peacock Clock", "James Cox", "late 18th century", "Automaton clock", "Gilded automaton clock featuring peacock, owl and rooster mechanisms.", "peacock clock,james cox,automaton,hermitage clock"),
        seed(6, "Danae", "Rembrandt van Rijn", "1636-1643", "Dutch Baroque painting", "Rembrandt's interpretation of Danae receiving Zeus, noted for its glowing light and altered composition.", "danae,rembrandt,zeus,greek mythology"),
        seed(6, "Madonna Litta", "Leonardo da Vinci", "c. 1490", "Renaissance painting", "Madonna and Child painting traditionally attributed to Leonardo and associated with the Litta collection.", "madonna litta,leonardo da vinci,madonna and child,litta"),

        seed(7, "Houmuwu Ding", "Shang dynasty bronze casters", "c. 13th century BC", "Bronze ritual ding", "Massive Shang ritual vessel, formerly called Simuwu Ding, with an inscription naming Houmuwu.", "houmuwu ding,simuwu ding,si mu wu ding,bronze ding,shang dynasty"),
        seed(7, "Four Sheep Square Zun", "Shang dynasty bronze casters", "c. 13th-11th century BC", "Bronze ritual wine vessel", "Square bronze zun whose four corners form sculpted ram heads and bodies.", "four sheep square zun,four ram square zun,siyang fangzun,bronze zun,shang dynasty"),
        seed(7, "Human Face Fish Pattern Painted Pottery Basin", "Yangshao culture makers", "c. 5000-4000 BC", "Painted pottery", "Neolithic painted basin with symmetrical human-face-and-fish motifs.", "human face fish pattern painted pottery basin,renmian yuwen,banpo,yangshao,painted pottery"),
        seed(7, "Eagle-shaped Pottery Ding", "Yangshao culture makers", "c. 5000-3000 BC", "Painted pottery vessel", "Neolithic pottery ding shaped as a standing eagle, combining vessel form with animal imagery.", "eagle shaped pottery ding,yingxing taoding,eagle pottery,yangshao"),

        seed(8, "Jadeite Cabbage", "Qing dynasty court artisans", "19th century", "Jade carving", "Carved jadeite that uses the stone's green and white colors to resemble cabbage leaves and insects.", "jadeite cabbage,tsui pei pai tsai,cabbage jade,qing jade"),
        seed(8, "Meat-shaped Stone", "Qing dynasty court artisans", "19th century", "Jasper carving", "Small carved jasper made to resemble braised pork belly through layered natural colors and surface treatment.", "meat shaped stone,rouxing shi,pork belly stone,jasper carving"),
        seed(8, "Along the River During the Qingming Festival", "Zhang Zeduan", "Northern Song dynasty", "Handscroll painting", "Handscroll depicting urban and riverside life around Bianjing during the Qingming festival.", "along the river during the qingming festival,qingming shanghe tu,zhang zeduan,along the river"),
        seed(8, "Travelers among Mountains and Streams", "Fan Kuan", "Northern Song dynasty", "Monumental landscape painting", "Monumental ink landscape in which tiny travelers move beneath a vast mountain mass.", "travelers among mountains and streams,fan kuan,xi shan xing lu,landscape painting"),

        seed(9, "The Birth of Venus", "Sandro Botticelli", "c. 1485", "Italian Renaissance painting", "Tempera on canvas showing Venus arriving on Cyprus on a shell, blown by winds.", "the birth of venus,birth of venus,nascita di venere,botticelli,venus"),
        seed(9, "Primavera", "Sandro Botticelli", "c. 1480", "Italian Renaissance painting", "Mythological spring scene with Venus, Cupid, the Three Graces, Mercury, Zephyrus, Chloris and Flora.", "primavera,spring,allegory of spring,botticelli,la primavera"),
        seed(9, "Medusa", "Caravaggio", "c. 1597", "Baroque shield painting", "Painted ceremonial shield depicting Medusa's severed head with a confrontational gaze.", "medusa,caravaggio,medusa shield,testa di medusa"),
        seed(9, "Annunciation", "Leonardo da Vinci", "c. 1472-1475", "Italian Renaissance painting", "Early Leonardo painting of Gabriel greeting Mary in an enclosed garden before a Renaissance palace.", "annunciation,annunciazione,leonardo da vinci,gabriel,mary"),

        seed(10, "The Night Watch", "Rembrandt van Rijn", "1642", "Dutch Golden Age group portrait", "Militia company portrait staged with movement, dramatic light and civic ceremony.", "the night watch,night watch,militia company of district ii,rembrandt,frans banninck cocq"),
        seed(10, "The Milkmaid", "Johannes Vermeer", "c. 1658-1659", "Dutch Golden Age genre painting", "Interior scene of a maid carefully pouring milk, admired for its light and ordinary detail.", "the milkmaid,milkmaid,vermeer,de melkmeid"),
        seed(10, "The Jewish Bride", "Rembrandt van Rijn", "c. 1665-1669", "Dutch Golden Age double portrait", "Intimate double portrait commonly known as The Jewish Bride, also titled Isaac and Rebecca.", "the jewish bride,isaac and rebecca,rembrandt,jewish bride"),
        seed(10, "The Little Street", "Johannes Vermeer", "c. 1658", "Dutch Golden Age townscape", "Quiet Delft street scene centred on a brick house and everyday domestic activity.", "the little street,het straatje,vermeer,delft street")
    )

    private val curatedArtworks: List<CuratedArtwork>
        get() = coreArtworks + additionalArtworks

    val sampleArtworks: List<ArtworkEntity>
        get() = curatedArtworks.map { seed ->
            ArtworkEntity(
                museumId = seed.museumId,
                name = seed.name,
                artist = seed.artist,
                era = seed.era,
                style = seed.style,
                description = seed.description,
                tags = ArtworkAliasCatalog.mergeWith(seed.tags, seed.name)
            )
        }

    val knowledgeChunks: List<KnowledgeChunkEntity>
        get() = curatedArtworks.flatMap { seed ->
            listOf(
                KnowledgeChunkEntity(
                    museumId = seed.museumId,
                    artworkName = seed.name,
                    theme = "Catalogue Identity",
                    content = "${seed.name} is a ${seed.era} ${seed.style} associated with ${seed.artist}. ${seed.description}",
                    tags = ArtworkAliasCatalog.mergeWith(seed.tags, seed.name)
                ),
                KnowledgeChunkEntity(
                    museumId = seed.museumId,
                    artworkName = seed.name,
                    theme = "Museum Guide",
                    content = seed.guideContext,
                    tags = ArtworkAliasCatalog.mergeWith(seed.tags, seed.name)
                )
            )
        }

    /** Sixteen additional catalogue records per museum for broader photo-recognition coverage. */
    private val additionalArtworks = listOf(
        // Louvre Museum
        seed(1, "The Coronation of Napoleon", "Jacques-Louis David", "1805-1807", "Neoclassical history painting", "Monumental painting of Napoleon crowning Josephine at Notre-Dame in 1804.", "coronation of napoleon,napoleon crowning josephine,jacques louis david"),
        seed(1, "The Raft of the Medusa", "Theodore Gericault", "1818-1819", "French Romantic painting", "Large canvas inspired by the survivors of the Medusa shipwreck.", "raft of the medusa,le radeau de la meduse,gericault,shipwreck"),
        seed(1, "The Oath of the Horatii", "Jacques-Louis David", "1784", "Neoclassical history painting", "Roman history scene in which three brothers swear allegiance before their father.", "oath of the horatii,serment des horaces,jacques louis david,roman history"),
        seed(1, "The Lacemaker", "Johannes Vermeer", "c. 1669-1670", "Dutch Golden Age genre painting", "Small painting of a woman concentrating on lacework.", "lacemaker,la dentelliere,vermeer,lacemaking"),
        seed(1, "The Seated Scribe", "Ancient Egyptian artist", "c. 2600-2350 BC", "Painted limestone sculpture", "Old Kingdom sculpture of a seated official holding an unrolled papyrus.", "seated scribe,egyptian scribe,old kingdom,papyrus"),
        seed(1, "Code of Hammurabi", "Babylonian scribes", "c. 1754 BC", "Basalt law stele", "Stele inscribed with Babylonian laws and a relief of Hammurabi before the sun god Shamash.", "code of hammurabi,hammurabi stele,babylonian law,shamash"),
        seed(1, "Great Sphinx of Tanis", "Ancient Egyptian sculptors", "c. 2600-1900 BC", "Granite sphinx", "Large Egyptian sphinx reused and reinscribed by later rulers.", "great sphinx of tanis,tanis sphinx,egyptian sphinx"),
        seed(1, "Dying Slave", "Michelangelo", "c. 1513-1516", "Marble sculpture", "Marble figure made for the unfinished tomb of Pope Julius II.", "dying slave,michelangelo,slave sculpture,julius ii tomb"),
        seed(1, "Psyche Revived by Cupid's Kiss", "Antonio Canova", "1787-1793", "Neoclassical marble sculpture", "Marble group depicting Cupid awakening Psyche from the classical myth.", "psyche revived by cupid's kiss,cupid and psyche,canova"),
        seed(1, "The Wedding at Cana", "Paolo Veronese", "1562-1563", "Venetian Renaissance painting", "Huge banquet scene illustrating Christ's miracle of turning water into wine.", "wedding at cana,veronese,cana wedding,christ miracle"),
        seed(1, "Gabrielle d'Estrees and One of Her Sisters", "School of Fontainebleau", "c. 1594", "French Mannerist painting", "Double portrait known for its enigmatic gesture and courtly symbolism.", "gabrielle destrees,school of fontainebleau,french mannerism"),
        seed(1, "The Turkish Bath", "Jean-Auguste-Dominique Ingres", "1862", "Orientalist painting", "Circular composition of bathers painted by Ingres late in his career.", "turkish bath,le bain turc,ingres,orientalism"),
        seed(1, "The Marly Horses", "Guillaume Coustou", "1739-1745", "Marble sculpture group", "Pair of monumental rearing horse groups made for the royal estate at Marly.", "marly horses,chevaux de marly,guillaume coustou"),
        seed(1, "The Cheat with the Ace of Diamonds", "Georges de La Tour", "c. 1635", "French Baroque painting", "Candlelit card-game scene built around deception and exchanged glances.", "cheat with ace of diamonds,georges de la tour,card game"),
        seed(1, "Saint Mary Magdalene", "Donatello", "c. 1453-1455", "Polychrome wood sculpture", "Expressive wooden penitent figure carved by Donatello.", "saint mary magdalene,donatello,penitent magdalene"),
        seed(1, "Lamassu from Khorsabad", "Assyrian sculptors", "c. 713-706 BC", "Gypsum palace guardian", "Human-headed winged bull guardian from the palace of Sargon II.", "lamassu,khorsabad,sargon ii,assyrian winged bull"),

        // The British Museum
        seed(2, "The Standard of Ur", "Sumerian artists", "c. 2600-2400 BC", "Inlaid wooden box", "Object with mosaic panels traditionally called War and Peace, excavated at Ur.", "standard of ur,ur,war and peace panel,sumerian"),
        seed(2, "Cyrus Cylinder", "Achaemenid Babylonian scribes", "539-538 BC", "Clay foundation cylinder", "Akkadian inscription recording Cyrus II's capture of Babylon and restoration policy.", "cyrus cylinder,cyrus the great,babylon,achaemenid"),
        seed(2, "Portland Vase", "Roman glassmakers", "late 1st century BC", "Cameo glass vase", "Dark blue and white cameo-glass Roman vase with mythological reliefs.", "portland vase,roman cameo glass,roman glass"),
        seed(2, "Sutton Hoo Helmet", "Anglo-Saxon armourers", "early 7th century", "Iron helmet", "Decorated helmet from the Sutton Hoo ship burial in East Anglia.", "sutton hoo helmet,anglo saxon helmet,ship burial"),
        seed(2, "The Younger Memnon", "Ancient Egyptian sculptors", "c. 1279-1213 BC", "Granite statue fragment", "Colossal head and torso fragment of Ramesses II from the Ramesseum.", "younger memnon,ramesses ii,ramesseum,ozymandias"),
        seed(2, "Assyrian Lion Hunt Reliefs", "Assyrian palace sculptors", "c. 645-635 BC", "Gypsum relief panels", "Palace reliefs from Nineveh showing the royal lion hunt of Ashurbanipal.", "assyrian lion hunt reliefs,ashurbanipal,nineveh,lion hunt"),
        seed(2, "Benin Bronzes", "Edo court artists", "16th-19th centuries", "Brass and bronze court art", "Court plaques and sculptures from the Kingdom of Benin.", "benin bronzes,benin plaques,edo kingdom"),
        seed(2, "Discobolus", "Roman copy after Myron", "2nd century AD", "Marble sculpture", "Roman marble version of the ancient Greek discus thrower.", "discobolus,discus thrower,myron,roman copy"),
        seed(2, "Mold Gold Cape", "Bronze Age metalworkers", "c. 1900-1600 BC", "Gold ceremonial cape", "Elaborately decorated gold cape found in Wales.", "mold gold cape,bronze age gold,wales"),
        seed(2, "The Admonitions Scroll", "Chinese court painters", "copy of 5th-8th century original", "Chinese handscroll", "Narrative handscroll illustrating moral lessons for palace women.", "admonitions scroll,gu kaizhi,chinese handscroll"),
        seed(2, "Nataraja", "Chola bronze casters", "c. AD 1100", "Bronze Hindu sculpture", "Shiva as lord of dance within a ring of flame.", "nataraja,dancing shiva,chola bronze,shiva"),
        seed(2, "Aztec Double-Headed Serpent", "Mexica artists", "15th-16th centuries", "Turquoise mosaic sculpture", "Ceremonial serpent covered with turquoise mosaic and shell.", "aztec double headed serpent,turquoise mosaic,mexica"),
        seed(2, "Sumerian Queen's Lyre", "Sumerian craftspeople", "c. 2600-2400 BC", "Wood and inlay musical instrument", "Decorated lyre excavated from the Royal Cemetery at Ur.", "queens lyre,lyre of ur,royal cemetery ur"),
        seed(2, "Lindisfarne Gospels", "Anglo-Saxon scribes", "c. AD 700", "Illuminated manuscript", "Illuminated Gospel book made on Lindisfarne, famous for its intricate decoration.", "lindisfarne gospels,illuminated manuscript,anglo saxon"),
        seed(2, "If e Head", "Yoruba artists", "12th-15th centuries", "Copper alloy sculpture", "Naturalistic royal head from Ife in present-day Nigeria.", "ife head,yoruba,ife bronze,nigeria"),
        seed(2, "Mummy of Katebet", "Ancient Egyptian embalmers", "c. 1300 BC", "Mummified human remains", "Mummy and coffin of a chantress of Amun, preserved with funerary equipment.", "mummy of katebet,katebet,egyptian mummy,amun"),

        // Metropolitan Museum of Art
        seed(3, "The Dance Class", "Edgar Degas", "1874", "Impressionist painting", "Ballet classroom scene with dancers observed by Jules Perrot.", "dance class,edgar degas,ballet class,impressionism"),
        seed(3, "Perseus with the Head of Medusa", "Antonio Canova", "1804-1806", "Neoclassical marble sculpture", "Marble hero holding Medusa's head, inspired by the Belvedere Apollo.", "perseus with head of medusa,canova,perseus,medusa"),
        seed(3, "The Sphinx of Hatshepsut", "Ancient Egyptian sculptors", "c. 1479-1458 BC", "Granite sphinx", "Sphinx bearing the features and royal titles of the pharaoh Hatshepsut.", "sphinx of hatshepsut,hatshepsut,egyptian sphinx"),
        seed(3, "Mummy of Harkhebit", "Ancient Egyptian embalmers", "c. 595-526 BC", "Mummified human remains", "Late Period Egyptian mummy and coffin ensemble in the Museum's Egyptian art collection.", "mummy of harkhebit,harkhebit,egyptian mummy"),
        seed(3, "The Heart of the Andes", "Frederic Edwin Church", "1859", "Hudson River School landscape", "Large panoramic landscape assembled from Church's South American studies.", "heart of the andes,frederic edwin church,hudson river school"),
        seed(3, "Aristotle with a Bust of Homer", "Rembrandt van Rijn", "1653", "Dutch Baroque painting", "Philosopher portrait in which Aristotle rests a hand on a bust of Homer.", "aristotle with a bust of homer,rembrandt,aristotle homer"),
        seed(3, "The Denial of Saint Peter", "Caravaggio", "c. 1610", "Baroque painting", "Late Caravaggio scene showing Peter's denial through compressed gestures and light.", "denial of saint peter,caravaggio,peter denial"),
        seed(3, "The Gulf Stream", "Winslow Homer", "1899", "American painting", "Lone sailor in a damaged boat surrounded by sharks and a distant waterspout.", "gulf stream,winslow homer,american painting,sharks"),
        seed(3, "Sleeping Eros", "Roman sculptors", "2nd century AD", "Marble sculpture", "Roman marble sculpture of the sleeping god of love.", "sleeping eros,sleeping cupid,roman marble"),
        seed(3, "Mangaaka Power Figure", "Yombe-Kongo artist and nganga", "late 19th century", "Wood power figure", "Kongo power figure fitted with materials associated with ritual authority.", "mangaaka,power figure,nkisi nkondi,kongo"),
        seed(3, "Autumn Rhythm Number 30", "Jackson Pollock", "1950", "Abstract Expressionist painting", "Drip painting made by pouring and flicking paint across the canvas.", "autumn rhythm number 30,jackson pollock,abstract expressionism,drip painting"),
        seed(3, "Fang Reliquary Guardian Figure", "Fang artist", "19th century", "Wood reliquary figure", "Central African guardian figure associated with Fang ancestor-reliquary traditions.", "fang reliquary guardian figure,fang artist,african art"),
        seed(3, "Diana", "Jean-Antoine Houdon", "1776", "Neoclassical marble sculpture", "Marble goddess shown in motion with bow and arrow.", "diana,houdon,artemis,marble sculpture"),
        seed(3, "The Lamentation", "Pietro Perugino", "c. 1495", "Italian Renaissance painting", "Devotional painting of mourners around the dead Christ.", "lamentation,perugino,italian renaissance"),
        seed(3, "The Great Wave", "Katsushika Hokusai", "c. 1830-1831", "Japanese woodblock print", "Iconic print from Thirty-six Views of Mount Fuji, with a towering wave framing Mount Fuji.", "great wave,hokusai,thirty six views mount fuji,japanese woodblock"),
        seed(3, "The Stela of Metternich", "Ancient Egyptian scribes", "30th Dynasty", "Black stone magical stela", "Inscribed healing stela bearing Horus imagery and protective spells.", "metternich stela,horus,egyptian healing stela"),

        // Vatican Museums
        seed(4, "The Last Judgment", "Michelangelo", "1536-1541", "Renaissance fresco", "Altar-wall fresco of Christ judging the saved and damned in the Sistine Chapel.", "last judgment,michelangelo,sistine chapel altar wall"),
        seed(4, "Apollo Belvedere", "Roman sculptors", "2nd century AD", "Marble sculpture", "Roman marble statue of Apollo celebrated since the Renaissance.", "apollo belvedere,apollo,belvedere sculpture"),
        seed(4, "Belvedere Torso", "Apollonius of Athens", "1st century BC", "Marble torso", "Fragmentary male torso long studied by Michelangelo and later artists.", "belvedere torso,apollonius,michelangelo study"),
        seed(4, "Augustus of Prima Porta", "Roman sculptors", "early 1st century AD", "Marble imperial portrait", "Armoured statue portraying Augustus as commander with a richly carved cuirass.", "augustus of prima porta,augustus,roman emperor,prima porta"),
        seed(4, "The Transfiguration", "Raphael", "1516-1520", "High Renaissance altarpiece", "Raphael's final painting juxtaposing Christ's transfiguration with a troubled scene below.", "transfiguration,raphael,raphaels last painting"),
        seed(4, "The Entombment of Christ", "Caravaggio", "1602-1604", "Baroque altarpiece", "Caravaggio's painting of Christ being lowered onto the stone slab.", "entombment of christ,caravaggio,deposition"),
        seed(4, "Saint Jerome in the Wilderness", "Leonardo da Vinci", "c. 1480-1490", "Renaissance painting", "Unfinished Leonardo painting of Jerome kneeling in penitence with a lion.", "saint jerome in wilderness,leonardo da vinci,jerome lion"),
        seed(4, "The Pio-Clementino's Apoxyomenos", "Roman sculptors", "Roman Imperial period", "Marble sculpture", "Roman athlete statue associated with the type of the scraper Apoxyomenos.", "apoxyomenos,athlete scraper,pio clementino"),
        seed(4, "The Vatican Vergil", "Late Roman scribes and painters", "c. AD 400", "Illuminated manuscript", "One of the oldest surviving illustrated manuscripts of Virgil's works.", "vatican vergil,virgil manuscript,late roman"),
        seed(4, "The Bramante Staircase", "Donato Bramante", "1505", "Renaissance architecture", "Double-helix ramp system commissioned for Pope Julius II.", "bramante staircase,double helix staircase,vatican"),
        seed(4, "The Gallery of Maps", "Ignazio Danti and workshop", "1580-1583", "Fresco decoration", "Long corridor decorated with regional maps of Italy under Pope Gregory XIII.", "gallery of maps,ignazio danti,vatican maps"),
        seed(4, "The Niccoline Chapel Frescoes", "Fra Angelico", "1447-1449", "Renaissance fresco cycle", "Frescoes of Saints Stephen and Lawrence painted for Pope Nicholas V.", "niccoline chapel,fra angelico,saint stephen,saint lawrence"),
        seed(4, "The Stefaneschi Triptych", "Giotto", "c. 1320", "Gothic altarpiece", "Double-sided altarpiece commissioned by Cardinal Giacomo Stefaneschi.", "stefaneschi triptych,giotto,gothic altarpiece"),
        seed(4, "The Pinecone", "Roman sculptors", "1st-2nd century AD", "Bronze fountain sculpture", "Large ancient bronze pinecone installed in the Vatican's Cortile della Pigna.", "pinecone,cortile della pigna,vatican bronze"),
        seed(4, "The Chiaramonti Augustus", "Roman sculptors", "Roman Imperial period", "Marble portrait", "Imperial portrait in the Chiaramonti Museum's Roman sculpture collection.", "chiaramonti augustus,roman portrait,chiaramonti museum"),
        seed(4, "The Biga", "Roman sculptors", "Roman Imperial period", "Marble chariot sculpture", "Marble two-horse chariot reconstruction displayed in the Pio-Clementino Museum.", "biga,roman chariot,pio clementino"),

        // Museo del Prado
        seed(5, "The Surrender of Breda", "Diego Velazquez", "1634-1635", "Spanish Baroque history painting", "Depicts the Dutch surrender of Breda to Spanish forces and the exchange of a key.", "surrender of breda,las lanzas,velazquez,breda"),
        seed(5, "Saturn Devouring His Son", "Francisco de Goya", "c. 1820-1823", "Black Painting", "One of Goya's Black Paintings, depicting Saturn consuming his child.", "saturn devouring his son,goya,black paintings,saturn"),
        seed(5, "The Triumph of Bacchus", "Diego Velazquez", "1628-1629", "Spanish Baroque painting", "Bacchus crowns ordinary drinkers in a scene blending myth and everyday life.", "triumph of bacchus,los borrachos,velazquez,bacchus"),
        seed(5, "Charles V at Muhlberg", "Titian", "1548", "Renaissance equestrian portrait", "Equestrian imperial portrait commemorating Charles V's victory at Muhlberg.", "charles v at muhlberg,titian,charles v,equestrian portrait"),
        seed(5, "The Descent from the Cross", "Rogier van der Weyden", "c. 1435", "Early Netherlandish altarpiece", "Emotionally intense panel in which Christ's body echoes the Virgin's collapse.", "descent from the cross,rogier van der weyden,deposition"),
        seed(5, "David and Goliath", "Caravaggio", "c. 1599-1600", "Baroque painting", "Dramatic David confronts Goliath in a composition shaped by sharp light.", "david and goliath,caravaggio,baroque"),
        seed(5, "The Annunciation", "Fra Angelico", "c. 1425-1426", "Early Renaissance altarpiece", "Architectural Annunciation panel with a predella narrating episodes from Mary's life.", "annunciation,fra angelico,prado,renaissance"),
        seed(5, "Self-Portrait", "Albrecht Durer", "1498", "Northern Renaissance portrait", "Durer's elegant self-portrait set against an Alpine landscape.", "self portrait,durer,albrecht durer,1498"),
        seed(5, "The Cardinal", "Raphael", "c. 1510-1511", "High Renaissance portrait", "Portrait of an unidentified cardinal painted with strong colour and composure.", "the cardinal,raphael,cardinal portrait"),
        seed(5, "The Immaculate Conception", "Bartolome Esteban Murillo", "c. 1678", "Spanish Baroque painting", "Murillo's radiant image of the Virgin as the Immaculate Conception.", "immaculate conception,murillo,virgin mary"),
        seed(5, "The Virgin of the Host", "Jean-Auguste-Dominique Ingres", "1841", "Neoclassical religious painting", "Ingres's devotional image of the Virgin presenting the Host.", "virgin of the host,ingres,religious painting"),
        seed(5, "The Forge of Vulcan", "Diego Velazquez", "1630", "Spanish Baroque painting", "Apollo announces Venus's betrayal to Vulcan and his smiths.", "forge of vulcan,velazquez,apollo,vulcan"),
        seed(5, "The Fable of Arachne", "Diego Velazquez", "c. 1657", "Spanish Baroque painting", "Also known as The Spinners, combining a tapestry workshop with Ovidian myth.", "fable of arachne,the spinners,velazquez,tapestry"),
        seed(5, "The Clothed Maja", "Francisco de Goya", "c. 1800-1805", "Spanish portrait painting", "Companion to The Naked Maja, showing the same reclining pose in dress.", "clothed maja,la maja vestida,goya"),
        seed(5, "The Nobleman with his Hand on his Chest", "El Greco", "c. 1580", "Spanish Mannerist portrait", "Portrait recognised for its elongated style and emphatic gesture.", "nobleman with hand on chest,el greco,portrait"),
        seed(5, "Judith at the Banquet of Holofernes", "Rembrandt van Rijn", "1634", "Dutch Baroque painting", "Rembrandt's early treatment of the biblical heroine Judith.", "judith banquet holofernes,rembrandt,biblical painting"),

        // State Hermitage Museum
        seed(6, "Benois Madonna", "Leonardo da Vinci", "c. 1478-1480", "Renaissance painting", "Early Leonardo Madonna and Child associated with the Benois collection.", "benois madonna,leonardo da vinci,madonna and child"),
        seed(6, "The Conestabile Madonna", "Raphael", "c. 1502-1503", "High Renaissance painting", "Small Raphael Madonna once owned by the Conestabile family.", "conestabile madonna,raphael,madonna"),
        seed(6, "The Lute Player", "Caravaggio", "c. 1596", "Baroque painting", "Young musician pictured with a lute, flowers and musical instruments.", "lute player,caravaggio,musician"),
        seed(6, "The Three Graces", "Antonio Canova", "1813-1817", "Neoclassical marble sculpture", "Marble group of the three mythological Graces in an intimate embrace.", "three graces,canova,neoclassical marble"),
        seed(6, "The Crouching Boy", "Michelangelo", "c. 1530-1534", "Marble sculpture", "Unfinished crouching figure connected with Michelangelo's Medici Chapel project.", "crouching boy,michelangelo,medici chapel"),
        seed(6, "The Young Woman with a Water Pitcher", "Johannes Vermeer", "c. 1662", "Dutch Golden Age painting", "Interior scene of a woman opening a window while holding a water pitcher.", "young woman with water pitcher,vermeer,water jug"),
        seed(6, "The Red Room", "Henri Matisse", "1908", "Fauvist painting", "Interior dominated by a red patterned surface, also known as Harmony in Red.", "red room,harmony in red,matisse,fauvism"),
        seed(6, "Dance", "Henri Matisse", "1910", "Modern painting", "Large decorative composition of five figures dancing in a circle.", "dance,matisse,modern art,circle dancers"),
        seed(6, "Portrait of a Lady in Blue", "Thomas Gainsborough", "c. 1780", "British portrait painting", "Elegant society portrait traditionally known as The Blue Lady.", "lady in blue,gainsborough,blue lady"),
        seed(6, "The Black Square", "Kazimir Malevich", "c. 1915", "Suprematist painting", "Radical abstract painting central to Malevich's Suprematism.", "black square,malevich,suprematism"),
        seed(6, "The Watering Place", "Thomas Gainsborough", "c. 1777", "British landscape painting", "Pastoral landscape combining rural figures, animals and atmospheric weather.", "watering place,gainsborough,landscape"),
        seed(6, "Saint Sebastian", "Titian", "c. 1576", "Venetian Renaissance painting", "Late Titian martyr scene with dramatic colour and atmosphere.", "saint sebastian,titian,venetian painting"),
        seed(6, "The Gold Room Collection", "Scythian and Greek craftspeople", "7th-3rd centuries BC", "Archaeological goldwork", "Ancient gold jewellery and objects associated with the Hermitage's archaeological collections.", "hermitage gold room,scythian gold,ancient gold"),
        seed(6, "The Queen of Spades", "Alexander Pushkin", "1834 manuscript edition", "Literary manuscript", "Rare-book material associated with the Hermitage's cultural collections.", "queen of spades,pushkin,hermitage manuscript"),
        seed(6, "The Toilet of Venus", "Titian", "c. 1555", "Venetian Renaissance painting", "Titian's Venus is attended by Cupid while looking into a mirror.", "toilet of venus,titian,venus mirror"),
        seed(6, "The Great Staircase of the Winter Palace", "Francesco Rastrelli", "18th century", "Baroque architecture", "Ceremonial staircase of the Winter Palace, central to the Hermitage complex.", "great staircase,winter palace,rastrelli,hermitage"),

        // National Museum of China
        seed(7, "Li Gui", "Early Western Zhou bronze casters", "c. 11th century BC", "Bronze ritual food vessel", "Inscribed bronze gui recording King Wu's victory at the Battle of Muye.", "li gui,bronze gui,king wu,muye"),
        seed(7, "Zilong Ding", "Shang dynasty bronze casters", "c. 13th-11th century BC", "Bronze ritual ding", "Large Shang bronze ding with an inscription naming Zilong.", "zilong ding,zi long ding,shang bronze"),
        seed(7, "Da Yu Ding", "Western Zhou bronze casters", "c. 10th century BC", "Bronze ritual ding", "Large Western Zhou ding with a long inscription on governance and ritual.", "da yu ding,great yu ding,western zhou bronze"),
        seed(7, "Owl Zun of Fu Hao", "Shang dynasty bronze casters", "c. 13th century BC", "Bronze ritual wine vessel", "Owl-shaped bronze zun associated with the tomb of Fu Hao.", "owl zun,fu hao,shang bronze,bronze owl"),
        seed(7, "Painted Pottery Basin with Dancing Figures", "Yangshao culture makers", "c. 5000-3000 BC", "Painted pottery", "Neolithic basin decorated with linked dancing figures.", "painted pottery basin dancing figures,dance pattern basin,yangshao"),
        seed(7, "Hongshan Jade Dragon", "Hongshan culture makers", "c. 4700-2900 BC", "Jade carving", "Coiled jade dragon form from the Neolithic Hongshan culture.", "hongshan jade dragon,jade dragon,neolithic jade"),
        seed(7, "Jade Cong", "Neolithic jade workers", "c. 3300-2200 BC", "Jade ritual object", "Square-sectioned jade tube associated with Neolithic ritual traditions.", "jade cong,neolithic jade,ritual jade"),
        seed(7, "Bone Flute", "Jiahu culture makers", "c. 7000-5700 BC", "Bone musical instrument", "Early playable bone flute associated with the Jiahu site.", "bone flute,jiahu flute,neolithic music"),
        seed(7, "Turquoise-inlaid Bronze Plaque", "Erligang bronze workers", "c. 16th-14th century BC", "Bronze and turquoise ornament", "Early bronze ornament inlaid with turquoise, demonstrating complex craft techniques.", "turquoise inlaid bronze plaque,erligang,bronze turquoise"),
        seed(7, "Yin Ruins Oracle Bone", "Shang dynasty diviners", "c. 13th-11th century BC", "Inscribed bone", "Oracle bone inscription documenting Shang divination practice and early Chinese writing.", "oracle bone,yin ruins,jiaguwen,shang writing"),
        seed(7, "Jin Dynasty Jade Seal", "Jin dynasty artisans", "3rd-4th century", "Jade seal", "Imperial or official jade seal demonstrating the political use of seal carving.", "jade seal,imperial seal,chinese seal"),
        seed(7, "Tang Tri-colour Glazed Horse", "Tang dynasty ceramic makers", "7th-8th centuries", "Lead-glazed ceramic", "Sancai pottery horse reflecting Tang funerary art and cosmopolitan exchange.", "tang sancai horse,tri colour glazed horse,tang pottery"),
        seed(7, "Song Dynasty Ru Ware Washer", "Ru kiln potters", "Northern Song dynasty", "Celadon ceramic", "Pale blue-green Ru ware basin valued for its restrained glaze.", "ru ware washer,ru kiln,celadon,song ceramic"),
        seed(7, "Ming Blue-and-White Jar", "Jingdezhen porcelain makers", "Ming dynasty", "Blue-and-white porcelain", "Porcelain vessel painted in cobalt blue beneath a transparent glaze.", "ming blue and white jar,jingdezhen,porcelain"),
        seed(7, "Qing Imperial Dragon Robe", "Qing court textile makers", "Qing dynasty", "Silk court textile", "Imperial robe decorated with dragon motifs and auspicious symbols.", "qing dragon robe,imperial robe,dragon textile"),
        seed(7, "Gold Mask", "Ancient Chinese goldsmiths", "Han dynasty", "Gold funerary ornament", "Thin gold funerary mask representing elite burial practice.", "gold mask,han dynasty,funerary gold"),

        // National Palace Museum
        seed(8, "Mao Gong Ding", "Western Zhou bronze casters", "c. 9th century BC", "Bronze ritual ding", "Famous bronze ding with a long inscription recording royal instructions to Duke Mao.", "mao gong ding,maogong ding,western zhou bronze"),
        seed(8, "San Family Plate", "Western Zhou bronze casters", "c. 9th century BC", "Bronze ritual basin", "Inscribed bronze pan recording a land transaction and legal settlement.", "san family plate,san shi pan,western zhou bronze"),
        seed(8, "Duke Mao Gui", "Western Zhou bronze casters", "Western Zhou dynasty", "Bronze ritual vessel", "Inscribed bronze gui associated with the Duke Mao and royal ritual.", "duke mao gui,mao gong gui,bronze gui"),
        seed(8, "Autumn Colors on the Qiao and Hua Mountains", "Zhao Mengfu", "1296", "Yuan dynasty landscape painting", "Handscroll landscape recalling the region around Qiao and Hua mountains.", "autumn colors qiao hua mountains,zhao mengfu,yuan landscape"),
        seed(8, "Remaining Mountain", "Huang Gongwang", "Yuan dynasty", "Landscape handscroll", "Section of Dwelling in the Fuchun Mountains preserved in Taipei.", "remaining mountain,huang gongwang,dwelling in fuchun mountains"),
        seed(8, "The Old Man of the South Pole", "Qing court painters", "Qing dynasty", "Court painting", "Imperial painting associated with the longevity deity of the south pole.", "old man of south pole,shouxing,qing court painting"),
        seed(8, "White Jade Duck", "Qing dynasty court artisans", "Qing dynasty", "Jade carving", "Small jade carving using the material's natural qualities to form a duck.", "white jade duck,qing jade,jade duck"),
        seed(8, "Jade Mountain of Yu the Great Taming the Waters", "Qing dynasty court artisans", "18th century", "Jade carving", "Large imperial jade mountain carved with the story of Yu controlling the floods.", "jade mountain yu great taming waters,qing jade,yu the great"),
        seed(8, "Celadon Porcelain with Crackle Glaze", "Song dynasty kiln potters", "Song dynasty", "Celadon ceramic", "Ceramic example valued for blue-green glaze and deliberate crackle patterns.", "celadon crackle glaze,song porcelain,ge ware"),
        seed(8, "Ding Ware White Bowl", "Northern Song kiln potters", "Northern Song dynasty", "White porcelain", "Thin white-glazed Ding ware associated with Song court taste.", "ding ware white bowl,ding kiln,song porcelain"),
        seed(8, "Blue-and-White Porcelain with Dragon Design", "Ming dynasty porcelain makers", "Ming dynasty", "Blue-and-white porcelain", "Jingdezhen porcelain decorated with cobalt dragon motifs.", "blue white dragon porcelain,ming porcelain,jingdezhen"),
        seed(8, "Calligraphy in Running Script", "Wang Xizhi tradition", "copy after Eastern Jin original", "Calligraphy handscroll", "Model work representing the influential running-script calligraphy tradition.", "running script calligraphy,wang xizhi,chinese calligraphy"),
        seed(8, "West Garden Gathering", "Ming dynasty painters", "Ming dynasty", "Figure painting", "Scholarly gathering scene based on the literati ideal of the West Garden.", "west garden gathering,xiyuan yaji,literati painting"),
        seed(8, "Auspicious Cranes", "Emperor Huizong", "1112", "Northern Song painting", "Long handscroll of cranes appearing above the imperial palace.", "auspicious cranes,emperor huizong,ruishetu,song painting"),
        seed(8, "Hundred Horses", "Giuseppe Castiglione", "1728", "Qing court painting", "Large handscroll of horses painted for the Qianlong court.", "hundred horses,castiglione,lang shining,qing court"),
        seed(8, "The Qianlong Emperor in Ceremonial Armour", "Qing court painters", "Qing dynasty", "Imperial portrait", "Court portrait showing the emperor in armour within formal imperial imagery.", "qianlong emperor ceremonial armour,qing imperial portrait"),

        // Uffizi Gallery
        seed(9, "Doni Tondo", "Michelangelo", "c. 1506-1508", "High Renaissance panel painting", "Circular Holy Family panel and Michelangelo's only finished panel painting in Florence.", "doni tondo,holy family,michelangelo,tondo"),
        seed(9, "Adoration of the Magi", "Leonardo da Vinci", "1481-1482", "Unfinished Renaissance painting", "Unfinished large panel commissioned for San Donato in Scopeto.", "adoration of the magi,leonardo da vinci,san donato in scopeto"),
        seed(9, "Madonna of the Goldfinch", "Raphael", "c. 1505-1506", "High Renaissance painting", "Madonna with Christ and John the Baptist, identified by the goldfinch.", "madonna of the goldfinch,raphael,virgin child john"),
        seed(9, "Bacchus", "Caravaggio", "c. 1597-1598", "Baroque painting", "Young Bacchus offers wine and fruit in an early Caravaggio composition.", "bacchus,caravaggio,uffizi wine god"),
        seed(9, "Judith Beheading Holofernes", "Artemisia Gentileschi", "c. 1620", "Baroque painting", "Dramatic treatment of Judith and Holofernes by Artemisia Gentileschi.", "judith beheading holofernes,artemisia gentileschi,baroque"),
        seed(9, "Ognissanti Madonna", "Giotto", "c. 1310", "Gothic altarpiece", "Monumental enthroned Madonna demonstrating Giotto's volumetric figures.", "ognissanti madonna,giotto,enthroned madonna"),
        seed(9, "The Duke and Duchess of Urbino", "Piero della Francesca", "c. 1465-1472", "Renaissance double portrait", "Paired profile portraits of Federico da Montefeltro and Battista Sforza.", "duke duchess urbino,piero della francesca,federico montefeltro"),
        seed(9, "Venus of Urbino", "Titian", "1538", "Venetian Renaissance painting", "Reclining Venus set in a domestic interior, painted for the Duke of Urbino.", "venus of urbino,titian,reclining venus"),
        seed(9, "Portrait of Pope Leo X with Two Cardinals", "Raphael", "1518", "High Renaissance portrait", "Papal portrait including Cardinals Giulio de' Medici and Luigi de' Rossi.", "pope leo x two cardinals,raphael,papal portrait"),
        seed(9, "The Tribuna", "Johann Zoffany", "1772-1777", "Grand Tour painting", "Group portrait of British visitors viewing works in the Uffizi's Tribuna.", "tribuna,zoffany,grand tour,uffizi"),
        seed(9, "Battle of San Romano", "Paolo Uccello", "c. 1438-1440", "Early Renaissance battle painting", "Panel from Uccello's celebrated battle sequence, noted for perspective construction.", "battle of san romano,paolo uccello,renaissance battle"),
        seed(9, "Madonna and Child with Two Angels", "Filippo Lippi", "c. 1465", "Early Renaissance painting", "Intimate Madonna image with a window landscape and two angels.", "madonna child two angels,filippo lippi"),
        seed(9, "The Sacrifice of Isaac", "Caravaggio", "1603", "Baroque painting", "Caravaggio's dramatic depiction of Abraham halted before sacrificing Isaac.", "sacrifice of isaac,caravaggio,abraham isaac"),
        seed(9, "The Medici Venus", "Roman sculptors", "2nd century AD", "Marble sculpture", "Ancient marble Venus housed in the Uffizi's classical sculpture collection.", "medici venus,roman venus,uffizi sculpture"),
        seed(9, "The Baptism of Christ", "Andrea del Verrocchio and Leonardo da Vinci", "c. 1470-1475", "Renaissance painting", "Baptism scene from Verrocchio's workshop with contributions traditionally linked to Leonardo.", "baptism of christ,verrocchio,leonardo da vinci"),
        seed(9, "The Madonna of the Harpies", "Andrea del Sarto", "1517", "High Renaissance altarpiece", "Virgin standing on a pedestal decorated with apocalyptic harpy-like figures.", "madonna of the harpies,andrea del sarto"),

        // Rijksmuseum
        seed(10, "The Syndics", "Rembrandt van Rijn", "1662", "Dutch Golden Age group portrait", "Portrait of Amsterdam cloth inspectors gathered around a table.", "syndics,amsterdam drapers guild,rembrandt,staalmeesters"),
        seed(10, "The Merry Drinker", "Frans Hals", "c. 1628-1630", "Dutch Golden Age portrait", "Lively half-length drinker painted with Frans Hals's rapid brushwork.", "merry drinker,frans hals,dutch portrait"),
        seed(10, "The Love Letter", "Johannes Vermeer", "c. 1669-1670", "Dutch Golden Age genre painting", "Interior view framing a maid delivering a letter to a seated woman.", "love letter,vermeer,de liefdesbrief"),
        seed(10, "Portrait of Oopjen Coppit", "Rembrandt van Rijn", "1634", "Dutch Golden Age portrait", "Full-length wedding portrait of Oopjen Coppit, acquired jointly with the Louvre.", "portrait oopjen coppit,rembrandt,oopjen"),
        seed(10, "The Threatened Swan", "Jan Asselijn", "c. 1650", "Dutch Golden Age animal painting", "Large defensive swan later read as a political allegory.", "threatened swan,jan asselijn,dutch animal painting"),
        seed(10, "The Windmill at Wijk bij Duurstede", "Jacob van Ruisdael", "c. 1670", "Dutch Golden Age landscape", "Dramatic river landscape dominated by a windmill and cloud-filled sky.", "windmill wijk bij duurstede,ruisdael,dutch landscape"),
        seed(10, "The Battle of Waterloo", "Jan Willem Pieneman", "1824", "History painting", "Large painting of the Duke of Wellington and Prince of Orange after the battle.", "battle of waterloo,pieneman,wellington"),
        seed(10, "Portrait of a Girl Dressed in Blue", "Johannes Cornelisz Verspronck", "1641", "Dutch Golden Age portrait", "Formal portrait of a young girl in a blue dress and broad white collar.", "portrait girl dressed in blue,verspronck,dutch portrait"),
        seed(10, "The Merry Family", "Jan Steen", "1668", "Dutch Golden Age genre painting", "Crowded domestic scene illustrating the proverb that children follow their parents' example.", "merry family,jan steen,dutch genre painting"),
        seed(10, "Self-Portrait", "Vincent van Gogh", "1887", "Post-Impressionist painting", "Paris self-portrait built from short, directional strokes.", "self portrait,vincent van gogh,post impressionism"),
        seed(10, "The Asian Pavilion Buddha", "Asian sculptors", "various periods", "Asian religious sculpture", "Representative Buddhist sculpture from the Rijksmuseum's Asian art holdings.", "asian pavilion,buddha,rijksmuseum asian art"),
        seed(10, "Doll's House of Petronella Oortman", "Dutch cabinetmakers", "1686-1710", "Miniature house", "Elaborate furnished doll's house commissioned by Amsterdam collector Petronella Oortman.", "dolls house,petronella oortman,miniature house"),
        seed(10, "Still Life with a Silver Ewer", "Willem Kalf", "c. 1660", "Dutch Golden Age still life", "Luxury still life featuring reflective metal, glass and imported objects.", "still life silver ewer,willem kalf,dutch still life"),
        seed(10, "The Company of Captain Albert Bas", "Dirck van der Helst", "1633", "Dutch civic guard portrait", "Amsterdam militia company portrait from the Dutch Golden Age.", "company captain albert bas,dirck van der helst,militia portrait"),
        seed(10, "The Feast of Saint Nicholas", "Jan Steen", "c. 1665-1668", "Dutch Golden Age genre painting", "Family celebration of Saint Nicholas filled with comic domestic detail.", "feast of saint nicholas,jan steen,sinterklaas"),
        seed(10, "The Singel Bridge at the Paleisstraat", "George Hendrik Breitner", "1898", "Amsterdam Impressionism", "Urban Amsterdam scene by Breitner, documenting modern city life.", "singel bridge paleisstraat,breitner,amsterdam impressionism")
    )

    private fun seed(
        museumId: Int,
        name: String,
        artist: String,
        era: String,
        style: String,
        description: String,
        tags: String
    ) = CuratedArtwork(
        museumId = museumId,
        name = name,
        artist = artist,
        era = era,
        style = style,
        description = description,
        tags = tags,
        guideContext = "For a visitor, begin with the official title and maker or culture, then point out the visible form, material or composition described in the catalogue record. Explain its historical setting without treating interpretation as a verified fact."
    )

    private data class CuratedArtwork(
        val museumId: Int,
        val name: String,
        val artist: String,
        val era: String,
        val style: String,
        val description: String,
        val tags: String,
        val guideContext: String
    )
}
