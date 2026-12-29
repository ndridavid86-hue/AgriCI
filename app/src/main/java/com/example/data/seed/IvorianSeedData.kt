package com.example.data.seed

import com.example.data.model.CommunityPost
import com.example.data.model.DailyTip
import com.example.data.model.GuideChapter
import com.example.data.model.GuideItem
import com.example.data.model.GuideReview
import com.example.data.model.PostComment
import com.google.firebase.Timestamp
import java.util.Date

data class DavagroShowcaseItem(
  val id: String,
  val title: String,
  val pagesOrCount: String,
  val summary: String,
  val coverKey: String,
)

object IvorianSeedData {
  private fun hoursAgo(hours: Long): Timestamp =
    Timestamp(Date(System.currentTimeMillis() - hours * 3600_000L))

  val starterDailyTip = DailyTip(
    id = "seed_daily_tip_1",
    authorId = "admin",
    title = "Conseil agricole du jour",
    body = "En maraîchage (tomate, piment, gombo, aubergine), arrosez tôt le matin au pied des plants et paillez les planches pour garder l'humidité et limiter les maladies foliaires.",
    cropTag = "Maraîchage",
    visibility = "community",
    createdAt = hoursAgo(1),
    updatedAt = hoursAgo(1),
  )

  val davagroShowcaseManuals: List<DavagroShowcaseItem> = listOf(
    DavagroShowcaseItem(
      id = "showcase_initiation_trop",
      title = "Initiation & Formation à l'Agriculture Tropicale",
      pagesOrCount = "106 pages",
      summary = "Les bases essentielles pour démarrer et piloter efficacement une parcelle en zone tropicale.",
      coverKey = "img_hero_farm",
    ),
    DavagroShowcaseItem(
      id = "showcase_tomate",
      title = "La Culture de la Tomate : Itinéraire technique, coût & rentabilité",
      pagesOrCount = "54 pages",
      summary = "Conduite complète de la pépinière à la récolte avec budget détaillé et estimation de rentabilité.",
      coverKey = "img_maraichage_field",
    ),
    DavagroShowcaseItem(
      id = "showcase_pack_gingembre",
      title = "Pack Gingembre",
      pagesOrCount = "6 guides + plan d'affaires",
      summary = "Pré-germination, fertilisation, maladies, erreurs à éviter et business plan clé en main.",
      coverKey = "img_maraichage_field",
    ),
    DavagroShowcaseItem(
      id = "showcase_pack_debutant",
      title = "Pack Débutant Agriculture",
      pagesOrCount = "5 guides",
      summary = "Choix du terrain, budget réel, cultures rentables et recherche d'acheteurs pour bien débuter.",
      coverKey = "img_guide_cacao",
    ),
  )

  val freeTechnicalSheets: List<GuideItem> = listOf(
    GuideItem(
      id = "fiche_gratuite_ecartements",
      title = "Écartements de plantation recommandés (Tomate, Piment, Gombo, Maïs, Manioc, Cacao)",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Fiche PDF gratuite",
      priceFcfa = 0,
      freeGuide = true,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 4,
      shortDescription = "Repères essentiels de distances entre lignes et sur le rang pour une aération et un rendement optimaux.",
      fullDescription = "Fiche pratique gratuite consultable hors ligne et en format PDF : écartements recommandés et densités moyennes pour la tomate, le piment, le gombo, le maïs, le manioc doux et le cacao, ainsi que les dimensions standards des planches maraîchères.",
      coverKey = "img_maraichage_field",
      assetPdfName = null,
      previewPages = listOf(
        "Tomate (80 × 40 cm) et Piment (90 × 50 cm)",
        "Gombo (70 × 40 cm) et Maïs (80 × 40 cm)",
        "Manioc doux (1 m × 1 m) et Cacao (3 m × 3 m)",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Tomate et Piment (Solanacées)",
          content = "• Tomate : 80 cm entre les lignes et 40 cm entre les plants sur le rang (≈ 31 250 plants/ha). Tuteurez systématiquement à 1,5–1,8 m pour éviter le contact des fruits avec le sol humide.\n• Piment : 90 cm entre les lignes et 50 cm sur le rang (≈ 22 200 plants/ha). En zone de savane très ensoleillée, resserrez à 80 × 40 cm pour créer une ombre protectrice entre les plants.",
        ),
        GuideChapter(
          number = 2,
          title = "Gombo et Maïs",
          content = "• Gombo : semis direct à 70 cm entre les lignes et 40 cm entre les poquets (2 à 3 graines, démariage à 1 plant vigoureux, soit ≈ 35 700 plants/ha).\n• Maïs : 80 cm entre les lignes et 40 cm sur le rang (2 plants par poquet, soit ≈ 62 500 plants/ha). Semez dès les premières pluies utiles sur sol bien ameubli.",
        ),
        GuideChapter(
          number = 3,
          title = "Manioc doux et Cacao",
          content = "• Manioc doux : bouturage à 1 m entre les lignes et 1 m sur le rang (≈ 10 000 boutures/ha), de préférence sur billons ou ados de 35–40 cm inclinés à 45°.\n• Cacao : 3 m × 3 m en carré (≈ 1 111 plants/ha). Associez des bananiers plantains les premières années pour fournir l'ombrage indispensable aux jeunes plants.",
        ),
        GuideChapter(
          number = 4,
          title = "Repères pratiques de parcelle",
          content = "• Planches maraîchères : largeur standard de 1,0 m à 1,2 m ; hauteur de 20 à 30 cm en saison des pluies.\n• Allées de circulation : 50 cm minimum entre les planches pour le passage de la brouette, l'arrosage et la récolte sans tasser le sol.\n• Rotation culturale : attendez au moins 3 ans avant de replanter la même famille botanique sur la même parcelle afin de couper le cycle des maladies et nématodes.",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "fiche_gratuite_fertilisation_pulve",
      title = "Bases de la fertilisation et dosage d'un pulvérisateur de 15 L",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Fiche PDF gratuite",
      priceFcfa = 0,
      freeGuide = true,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 4,
      shortDescription = "Les fondamentaux N-P-K, les règles d'apport d'engrais et la méthode sûre pour doser et préparer une bouillie de 15 L.",
      fullDescription = "Fiche pratique gratuite consultable directement dans l'application et en PDF : équilibre fumure organique / engrais minéraux, 4 règles d'or d'épandage, lecture du bandeau toxicologique, ordre de mélange dans un pulvérisateur de 15 L, port des EPI et respect du délai avant récolte (DAR).",
      coverKey = "img_herbicide_care",
      assetPdfName = null,
      previewPages = listOf(
        "Fumure organique de fond (20–30 T/ha) et rôles N-P-K",
        "Les 4 règles d'or d'application des engrais minéraux",
        "Préparation sûre d'un pulvérisateur de 15 L et EPI",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Fumure de fond et rôles N-P-K",
          content = "• Fumure organique de fond : incorporez 20 à 30 T/ha de fumier bien décomposé ou compost (2 à 3 kg/m²) 14 jours avant le repiquage pour structurer le sol et retenir l'eau.\n• Éléments majeurs : l'Azote (N) développe tiges et feuilles ; le Phosphore (P) stimule les racines et la floraison ; le Potassium (K) améliore le calibre, le goût et la résistance des fruits.\n• Éléments secondaires : Calcium (fermeté des fruits), Magnésium (chlorophylle) et Soufre (arôme et assimilation de l'azote).",
        ),
        GuideChapter(
          number = 2,
          title = "Les 4 règles d'or des engrais minéraux",
          content = "1. Ne jamais fertiliser un sol sec : arrosez la veille, appliquez le matin puis arrosez légèrement pour dissoudre l'engrais.\n2. Respectez la distance : placez l'engrais en couronne à 5–10 cm du pied, jamais sur la tige ni sur les feuilles.\n3. Fractionnez les doses : mieux vaut plusieurs petits apports espacés qu'une seule grosse dose vite lessivée par la pluie.\n4. Vérifiez le pH du sol : l'optimum maraîcher se situe entre pH 6,0 et 6,8. En sol trop acide, corrigez avec de la dolomie avant culture.",
        ),
        GuideChapter(
          number = 3,
          title = "Dosage d'un pulvérisateur de 15 L",
          content = "• Lisez toujours le bandeau toxicologique : vert (danger relatif), bleu (dangereux), jaune (toxique), rouge (très toxique, souvent interdit en maraîchage).\n• Respectez strictement la dose étiquette (exemple courant : 50 mL pour 15 L d'eau — ne doublez jamais la dose).\n• Ordre de préparation de la bouillie : remplissez le pulvérisateur à moitié d'eau propre → versez le produit mesuré et mélangez → complétez jusqu'à 15 L.\n• Ajoutez un mouillant/fixateur (type Super Gro) en saison des pluies ou sur chou/oignon. Ne mélangez jamais plus de 2 produits sans certitude de compatibilité.",
        ),
        GuideChapter(
          number = 4,
          title = "Horaires, EPI et délai avant récolte",
          content = "• Traitez tôt le matin (6h–9h) ou en fin d'après-midi (après 16h), jamais en plein soleil de midi ni par grand vent.\n• Portez toujours des EPI complets : combinaison ou vêtements longs couvrants, bottes, gants étanches, masque filtrant et lunettes.\n• Alternez les familles chimiques (matière active) pour éviter les résistances et respectez rigoureusement le Délai Avant Récolte (DAR : 7 à 14 jours selon le produit).",
        ),
      ),
      reviews = emptyList(),
    ),
  )

  val guides: List<GuideItem> = listOf(
    // ---- Les 5 manuels PDF officiels sur le Gingembre par N'dri David (DAVAGRO) — Vitrine ----
    GuideItem(
      id = "manuel_gingembre_20_erreurs",
      title = "Guide ultime du gingembre : les 20 erreurs fatales",
      author = "N'dri David (DAVAGRO)",
      category = "Gingembre",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 4.9f,
      reviewCount = 164,
      pageCount = 46,
      shortDescription = "Les 20 erreurs à éviter absolument pour sécuriser vos semences, votre billonnage et votre récolte.",
      fullDescription = "Rédigé par N'dri David, expert agronome depuis 2013, ce manuel PDF de 46 pages décortique les 20 erreurs les plus coûteuses en culture du gingembre : choix du sol et billons de 20–30 cm, semences saines, pré-germination, densité 30 × 40–50 cm, profondeur 5–10 cm, paillage, irrigation, fertilisation équilibrée, buttage, rotation de 3 ans, lutte contre Pythium/Fusariose et nématodes, ombrage 20–30 %, maturité, récolte délicate, stockage en cageots et plan de commercialisation.",
      coverKey = "img_maraichage_field",
      assetPdfName = "guide_gingembre_20_erreurs.pdf",
      previewPages = listOf(
        "Introduction — Le mythe de la facilité : pourquoi la rigueur protège votre investissement.",
        "Erreurs N°1 à N°3 — Sol drainé sur billons (20–30 cm), rhizomes certifiés et pré-germination.",
        "Erreurs N°12 à N°18 — Diagnostic rapide des pourritures, stockage en cageots ajourés et ressuyage.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Le mythe de la facilité",
          content = "Le gingembre (Zingiber officinale) n'est pas une culture que l'on abandonne après semis. Un seul détail négligé — billon mal drainé ou semence de marché non triée — peut diviser la récolte par dix.",
        ),
        GuideChapter(
          number = 2,
          title = "Sol, semences et pré-germination (Erreurs 1 à 5)",
          content = "Choisissez un sol léger sablo-limoneux monté en billons de 20 à 30 cm. Utilisez des rhizomes fermes et sains, faites-les pré-germer 2 à 3 semaines à l'ombre humide, plantez à 30 cm × 40–50 cm et à 5–10 cm de profondeur.",
        ),
        GuideChapter(
          number = 3,
          title = "Paillage, eau, engrais et buttage (Erreurs 6 à 10)",
          content = "Installez un paillage épais dès la plantation, évitez l'eau stagnante, fractionnez la fertilisation (organique + NPK 10-20-20), désherbez à la main et buttez 2 à 3 fois pour garder les rhizomes couverts.",
        ),
        GuideChapter(
          number = 4,
          title = "Rotation, maladies et nématodes (Erreurs 11 à 14)",
          content = "Respectez 3 ans de rotation (arachide, haricot, mucuna puis maïs). Surveillez le jaunissement lié à Fusariose/Pythium, intégrez tourteau de neem ou ricin contre les nématodes et maintenez un ombrage léger de 20 à 30 %.",
        ),
        GuideChapter(
          number = 5,
          title = "Récolte, stockage et vente (Erreurs 15 à 20)",
          content = "Récoltez à 5–6 mois pour le gingembre jeune ou 8–10 mois à maturité à la fourche-bêche. Nettoyez et triez le jour même, ressuyez 2–3 jours à l'ombre, stockez en cageots ajourés et démarrez sur 1/4 à 1/2 ha avec des débouchés identifiés avant la plantation.",
        ),
      ),
      reviews = listOf(
        GuideReview("Kouadio Serge", "Daloa", 5, "Les 20 erreurs m'ont évité de perdre ma première parcelle d'un demi-hectare.", "Il y a 2 jours"),
        GuideReview("Traoré Salimata", "Agboville", 5, "Simple, direct et vraiment adapté à la réalité du terrain en Côte d'Ivoire.", "Il y a 5 jours"),
      ),
    ),
    GuideItem(
      id = "manuel_gingembre_fertilisation_20t",
      title = "Fertilisation totale du gingembre : objectif 20 T/ha",
      author = "N'dri David (DAVAGRO)",
      category = "Gingembre",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 4.9f,
      reviewCount = 138,
      pageCount = 85,
      shortDescription = "Programme complet de nutrition N-P-K, fumure organique et potassium pour viser 20 tonnes/ha.",
      fullDescription = "Ce manuel officiel DAVAGRO de 85 pages détaille pas à pas la nutrition du gingembre pour atteindre 20 tonnes de rhizomes frais par hectare : pH idéal 5,5–6,5, 15 à 20 T/ha de fumier mûr, dosages précis d'Azote (120–150 kg/ha), Phosphore (80–100 kg/ha), Potassium (200–250 kg/ha via Sulfate de Potassium sans chlore), éléments secondaires (Ca, Mg, S), oligo-éléments foliaires (Zn, B, Fe) et calendrier en 4 étapes.",
      coverKey = "img_maraichage_field",
      assetPdfName = "manuel_fertilisation_gingembre_20t.pdf",
      previewPages = listOf(
        "Chapitre 2 — Préparer le sol : pH idéal 5,5 à 6,5, labour à 30 cm et chaulage.",
        "Chapitre 6 — Le Potassium (K2SO4 sans chlore) : le secret du poids des rhizomes.",
        "Chapitres 9 à 12 — Doses exactes : fond, 45 jours, 3 mois et finition 4,5–5 mois.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Sol et matière organique",
          content = "Labourez sur 30 cm et corrigez l'acidité si le pH est inférieur à 5 (chaux agricole 1 mois avant). Incorporez 15 à 20 T/ha de fumier bien décomposé (fiente sèche, compost, bouse) 3 à 4 semaines avant semis.",
        ),
        GuideChapter(
          number = 2,
          title = "Les piliers N, P, K et oligo-éléments",
          content = "Azote : 120–150 kg/ha pendant les 3 premiers mois. Phosphore : 80–100 kg/ha dès la fumure de fond. Potassium : 200–250 kg/ha via Sulfate de Potassium (K2SO4 sans chlore) dès le 4e mois. Complétez avec dolomie (Ca/Mg) et pulvérisations foliaires de zinc, bore et fer aux mois 2–3.",
        ),
        GuideChapter(
          number = 3,
          title = "Programme en 4 étapes clés",
          content = "Fond : 15–20 T fumier + 300–400 kg NPK 15-15-15/ha.\n45 jours : 100 kg Urée/ha en bande latérale à 10–15 cm.\n3 mois : 100 kg Urée + 150 kg K2SO4 + re-buttage.\n4,5–5 mois : zéro azote, 150–200 kg K2SO4 pour gonfler les rhizomes.",
        ),
        GuideChapter(
          number = 4,
          title = "Eau et désherbage avant engrais",
          content = "L'engrais a besoin d'eau pour être absorbé : fertilisez sur sol humide sans orage violent. Sarclez systématiquement les 4 premiers mois avant chaque apport : un franc d'engrais dans un champ sale est perdu.",
        ),
      ),
      reviews = listOf(
        GuideReview("Yao Kouamé", "Divo", 5, "Le calendrier 4 étapes avec K2SO4 m'a permis d'avoir des rhizomes bien plus lourds.", "Il y a 3 jours"),
        GuideReview("Konan Béatrice", "Yamoussoukro", 5, "Très clair, même quand on débute dans les dosages NPK.", "Il y a 1 semaine"),
      ),
    ),
    GuideItem(
      id = "manuel_gingembre_grand_integral",
      title = "Le grand manuel de la culture du gingembre",
      author = "N'dri David (DAVAGRO)",
      category = "Gingembre",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 212,
      pageCount = 53,
      shortDescription = "Guide agro-économique intégral : techniques, transformation, vente et business plan 1 hectare.",
      fullDescription = "Édition spéciale de 53 pages (15 chapitres + 3 annexes) couvrant toute la chaîne de valeur du gingembre en Afrique tropicale : climat et sol, semenceaux (30–50 g), billonnage, paillage, agroforesterie (cacao/hévéa/bananiers), maladies et ravageurs, récolte, séchage (4–5 kg frais = 1 kg sec), transformation en poudre/sirop/huile essentielle, commercialisation coopérative et business plan détaillé sur 1 ha (charges : 2 055 000 FCFA, CA prudent : 6 000 000 FCFA, bénéfice net : 3 945 000 FCFA).",
      coverKey = "img_maraichage_field",
      assetPdfName = "grand_manuel_gingembre_integral.pdf",
      previewPages = listOf(
        "Chapitre 6 — Le paillage : une couche de 5 à 10 cm qui peut doubler le rendement.",
        "Chapitre 13 — Transformation : poudre (×3 à ×5), sirop concentré et huile essentielle.",
        "Chapitre 15 — Business Plan 1 ha : 2 055 000 FCFA de charges, 3 945 000 FCFA net.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Potentiel, climat et préparation du terrain",
          content = "Optimum : 25–30 °C, 1 500–2 500 mm/an, ombrage léger 25–30 %, pH 5,5–6,5. Labour profond 25–30 cm, 10–20 T/ha de fumier et billons de 20–30 cm de haut espacés de 80 cm.",
        ),
        GuideChapter(
          number = 2,
          title = "Plantation, paillage et cultures associées",
          content = "Fragments de 30–50 g (2–3 yeux), 1 500–2 000 kg/ha, plantés à 25–30 × 60–80 cm et 5–8 cm de profondeur. Paillage immédiat 5–10 cm. Bonnes associations : jeunes cacao/hévéa/bananiers, légumineuses ; évitez manioc dense, curcuma et igname serrée.",
        ),
        GuideChapter(
          number = 3,
          title = "Récolte, séchage et transformation",
          content = "Récolte précoce (5–7 mois) ou à maturité (8–10 mois, potentiel 20–30 T/ha). Séchage en lamelles 3–5 mm sur claies 5–8 jours (4–5 kg frais = 1 kg sec). Transformation : poudre (valeur ×3 à ×5) et sirop (1 L jus + 1 kg sucre).",
        ),
        GuideChapter(
          number = 4,
          title = "Business Plan 1 ha & annexes",
          content = "Total charges opérationnelles : 2 055 000 FCFA (dont 1 800 kg de semenceaux = 1 080 000 FCFA). Hypothèse prudente : 20 T × 300 FCFA/kg = 6 000 000 FCFA de CA brut, soit 3 945 000 FCFA de bénéfice net en 9 mois. Inclut calendrier février–novembre, fiches de suivi M1–M9 et FAQ (culture en sacs/pneus).",
        ),
      ),
      reviews = listOf(
        GuideReview("Bamba Lassina", "Abengourou", 5, "Le tableau de business plan chiffré en FCFA est précieux pour planifier son financement.", "Il y a 1 jour"),
        GuideReview("Diarrassouba Aminata", "Bouaké", 5, "Les fiches de suivi mensuel et la partie séchage/poudre sont très utiles.", "Il y a 6 jours"),
      ),
    ),
    GuideItem(
      id = "manuel_gingembre_pre_germination",
      title = "Manuel complet de la pré-germination du gingembre",
      author = "N'dri David (DAVAGRO)",
      category = "Gingembre",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 4.9f,
      reviewCount = 119,
      pageCount = 36,
      shortDescription = "20 modules pratiques pour obtenir 98–100 % de reprise et gagner 3 à 4 semaines sur le cycle.",
      fullDescription = "Document technique de référence DAVAGRO (36 pages, 20 modules) consacré exclusivement à la pré-germination : sélection 40–60 g, parage à lame désinfectée, cicatrisation 24–48 h à l'ombre avec cendre, bains bio (ail + neem + cendre) ou chimique, substrats (sciure vieillie non résineuse + sable, coco), germoir 15–20 m²/T ou sacs en jute, microclimat 25–30 °C et test de la boule de main, levage de dormance, tri Classes A/B/C, transport et budget estimatif (87 000 à 140 000 FCFA/T).",
      coverKey = "img_maraichage_field",
      assetPdfName = "manuel_pre_germination_gingembre.pdf",
      previewPages = listOf(
        "Modules 4 à 6 — Parage 40–60 g, cicatrisation 24–48 h et désinfection bio/chimique.",
        "Modules 9 à 11 — Stratification (2–3 couches), sacs en jute et test de la boule.",
        "Modules 15 et 19 — Tri Classe A (1–3 cm) et rentabilité d'un germoir pour 1 tonne.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Sélection, parage et désinfection",
          content = "Sélectionnez des rhizomes de 9–10 mois (rejetez tout anneau noir de Ralstonia). Coupez des éclats de 40–60 g (2–3 yeux) au couteau désinfecté, cicatrisez 24–48 h à l'ombre avec cendre de bois puis trempez 15–20 min (recette bio ail/neem/cendre ou bain Mancozèbe 250 g/100 L).",
        ),
        GuideChapter(
          number = 2,
          title = "Substrat, germoir et sacs en jute",
          content = "Évitez absolument la sciure fraîche de bois rouge. Préférez 60 % sciure vieillie + 40 % sable (solarisé 7–14 j). Prévoir 15–20 m² d'ombrière (70 % ombrage) pour 1 tonne, ou des sacs en jute 50/50 arrosés à l'extérieur tous les 2 jours.",
        ),
        GuideChapter(
          number = 3,
          title = "Microclimat, arrosage et dormance",
          content = "Maintenez 25–30 °C et 65–75 % d'humidité (test de la boule de main sans goutte). Arrosez tôt (6h30–8h30). En cas de dormance profonde : choc thermique, acides humiques (5 ml/L) ou extrait de pousses de bambou + miel.",
        ),
        GuideChapter(
          number = 4,
          title = "Tri, transport et budget",
          content = "Plantez uniquement la Classe A (germe 1–3 cm) en cagettes aérées recouvertes de feuilles de bananier humides (6h–8h ou >17h). Budget germoir : ~87 000 à 140 000 FCFA/T pour éviter 200 000–300 000 FCFA de pertes.",
        ),
      ),
      reviews = listOf(
        GuideReview("Gnahoré Fabrice", "Soubré", 5, "La technique en sacs en jute et le test de la boule m'ont fait gagner près d'un mois.", "Il y a 4 jours"),
        GuideReview("N'Dri Florence", "Man", 5, "Les 10 commandements résument tout ce qu'il faut afficher dans la germoir.", "Il y a 9 jours"),
      ),
    ),
    GuideItem(
      id = "manuel_gingembre_maladies",
      title = "Manuel exhaustif : les maladies du gingembre",
      author = "N'dri David (DAVAGRO)",
      category = "Gingembre",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 4.9f,
      reviewCount = 151,
      pageCount = 65,
      shortDescription = "Diagnostic précis des 10 maladies majeures, matières actives adaptées et règles de sécurité (EPI).",
      fullDescription = "Guide phytosanitaire de 65 pages rédigé par N'dri David : symptômes foliaires et sur rhizomes, prévention, lutte et matières actives précises pour les 10 maladies majeures du gingembre (Pythium, Ralstonia solanacearum, Fusarium, Phyllosticta, nématodes Meloidogyne, Sclerotium rolfsii, mosaïque virale, anthracnose, brûlure bactérienne Xanthomonas et pourriture noire Rosellinia). Inclut un catalogue des matières actives (contact, systémiques, cuivriques, nématicides) et les consignes EPI.",
      coverKey = "img_maraichage_field",
      assetPdfName = "manuel_maladies_gingembre.pdf",
      previewPages = listOf(
        "Fiches 1 à 3 — Différencier Pythium (pourriture molle), Ralstonia et Fusarium.",
        "Fiches 4 à 10 — Taches foliaires, nématodes, Sclerotium, mosaïque, anthracnose et Rosellinia.",
        "Catalogue des matières actives & consignes EPI et horaires de pulvérisation.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Maladies du rhizome et flétrissements",
          content = "Pythium (pourriture molle nauséabonde) : drainage + Métalaxyl-M / Mancozèbe / Fosétyl-Al.\nRalstonia solanacearum (pus bactérien) : quarantaine immédiate, désinfection à la Javel, cuivre en prévention.\nFusarium (jaunissement lent, anneau brun sec) : rotation, chaulage, Thiophanate-méthyl / Azoxystrobine.",
        ),
        GuideChapter(
          number = 2,
          title = "Maladies foliaires et virales",
          content = "Phyllosticta (taches rondes) : Chlorothalonil / Propiconazole / Mancozèbe + mouillant.\nAnthracnose (taches allongées) : Difénoconazole / Azoxystrobine.\nBrûlure bactérienne (halo jaune) : produits cuivriques.\nMosaïque virale : arracher les plants malades et contrôler les pucerons.",
        ),
        GuideChapter(
          number = 3,
          title = "Nématodes, collet et pourriture noire",
          content = "Nématodes à galles : rotation, solarisation, Abamectine ou bio-nématicides (Paecilomyces lilacinus).\nSclerotium rolfsii (boules brunes au collet) : Tébuconazole / Hexaconazole.\nPourriture noire Rosellinia (souches forestières) : dessouchage et Trichoderma harzianum.",
        ),
        GuideChapter(
          number = 4,
          title = "Sécurité EPI et bonnes pratiques",
          content = "Portez gants, bottes, combinaison, lunettes et masque. Respectez strictement les doses de l'étiquette, évitez de pulvériser entre 10h et 15h, et rincez le pulvérisateur loin des rivières et points d'eau.",
        ),
      ),
      reviews = listOf(
        GuideReview("Sékou Ouattara", "Gagnoa", 5, "Enfin un guide qui donne les vraies matières actives à demander en boutique.", "Il y a 2 jours"),
        GuideReview("Aka Marcel", "San-Pédro", 5, "Très utile pour ne plus confondre Fusariose et Ralstonia au champ.", "Il y a 5 jours"),
      ),
    ),

    // ---- Les 10 manuels PDF du dossier Cultures maraîchères ----
    GuideItem(
      id = "manuel_maraich_itineraires",
      title = "Itinéraires techniques des 10 cultures maraîchères en CI",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 27,
      shortDescription = "Fiches pas-à-pas pour 10 cultures phares : tomate, piment, aubergine, gombo, concombre, chou, amarante, carotte, manioc doux et oignon.",
      fullDescription = "Manuel technico-économique d'agronomie tropicale (27 pages) adapté aux conditions agro-climatiques ivoiriennes : fondamentaux de préparation des sols et planches (1 à 1,2 m, fumure de fond 20–30 T/ha), conduite détaillée des légumes-fruits (tomate, piment, aubergine, gombo, concombre), légumes-feuilles (chou pommé, amarante/calaou), légumes-racines et tubercules (carotte, manioc doux) et légumes-bulbes (oignon Violet de Galmi). Inclut une matrice synthétique des cycles, densités et rendements moyens ainsi que les bonnes pratiques phytosanitaires (EPI, DAR).",
      coverKey = "img_maraichage_field",
      assetPdfName = "itineraire_technique_maraicher_ci.pdf",
      previewPages = listOf(
        "Section 1 — Confection des planches (1–1,2 m) et fumure organique de fond (20–30 T/ha).",
        "Sections 2 à 5 — Variétés, pépinières, écartements, fertilisation et récolte des 10 cultures.",
        "Section 6 — Matrice synthétique (semis, cycle, densité, rendement) et respect des DAR.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Fondamentaux agro-écologiques et préparation des sols",
          content = "Choix de parcelle proche d'un point d'eau pérenne (pH 6,0 à 6,8, pente 2–5 %). Labour à 25–30 cm, confection de planches de 1 à 1,2 m de large et apport de 20 à 30 T/ha de matière organique bien décomposée 14 jours avant plantation.",
        ),
        GuideChapter(
          number = 2,
          title = "Légumes-fruits (Tomate, Piment, Aubergine, Gombo, Concombre)",
          content = "Conduite de pépinière, variétés adaptées (Cobra F1, Bec d'Oiseau, Kpantoci, Hiré F1, Tokyo F1), densités de plantation, tuteurage/palissage, programmes NPK/Urée/Potasse et protection contre mildiou, thrips et altises.",
        ),
        GuideChapter(
          number = 3,
          title = "Légumes-feuilles, racines et bulbes",
          content = "Chou pommé (Tropicana F1, KK Cross F1), amarante locale (calaou, cycle 21–30 j), carotte (New Kuroda sur sol meuble à 30–35 cm sans fumier frais), manioc doux (Yavo, Bocou 1/2) et oignon (Violet de Galmi, ressuyage 10–14 jours).",
        ),
        GuideChapter(
          number = 4,
          title = "Calendrier cultural et sécurité phytosanitaire",
          content = "Tableau récapitulatif des 10 cultures (mode de semis, pépinière, cycle total, densité/ha et rendement moyen) et rappel strict du port des EPI, de l'alternance des molécules et du Délai Avant Récolte (7 à 14 jours).",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_maladies",
      title = "Guide pratique des pathologies maraîchères",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 20,
      shortDescription = "Diagnostic et lutte contre 23 maladies fongiques, bactériennes et virales classées par famille de légumes.",
      fullDescription = "Manuel technique opérationnel de 20 pages couvrant 23 pathologies majeures des cultures maraîchères en zone tropicale : bases d'identification (champignons, bactéries, virus) et règles d'or phyto (EPI, doses, DAR, alternance), maladies des Solanacées (mildiou, alternariose, fusariose, oïdium, Ralstonia, gale bactérienne, TYLCV, TMV), Cucurbitacées (oïdium, mildiou, anthracnose, tache angulaire, ZYMV/WMV), Brassicacées (hernie, alternariose, nielle noire), Fabacées & gombo (anthracnose haricot, cercosporiose, BYVMV), Alliacées & Apiacées (mildiou et tache pourpre oignon, brûlure carotte, pourriture molle). Comprend une matrice récapitulative des matières actives.",
      coverKey = "img_maraichage_field",
      assetPdfName = "guide_pathologies_maraicheres.pdf",
      previewPages = listOf(
        "Section 1 — Différencier champignons, bactéries et virus + sécurité EPI et DAR.",
        "Sections 2 à 6 — Symptômes, prévention et matières actives pour 23 maladies maraîchères.",
        "Section 7 — Matrice récapitulative des traitements et les 5 règles d'or de l'agronome.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Bases de phytopathologie et sécurité",
          content = "Distinguez les maladies fongiques (feutrages, poudres, taches concentriques), bactériennes (suintements, flétrissement vert) et virales (mosaïques, crispations transmises par vecteurs). Respectez EPI, doses, DAR et alternance des familles chimiques.",
        ),
        GuideChapter(
          number = 2,
          title = "Pathologies des Solanacées et Cucurbitacées",
          content = "Tomate, aubergine, piment : mildiou (Mancozèbe + Métalaxyl), alternariose, fusariose, oïdium, flétrissement bactérien (test du verre d'eau), gale bactérienne, TYLCV et TMV. Concombre, pastèque, melon : oïdium, mildiou, anthracnose, tache angulaire et virus ZYMV/WMV.",
        ),
        GuideChapter(
          number = 3,
          title = "Chou, haricot, gombo, oignon et carotte",
          content = "Chou : hernie, alternariose et nielle noire en V. Haricot et gombo : anthracnose, cercosporiose et mosaïque jaune (BYVMV). Oignon et carotte : mildiou, tache pourpre, brûlure alternarienne et pourriture molle de conservation.",
        ),
        GuideChapter(
          number = 4,
          title = "Matrice de synthèse et 5 règles d'or",
          content = "Tableau rapide associant agent pathogène, symptôme clé, prévention prioritaire et molécule chimique. Les 5 règles d'or : observation quotidienne sous les feuilles, sol vivant, semences certifiées, rotation et responsabilité chimique.",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_ravageurs",
      title = "Guide ultime de lutte contre les ravageurs maraîchers",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 41,
      shortDescription = "Identification, prévention et lutte chimique raisonnée contre les ravageurs par famille de cultures.",
      fullDescription = "Manuel pratique de 41 pages organisé par famille botanique : les 5 grands groupes de ravageurs (piqueurs-suceurs, broyeurs, mineuses, acariens, sol), ravageurs des Solanacées (acariens, mouches blanches, Tuta absoluta, nématodes Meloidogyne, Helicoverpa), gombo/Malvacées (altises, Syagrus, chenille épineuse), chou/Brassicacées (teigne Plutella, puceron cendré, piéride), manioc (cochenille farineuse, acarien vert, mouche blanche), gingembre (foreur des tiges, cochenilles, nématodes Pratylenchus), Cucurbitacées (mouche des fruits, chrysomèles) et Alliacées (thrips, mouche de l'oignon). Inclut un guide complet des bonnes pratiques d'application (bandeaux couleur, EPI, bouillie/adjuvant, horaires, alternance) et un lexique simple.",
      coverKey = "img_maraichage_field",
      assetPdfName = "manuel_ravageurs_maraichers.pdf",
      previewPages = listOf(
        "Section 2 — Les 5 grands groupes de ravageurs : piqueurs-suceurs, broyeurs, mineuses, acariens et sol.",
        "Sections 3 à 9 — Fiches symptômes, prévention et solutions chimiques par famille de légumes.",
        "Sections 10 et 11 — Lecture d'étiquettes (vert/bleu/jaune/rouge), EPI, horaires et lexique.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Comprendre les groupes de ravageurs",
          content = "Chaque type de ravageur attaque différemment : piqueurs-suceurs (pucerons, aleurodes), broyeurs/défoliateurs (chenilles, altises), mineuses (galeries internes), acariens (temps chaud et sec) et ravageurs du sol (nématodes à galles).",
        ),
        GuideChapter(
          number = 2,
          title = "Ravageurs des Solanacées, gombo et chou",
          content = "Tomate/aubergine/piment : araignées rouges (acaricide), mouches blanches, Tuta absoluta (pièges + translaminaires), nématodes Meloidogyne et noctuelles. Gombo : altises, Syagrus et chenille épineuse. Chou : teigne (Plutella), puceron cendré et piéride avec adjuvant mouillant obligatoire.",
        ),
        GuideChapter(
          number = 3,
          title = "Manioc, gingembre, cucurbitacées et oignon",
          content = "Manioc : cochenille farineuse, acarien vert et mouche blanche (mosaïque). Gingembre : foreur de tige, cochenille des rhizomes et Pratylenchus. Concombre/pastèque : mouche des fruits et chrysomèles. Oignon : thrips et mouche de l'oignon.",
        ),
        GuideChapter(
          number = 4,
          title = "Bonnes pratiques d'application et lexique",
          content = "Lecture du bandeau de toxicité (vert, bleu, jaune, rouge), EPI complets, préparation de la bouillie avec mouillant, traitement tôt le matin (6h–9h) ou le soir (après 16h), alternance des familles chimiques et glossaire illustré.",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_fertilisation",
      title = "Le guide ultime de la fertilisation maraîchère",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 42,
      shortDescription = "Rôles N-P-K, diagnostic des carences/excès et programmes d'engrais détaillés des racines aux fruits.",
      fullDescription = "Édition complète de 42 pages destinée aux maraîchers et débutants : mariage organique et minéral (analogie de l'éponge), rôles de l'Azote (N), Phosphore (P), Potassium (K), Calcium, Magnésium et Soufre, diagnostic visuel des carences et excès sur les feuilles, programmes de fumure complets (fond, végétative, floraison/grossissement) pour légumes-fruits (tomate, aubergine, gombo, piment/poivron, courgette/concombre, pastèque/melon, haricot vert), légumes-feuilles (chou, laitue, épinard, céleri/persil, amarante) et racines/bulbes/rhizomes (gingembre, manioc, oignon/ail, carotte, betterave, pomme de terre, radis). Inclut les 4 règles d'or pratiques et un glossaire agronomique.",
      coverKey = "img_maraichage_field",
      assetPdfName = "guide_fertilisation_maraichere.pdf",
      previewPages = listOf(
        "Sections 2 et 3 — Analogie de l'éponge (fumier + NPK) et rôles exacts de N, P, K, Ca, Mg et S.",
        "Sections 4 et 5 — Diagnostic visuel rapide des carences et des excès sur le feuillage.",
        "Sections 6 à 9 — Tableaux par culture et 4 règles d'or (sol humide, couronne, fractionnement, pH).",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Organique vs minéral et éléments nutritifs",
          content = "La matière organique retient l'eau et les nutriments comme une éponge, tandis que les engrais NPK apportent un repas rapide. Comprenez le rôle précis de N (feuilles), P (racines et fleurs), K (fruits et résistance), Ca (fermeté/cul noir), Mg et S.",
        ),
        GuideChapter(
          number = 2,
          title = "Diagnostiquer les carences et excès",
          content = "Repérez la carence en azote (vieilles feuilles jaunes), phosphore (teinte violette), potassium (bords brûlés), calcium (nécrose apicale sur tomate), magnésium (nervures vertes sur feuille jaune) et soufre (jeunes feuilles jaunes).",
        ),
        GuideChapter(
          number = 3,
          title = "Programmes détaillés par groupe de légumes",
          content = "Tableaux de fumure de fond, végétative et floraison/grossissement pour légumes-fruits (tomate, aubergine, gombo, piment, concombre, pastèque, haricot vert), légumes-feuilles (chou, laitue, épinard, céleri/persil, amarante) et racines/bulbes/rhizomes.",
        ),
        GuideChapter(
          number = 4,
          title = "4 règles d'or et glossaire du maraîcher",
          content = "Ne jamais fertiliser un sol sec, appliquer en couronne à 5–10 cm de la tige, fractionner les apports contre le lessivage, et surveiller le pH (dolomie si < 5,5). Lexique des termes essentiels (billon, chlorose, lessivage, poquet, tubérisation).",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_depenses",
      title = "Guide pratique : les 12 dépenses critiques oubliées",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 35,
      shortDescription = "Évitez les pannes de trésorerie en intégrant les 12 coûts cachés d'une campagne agricole en Côte d'Ivoire.",
      fullDescription = "Document de 35 pages rédigé par N'dri David (Technicien Supérieur Agricole depuis 2013) pour bâtir un budget agricole réaliste en Côte d'Ivoire : (1) eau et aléas climatiques (réserve hydrique 10 %), (2) transport post-récolte (marge +20 %), (3) main-d'œuvre occasionnelle (≈3 mois de salaire permanent), (4) nourriture et soins de l'équipe (15 000–25 000 FCFA/ouvrier/mois), (5) gardiennage et sécurisation (≥5 %), (6) emballages et conditionnement (+15 %), (7) entretien petit matériel (20 %/an), (8) traitements phytosanitaires de sauvetage (+30 %), (9) taxes locales et relationnel coutumier, (10) communication et déplacements du promoteur (<15 %), (11) pertes post-récolte et fluctuation des prix (décote -20 %), (12) amortissement et fonds de roulement. Inclut la règle des 20 % et un tableau de cash-flow.",
      coverKey = "img_maraichage_field",
      assetPdfName = "guide_12_depenses_agricoles.pdf",
      previewPages = listOf(
        "Dépenses 1 à 4 — Urgence hydrique (10 %), transport (+20 %), tâcheronnat et rations ouvriers.",
        "Dépenses 5 à 8 — Gardiennage (5 %), cageots/sacs (+15 %), maintenance (20 %) et phyto d'urgence (+30 %).",
        "Méthodologie — Règle des 20 % en réserve d'urgence et chronologie de cash-flow mensuel.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Eau, transport, main-d'œuvre et rations (1 à 4)",
          content = "Prévoyez une ligne d'urgence hydrique (≥10 % des intrants), une marge de sécurité de 20 % sur le transport bord-champ, l'équivalent de 3 mois de salaire permanent pour les pics de récolte et 15 000–25 000 FCFA/ouvrier/mois pour nourriture et soins de base.",
        ),
        GuideChapter(
          number = 2,
          title = "Sécurité, emballages, matériel et phyto (5 à 8)",
          content = "Affectez ≥5 % au gardiennage et clôture, +15 % de marge sur les cageots/sacs/filets, 20 %/an pour la réparation du petit outillage et une réserve phyto de sauvetage d'environ 30 %.",
        ),
        GuideChapter(
          number = 3,
          title = "Coutumier, suivi, pertes et amortissement (9 à 12)",
          content = "Intégrez l'enveloppe sociale/coutumière, limitez les frais de déplacement personnels à <15 %, appliquez une décote prudente de 20 % sur le rendement théorique et séparez immédiatement capital, amortissement matériel et bénéfice réel.",
        ),
        GuideChapter(
          number = 4,
          title = "La règle des 20 % et le cash-flow mensuel",
          content = "N'investissez jamais 100 % de votre capital au démarrage : conservez 20 % en réserve d'imprévus et suivez vos sorties mois par mois (installation, entretien, récolte, bilan).",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_choisir_culture",
      title = "Comment choisir une culture en fonction de son budget ?",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 50,
      shortDescription = "Comparez les cultures à très petit budget, budget moyen et grand budget pour démarrer sans perdre vos économies.",
      fullDescription = "Guide pratique de 50 pages écrit dans un langage direct par N'dri David pour aligner votre choix de spéculation sur votre capital réel : structure d'un budget (foncier, défrichage, intrants, main-d'œuvre et réserve 20 %), 10 cultures à très petit budget / cycle court (laitue, radis, oignon vert, gombo, piment vert, concombre, chou, menthe, amarante, persil), 10 cultures à budget moyen (tomate, maïs, manioc, igname, arachide, aubergine, pastèque, haricot vert, riz pluvial, soja), 10 cultures à grand budget / rente (cacao, hévéa, palmier à huile, anacarde, mangue, avocat, papaye solo, banane plantain, agrumes, café) et les 5 secrets pour ne pas échouer.",
      coverKey = "img_maraichage_field",
      assetPdfName = "choisir_culture_budget.pdf",
      previewPages = listOf(
        "Chapitre 1 — Décomposer son budget (foncier, défrichage, intrants, main-d'œuvre) et garder 20 %.",
        "Chapitres 2 et 3 — Fiches express de 20 cultures à très petit budget et à budget moyen.",
        "Chapitre 5 — Les secrets pour ne pas échouer : eau, route, taille raisonnable et présence physique.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Comprendre son budget avant de planter",
          content = "Évaluez vos moyens réels avant de louer ou semer : foncier, préparation du terrain, intrants (semences, engrais, soins) et main-d'œuvre. Gardez systématiquement au moins 20 % de réserve.",
        ),
        GuideChapter(
          number = 2,
          title = "Cultures à très petit budget (cycle court)",
          content = "Idéales pour démarrer et générer du cash-flow en moins de 3 mois : laitue, radis, oignon vert (cébette), gombo, piment vert, concombre, chou, menthe, amarante et persil.",
        ),
        GuideChapter(
          number = 3,
          title = "Cultures à budget moyen et grand budget",
          content = "Cycle moyen (3 à 12 mois) : tomate, maïs, manioc, igname, arachide, aubergine, pastèque, haricot vert, riz pluvial et soja. Grand budget / rente : cacao, hévéa, palmier à huile, anacarde, mangue, avocat, papaye solo, plantain, agrumes et café.",
        ),
        GuideChapter(
          number = 4,
          title = "Les secrets de terrain pour sécuriser la réussite",
          content = "L'eau est plus importante que la graine, vérifiez l'état de la route en saison des pluies, commencez petit pour maîtriser la technique, protégez vos parcelles des bêtes et restez présent sur le terrain.",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_questions_terrain",
      title = "Les questions à poser au propriétaire avant de louer",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 27,
      shortDescription = "Checklist juridique et technique pour sécuriser la location d'une parcelle agricole avant de payer.",
      fullDescription = "Guide pratique de 27 pages destiné à protéger votre investissement foncier avant toute mise en culture : (1) vérifier l'identité et les droits réels du propriétaire (accord familial, certificat foncier, absence de litige, présentation au chef du village), (2) analyser l'historique de la parcelle (précédent cultural, désherbants persistants, défrichement vs jachère, inondation), (3) contrôler l'eau, l'accès et le droit de passage (source en saison sèche, motopompe, piste camion/tricycle), (4) fixer le montant, la durée (3–5 ans pour pérennes), le renouvellement et la propriété des arbres, (5) anticiper les conflits de limites, éleveurs et feux de brousse, et (6) rédiger un contrat écrit avec témoins et clauses de force majeure.",
      coverKey = "img_maraichage_field",
      assetPdfName = "questions_proprietaire_terrain.pdf",
      previewPages = listOf(
        "Chapitre 1 — Propriétaire unique ou terre familiale ? Documents, litiges et témoins.",
        "Chapitres 2 et 3 — Historique chimique, inondations, point d'eau en saison sèche et accès camion.",
        "Chapitres 4 à 6 — Durée, reçus signés, couloirs de zébus, contrat écrit et force majeure.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Droits réels du propriétaire et historique du sol",
          content = "Confirmez que toute la famille est informée et d'accord, vérifiez l'absence de litige et présentez-vous au chef du village. Interrogez le propriétaire sur la culture précédente, les herbicides utilisés et le risque d'inondation.",
        ),
        GuideChapter(
          number = 2,
          title = "Eau, accès routier et droit de passage",
          content = "Visitez le point d'eau physique pour vérifier s'il tarit en mars/avril, clarifiez le droit de creuser un puits ou d'installer une motopompe, et testez la praticabilité de la piste pour camion ou tricycle en saison pluvieuse.",
        ),
        GuideChapter(
          number = 3,
          title = "Règles financières, durée et voisinage",
          content = "Fixez le prix exact par écrit avec reçu signé et daté à chaque versement (minimum 3 à 5 ans pour les cultures semi-pérennes). Vérifiez les limites avec les voisins, les couloirs de zébus et les pratiques de brûlis.",
        ),
        GuideChapter(
          number = 4,
          title = "Contrat écrit et témoins indispensables",
          content = "Rédigez un acte simple signé par vous, le propriétaire, le chef de famille et deux témoins sérieux (chefferie/notable), incluant les dispositions en cas de force majeure.",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_terrain_adapte",
      title = "Comment savoir si un terrain est adapté à l'agriculture ?",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 18,
      shortDescription = "Diagnostic agronomique de terrain : plantes indicatrices, test du boudin, infiltration, pH et drainage.",
      fullDescription = "Guide de diagnostic agronomique de 18 pages pour évaluer une parcelle avant d'investir dans les semences et engrais : observation de la végétation spontanée (plantes bio-indicatrices de fertilité vs sols compactés/acides/lessivés), texture sable/argile/limon et Test du Boudin, couleur et odeur du sol (humifère noir/brun, ferrallitique rouge, lessivé gris), pente, érosion et ensoleillement, eau et drainage, tests pratiques à faire soi-même (trou d'infiltration 30 × 30 cm et kit pH 6–7), ainsi que l'historique cultural et résidus chimiques.",
      coverKey = "img_maraichage_field",
      assetPdfName = "terrain_adapte_agriculture.pdf",
      previewPages = listOf(
        "Chapitre 1 — Lire les plantes bio-indicatrices (sols riches vs chiendent, oseille sauvage, ajoncs).",
        "Chapitres 2 et 3 — Test du Boudin (sable, argile, limon), couleur et odeur de la terre.",
        "Chapitre 6 — Tests terrain simples : test du trou 30 × 30 cm et mesure du pH (6–7).",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Végétation spontanée, couleur et odeur",
          content = "De grandes herbes vertes et fougères annoncent un sol riche ; chiendent ou oseille sauvage alertent sur la compaction ou l'acidité. Un sol noir/brun à odeur d'humus est fertile, tandis qu'un sol grisâtre ou à mauvaise odeur indique un asphyxie.",
        ),
        GuideChapter(
          number = 2,
          title = "Texture du sol et Test du Boudin",
          content = "Malaxez une poignée de terre humide en crayon : s'il casse net, c'est du sable (filtrant) ; s'il se courbe en cercle, c'est de l'argile (lourde) ; s'il tient tout en se fendillant légèrement, c'est un sol limoneux équilibré.",
        ),
        GuideChapter(
          number = 3,
          title = "Pente, soleil, hydrologie et drainage",
          content = "Évitez les fortes pentes non protégées et l'ombrage excessif pour les cultures de soleil (tomate, piment, maïs). Assurez-vous à la fois d'une source d'eau pérenne et de l'absence de flaques stagnantes après la pluie.",
        ),
        GuideChapter(
          number = 4,
          title = "Tests rapides sur place et historique",
          content = "Creusez un trou de 30 × 30 cm rempli d'eau pour évaluer l'infiltration (trop rapide vs >24 h), vérifiez le pH (idéal entre 6 et 7) et contrôlez l'absence de monoculture répétée ou de résidus de désherbants persistants.",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_trouver_acheteurs",
      title = "Comment trouver des acheteurs pour sa production agricole",
      author = "N'dri David (DAVAGRO)",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 18,
      shortDescription = "Planifier selon le marché, aborder les grossistes et HORECA, vendre en direct et sécuriser ses paiements.",
      fullDescription = "Guide stratégique et commercial de 18 pages pour écouler vos récoltes sans brader dans l'urgence : (1) planifier la production selon le marché (étude terrain, contre-saison, carnet de bord des prix), (2) travailler avec les grands marchés régionaux, doyenne/chefs de marché et maîtriser calibrage et tri, (3) aborder supermarchés, hôtels et restaurants (HORECA), (4) rejoindre une coopérative et signer des contrats d'agriculture contractuelle, (5) vente directe et réseaux sociaux (circuits courts, WhatsApp/Facebook/TikTok), et (6) négocier au-dessus du prix de revient et éviter les impayés (acompte ≥50 %, solde au chargement).",
      coverKey = "img_maraichage_field",
      assetPdfName = "trouver_acheteurs_production.pdf",
      previewPages = listOf(
        "Chapitre 1 — Étude de marché de terrain, calendrier de contre-saison et carnet des prix.",
        "Chapitres 2 et 3 — Grossistes, chefs de marché, calibrage et exigences HORECA / supermarchés.",
        "Chapitre 6 — Négocier au juste prix et sécuriser ses paiements (acompte ≥ 50 %).",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Planifier la production en fonction du marché",
          content = "Cultivez ce que le marché réclame en période de rareté (contre-saison irriguée). Interrogez les grossistes avant de semer et tenez un carnet de bord mensuel des prix.",
        ),
        GuideChapter(
          number = 2,
          title = "Marchés de gros et clientèle HORECA",
          content = "Rencontrez les doyennes et chefs des grands marchés régionaux avant la récolte, respectez le tri et le calibrage. Pour supermarchés, hôtels et restaurants, préparez échantillons propres, facturation et ponctualité stricte.",
        ),
        GuideChapter(
          number = 3,
          title = "Coopératives, contrats et vente directe",
          content = "Regroupez-vous en coopérative pour atteindre les volumes demandés et lisez chaque clause des contrats de culture. Complétez avec les circuits courts à la ferme et la présentation régulière de vos récoltes sur WhatsApp, Facebook et TikTok.",
        ),
        GuideChapter(
          number = 4,
          title = "Négocier, fidéliser et éviter les impayés",
          content = "Connaissez votre coût de revient au kilo pour ne jamais vendre à perte. Refuser les crédits non sécurisés : exigez au moins 50 % d'acompte à la commande et le solde comptant au chargement du camion.",
        ),
      ),
      reviews = emptyList(),
    ),
    GuideItem(
      id = "manuel_maraich_regions_ci",
      title = "Profil agro-pédologique et climatique des 31 régions de CI",
      author = "AgriCI — Étude Côte d'Ivoire",
      category = "Cultures maraîchères",
      format = "Vitrine PDF",
      priceFcfa = 0,
      freeGuide = false,
      rating = 5.0f,
      reviewCount = 0,
      pageCount = 19,
      shortDescription = "Analyse des climats, sols dominants, pluviométries, cultures phares et contraintes des 31 régions et 2 districts autonomes.",
      fullDescription = "Étude intégrale de 19 pages dressant le profil agro-pédologique et climatique de toute la Côte d'Ivoire : typologie des 4 grands climats (Attiéen, Baouléen, Soudanais, Guinée forestier) et 3 grands types de sols (ferrallitiques, ferrugineux tropicaux, hydromorphes/minéraux bruts), fiche détaillée pour les 12 districts (Savanes, Denguélé, Zanzan, Woroba, Vallée du Bandama, Lacs, Sassandra-Marahoué, Montagnes, Bas-Sassandra, Lagunes, Comoé) et les 2 districts autonomes (Abidjan, Yamoussoukro), plus enjeux d'acidification, d'érosion, d'adaptation climatique et tableau récapitulatif global.",
      coverKey = "img_maraichage_field",
      assetPdfName = "regions_agricoles_cote_divoire.pdf",
      previewPages = listOf(
        "Partie 1 — Les 4 grands climats ivoiriens et la répartition des sols (ferrallitiques, ferrugineux, hydromorphes).",
        "Parties 2 à 6 — Fiches complètes des districts et régions (pluviométrie, sols, cultures, contraintes).",
        "Conclusion — Acidification, érosion, adaptation climatique et tableau récapitulatif global.",
      ),
      chapters = listOf(
        GuideChapter(
          number = 1,
          title = "Typologie des climats et sols de Côte d'Ivoire",
          content = "Climats Attiéen (Sud littoral, 1 500–2 000+ mm), Baouléen (Centre, 1 100–1 500 mm), Soudanais (Nord, 900–1 200 mm avec harmattan) et Montagne (Ouest, >2 000 mm). Sols ferrallitiques acides au Sud/Ouest, ferrugineux tropicaux au Nord et hydromorphes dans les bas-fonds.",
        ),
        GuideChapter(
          number = 2,
          title = "Zones Nord et Centre",
          content = "Savanes, Denguélé, Zanzan, Woroba, Vallée du Bandama et Lacs : pluviométrie, cultures phares (anacarde, coton, mangue, igname, riz, maïs, maraîchage périurbain), contraintes d'harmattan et recommandations d'aménagement de bas-fonds et d'irrigation.",
        ),
        GuideChapter(
          number = 3,
          title = "Zones Ouest, Sud et Districts autonomes",
          content = "Sassandra-Marahoué, Montagnes, Bas-Sassandra, Lagunes, Comoé, Abidjan et Yamoussoukro : sols ferrallitiques et sables tertiaires, cultures de rente et maraîchage intensif périurbain, gestion de l'acidité et lutte anti-érosive.",
        ),
        GuideChapter(
          number = 4,
          title = "Enjeux d'avenir et tableau global",
          content = "Chaulage et matière organique face à l'acidification, agroécologie contre l'érosion ferrugineuse, petite irrigation contre les poches de sécheresse, et tableau comparatif synthétique des grandes zones agro-écologiques.",
        ),
      ),
      reviews = emptyList(),
    ),
  )

  val starterVerifiedAuthorIds: Set<String> = emptySet()

  val starterPosts: List<CommunityPost> = emptyList()

  val starterComments: Map<String, List<PostComment>> = emptyMap()

  val starterMemberNotifications: List<Pair<String, String>> = emptyList()
}
