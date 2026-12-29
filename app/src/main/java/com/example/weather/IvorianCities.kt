package com.example.weather

import java.text.Normalizer

/**
 * Catalogue exhaustif des villes, chefs-lieux de régions, départements,
 * communes d'Abidjan et grandes localités agricoles de la Côte d'Ivoire.
 * Coordonnées géographiques (latitude, longitude) en degrés décimaux.
 */
val ALL_IVORIAN_CITIES: List<AgroWeatherCity> = listOf(
  // District Autonome d'Abidjan & communes
  AgroWeatherCity("Abidjan", "District d'Abidjan", 5.3600, -4.0083),
  AgroWeatherCity("Abobo", "District d'Abidjan", 5.4161, -4.0159),
  AgroWeatherCity("Adjamé", "District d'Abidjan", 5.3526, -4.0235),
  AgroWeatherCity("Anyama", "District d'Abidjan", 5.4946, -4.0518),
  AgroWeatherCity("Attécoubé", "District d'Abidjan", 5.3358, -4.0419),
  AgroWeatherCity("Bingerville", "District d'Abidjan", 5.3558, -3.8854),
  AgroWeatherCity("Cocody", "District d'Abidjan", 5.3599, -3.9870),
  AgroWeatherCity("Koumassi", "District d'Abidjan", 5.2946, -3.9502),
  AgroWeatherCity("Marcory", "District d'Abidjan", 5.3025, -3.9817),
  AgroWeatherCity("Plateau", "District d'Abidjan", 5.3239, -4.0217),
  AgroWeatherCity("Port-Bouët", "District d'Abidjan", 5.2572, -3.9565),
  AgroWeatherCity("Songon", "District d'Abidjan", 5.3167, -4.2500),
  AgroWeatherCity("Treichville", "District d'Abidjan", 5.2992, -4.0014),
  AgroWeatherCity("Yopougon", "District d'Abidjan", 5.3364, -4.0725),

  // District Autonome de Yamoussoukro
  AgroWeatherCity("Yamoussoukro", "District de Yamoussoukro", 6.8276, -5.2893),
  AgroWeatherCity("Attiégouakro", "District de Yamoussoukro", 6.7667, -5.1167),

  // Agnéby-Tiassa (Lagunes)
  AgroWeatherCity("Agboville", "Agnéby-Tiassa", 5.9280, -4.2132),
  AgroWeatherCity("Azaguié", "Agnéby-Tiassa", 5.6333, -4.0833),
  AgroWeatherCity("Rubino", "Agnéby-Tiassa", 6.0667, -4.3000),
  AgroWeatherCity("Sikensi", "Agnéby-Tiassa", 5.6761, -4.5756),
  AgroWeatherCity("Taabo", "Agnéby-Tiassa", 6.2167, -5.1333),
  AgroWeatherCity("Tiassalé", "Agnéby-Tiassa", 5.8984, -4.8229),

  // Bafing (Woroba)
  AgroWeatherCity("Touba", "Bafing", 8.2833, -7.6833),
  AgroWeatherCity("Koro", "Bafing", 8.5500, -7.4667),
  AgroWeatherCity("Ouaninou", "Bafing", 8.2333, -7.8667),

  // Bagoué (Savanes)
  AgroWeatherCity("Boundiali", "Bagoué", 9.5217, -6.4869),
  AgroWeatherCity("Kouto", "Bagoué", 9.8833, -6.4167),
  AgroWeatherCity("Tengréla", "Bagoué", 10.4812, -6.4069),

  // Bélier (Lacs)
  AgroWeatherCity("Toumodi", "Bélier", 6.5572, -5.0176),
  AgroWeatherCity("Didiévi", "Bélier", 7.1167, -4.9000),
  AgroWeatherCity("Djékanou", "Bélier", 6.5333, -5.1333),
  AgroWeatherCity("Tiébissou", "Bélier", 7.1578, -5.2248),

  // Béré (Woroba)
  AgroWeatherCity("Mankono", "Béré", 8.0586, -6.1897),
  AgroWeatherCity("Dianra", "Béré", 8.7500, -6.2500),
  AgroWeatherCity("Kounahiri", "Béré", 7.7833, -5.8167),

  // Bounkani (Zanzan)
  AgroWeatherCity("Bouna", "Bounkani", 9.2693, -2.9951),
  AgroWeatherCity("Doropo", "Bounkani", 9.8167, -3.3500),
  AgroWeatherCity("Nassian", "Bounkani", 8.4500, -3.4667),
  AgroWeatherCity("Téhini", "Bounkani", 9.6000, -3.6500),

  // Cavally (Montagnes)
  AgroWeatherCity("Guiglo", "Cavally", 6.5437, -7.4935),
  AgroWeatherCity("Bloléquin", "Cavally", 6.5667, -8.0000),
  AgroWeatherCity("Taï", "Cavally", 5.8667, -7.4500),
  AgroWeatherCity("Toulepleu", "Cavally", 6.5833, -8.4167),

  // Folon (Denguélé)
  AgroWeatherCity("Minignan", "Folon", 9.9971, -7.8390),
  AgroWeatherCity("Kaniasso", "Folon", 9.8167, -7.5167),

  // Gbêkê (Vallée du Bandama)
  AgroWeatherCity("Bouaké", "Gbêkê", 7.6939, -5.0303),
  AgroWeatherCity("Béoumi", "Gbêkê", 7.6740, -5.5808),
  AgroWeatherCity("Botro", "Gbêkê", 7.8500, -5.3167),
  AgroWeatherCity("Sakassou", "Gbêkê", 7.4546, -5.2926),

  // Gbôklé (Bas-Sassandra)
  AgroWeatherCity("Sassandra", "Gbôklé", 4.9538, -6.0853),
  AgroWeatherCity("Fresco", "Gbôklé", 5.0833, -5.5667),

  // Gôh (Gôh-Djiboua)
  AgroWeatherCity("Gagnoa", "Gôh", 6.1319, -5.9506),
  AgroWeatherCity("Oumé", "Gôh", 6.3831, -5.4176),

  // Gontougo (Zanzan)
  AgroWeatherCity("Bondoukou", "Gontougo", 8.0402, -2.8000),
  AgroWeatherCity("Koun-Fao", "Gontougo", 7.4833, -3.2500),
  AgroWeatherCity("Sandégué", "Gontougo", 7.9500, -3.5833),
  AgroWeatherCity("Tanda", "Gontougo", 7.8034, -3.1683),
  AgroWeatherCity("Transua", "Gontougo", 7.5667, -3.0000),

  // Grands-Ponts (Lagunes)
  AgroWeatherCity("Dabou", "Grands-Ponts", 5.3256, -4.3768),
  AgroWeatherCity("Grand-Lahou", "Grands-Ponts", 5.1349, -5.0241),
  AgroWeatherCity("Jacqueville", "Grands-Ponts", 5.2052, -4.4147),

  // Guémon (Montagnes)
  AgroWeatherCity("Duékoué", "Guémon", 6.7420, -7.3492),
  AgroWeatherCity("Bangolo", "Guémon", 7.0123, -7.4864),
  AgroWeatherCity("Facobly", "Guémon", 7.3667, -7.3833),
  AgroWeatherCity("Kouibly", "Guémon", 7.2500, -7.2333),

  // Hambol (Vallée du Bandama)
  AgroWeatherCity("Katiola", "Hambol", 8.1373, -5.1009),
  AgroWeatherCity("Dabakala", "Hambol", 8.3632, -4.4286),
  AgroWeatherCity("Niakaramandougou", "Hambol", 8.6500, -5.2833),

  // Haut-Sassandra (Sassandra-Marahoué)
  AgroWeatherCity("Daloa", "Haut-Sassandra", 6.8774, -6.4502),
  AgroWeatherCity("Issia", "Haut-Sassandra", 6.4922, -6.5856),
  AgroWeatherCity("Vavoua", "Haut-Sassandra", 7.3819, -6.4778),
  AgroWeatherCity("Zoukougbeu", "Haut-Sassandra", 6.7667, -6.8667),

  // Iffou (Lacs)
  AgroWeatherCity("Daoukro", "Iffou", 7.0591, -3.9631),
  AgroWeatherCity("M'Bahiakro", "Iffou", 7.4569, -4.3401),
  AgroWeatherCity("Ouellé", "Iffou", 7.3000, -4.0167),
  AgroWeatherCity("Prikro", "Iffou", 7.6500, -3.9833),

  // Indénié-Djuablin (Comoé)
  AgroWeatherCity("Abengourou", "Indénié-Djuablin", 6.7297, -3.4964),
  AgroWeatherCity("Agnibilékrou", "Indénié-Djuablin", 7.1311, -3.2041),
  AgroWeatherCity("Bettié", "Indénié-Djuablin", 6.0833, -3.4167),

  // Kabadougou (Denguélé)
  AgroWeatherCity("Odienné", "Kabadougou", 9.5051, -7.5643),
  AgroWeatherCity("Gbéléban", "Kabadougou", 9.6000, -8.1333),
  AgroWeatherCity("Madinani", "Kabadougou", 9.6167, -6.9500),
  AgroWeatherCity("Samatiguila", "Kabadougou", 9.8167, -7.5667),
  AgroWeatherCity("Séguélon", "Kabadougou", 9.3500, -7.1167),

  // La Mé (Lagunes)
  AgroWeatherCity("Adzopé", "La Mé", 6.1069, -3.8619),
  AgroWeatherCity("Akoupé", "La Mé", 6.3842, -3.8876),
  AgroWeatherCity("Alépé", "La Mé", 5.5004, -3.6631),
  AgroWeatherCity("Yakassé-Attobrou", "La Mé", 6.1833, -3.6500),

  // Lôh-Djiboua (Gôh-Djiboua)
  AgroWeatherCity("Divo", "Lôh-Djiboua", 5.8374, -5.3572),
  AgroWeatherCity("Guitry", "Lôh-Djiboua", 5.5167, -5.2333),
  AgroWeatherCity("Lakota", "Lôh-Djiboua", 5.8475, -5.6820),
  AgroWeatherCity("Hiré", "Lôh-Djiboua", 6.1833, -5.2833),

  // Marahoué (Sassandra-Marahoué)
  AgroWeatherCity("Bouaflé", "Marahoué", 6.9904, -5.7442),
  AgroWeatherCity("Bonon", "Marahoué", 6.9333, -6.0500),
  AgroWeatherCity("Gohitafla", "Marahoué", 7.4833, -5.8833),
  AgroWeatherCity("Sinfra", "Marahoué", 6.6210, -5.9114),
  AgroWeatherCity("Zuénoula", "Marahoué", 7.4293, -6.0431),

  // Moronou (Lacs)
  AgroWeatherCity("Bongouanou", "Moronou", 6.6518, -4.2041),
  AgroWeatherCity("Arrah", "Moronou", 6.6734, -3.9694),
  AgroWeatherCity("M'Batto", "Moronou", 6.4667, -4.3667),

  // Nawa (Bas-Sassandra)
  AgroWeatherCity("Soubré", "Nawa", 5.7856, -6.6084),
  AgroWeatherCity("Buyo", "Nawa", 6.2667, -7.0667),
  AgroWeatherCity("Guéyo", "Nawa", 5.6833, -6.0667),
  AgroWeatherCity("Méagui", "Nawa", 5.4000, -6.5500),

  // N'Zi (Lacs)
  AgroWeatherCity("Dimbokro", "N'Zi", 6.6468, -4.7052),
  AgroWeatherCity("Bocanda", "N'Zi", 7.0626, -4.4995),
  AgroWeatherCity("Kouassi-Kouassikro", "N'Zi", 7.3167, -4.7000),

  // Poro (Savanes)
  AgroWeatherCity("Korhogo", "Poro", 9.4580, -5.6296),
  AgroWeatherCity("Dikodougou", "Poro", 9.0667, -5.7667),
  AgroWeatherCity("M'Bengué", "Poro", 10.0000, -5.9000),
  AgroWeatherCity("Sinématiali", "Poro", 9.5833, -5.3833),

  // San-Pédro (Bas-Sassandra)
  AgroWeatherCity("San-Pédro", "San-Pédro", 4.7485, -6.6363),
  AgroWeatherCity("Grand-Béréby", "San-Pédro", 4.6500, -6.9167),
  AgroWeatherCity("Tabou", "San-Pédro", 4.4230, -7.3528),

  // Sud-Comoé (Comoé)
  AgroWeatherCity("Aboisso", "Sud-Comoé", 5.4678, -3.2071),
  AgroWeatherCity("Adiaké", "Sud-Comoé", 5.2863, -3.3040),
  AgroWeatherCity("Ayamé", "Sud-Comoé", 5.6052, -3.1571),
  AgroWeatherCity("Bonoua", "Sud-Comoé", 5.2725, -3.5962),
  AgroWeatherCity("Grand-Bassam", "Sud-Comoé", 5.2118, -3.7388),
  AgroWeatherCity("Tiapoum", "Sud-Comoé", 5.1333, -3.0167),

  // Tchologo (Savanes)
  AgroWeatherCity("Ferkessédougou", "Tchologo", 9.5928, -5.1945),
  AgroWeatherCity("Kong", "Tchologo", 9.1506, -4.6103),
  AgroWeatherCity("Ouangolodougou", "Tchologo", 9.9667, -5.1500),

  // Tonkpi (Montagnes)
  AgroWeatherCity("Man", "Tonkpi", 7.4125, -7.5538),
  AgroWeatherCity("Biankouma", "Tonkpi", 7.7391, -7.6138),
  AgroWeatherCity("Danané", "Tonkpi", 7.2596, -8.1550),
  AgroWeatherCity("Sipilou", "Tonkpi", 7.8667, -8.1000),
  AgroWeatherCity("Zouan-Hounien", "Tonkpi", 6.9167, -8.2167),

  // Worodougou (Woroba)
  AgroWeatherCity("Séguéla", "Worodougou", 7.9611, -6.6731),
  AgroWeatherCity("Kani", "Worodougou", 8.4833, -6.6000),

  // Autres pôles agricoles et sous-préfectures de Côte d'Ivoire
  AgroWeatherCity("Anoumaba", "Moronou", 6.3833, -4.4167),
  AgroWeatherCity("Assinie", "Sud-Comoé", 5.1389, -3.2856),
  AgroWeatherCity("Assuéfry", "Gontougo", 7.8000, -3.0500),
  AgroWeatherCity("Bayota", "Gôh", 6.2333, -5.8500),
  AgroWeatherCity("Bécédi-Brignan", "La Mé", 5.9500, -3.7667),
  AgroWeatherCity("Bodo", "Agnéby-Tiassa", 5.8333, -4.6833),
  AgroWeatherCity("Bonguera", "Moronou", 6.6667, -4.1667),
  AgroWeatherCity("Bouadikro", "N'Zi", 6.5500, -4.7500),
  AgroWeatherCity("Bouandougou", "Béré", 8.0167, -6.4833),
  AgroWeatherCity("Daboyo", "Nawa", 5.5667, -6.7167),
  AgroWeatherCity("Diégonéfla", "Gôh", 6.2167, -5.5833),
  AgroWeatherCity("Diarabana", "Worodougou", 8.0833, -6.8333),
  AgroWeatherCity("Fronan", "Hambol", 8.1833, -5.1667),
  AgroWeatherCity("Gabiadji", "San-Pédro", 5.0167, -6.5833),
  AgroWeatherCity("Gohouo-Zagna", "Guémon", 6.9000, -7.4500),
  AgroWeatherCity("Gonaté", "Haut-Sassandra", 6.8167, -6.3000),
  AgroWeatherCity("Grabo", "San-Pédro", 4.9167, -7.5000),
  AgroWeatherCity("Grégbeu", "Haut-Sassandra", 6.7500, -6.6833),
  AgroWeatherCity("Guibéroua", "Gôh", 6.2333, -6.1667),
  AgroWeatherCity("Kétro-Bassam", "Béré", 8.2167, -6.0833),
  AgroWeatherCity("Koonan", "Bafing", 8.1667, -7.9000),
  AgroWeatherCity("Kossou", "Bélier", 7.0333, -5.4667),
  AgroWeatherCity("Kouassi-Datékro", "Gontougo", 7.5000, -3.5667),
  AgroWeatherCity("Logoualé", "Tonkpi", 7.2167, -7.5167),
  AgroWeatherCity("Lopou", "Grands-Ponts", 5.3833, -4.4667),
  AgroWeatherCity("Maféré", "Sud-Comoé", 5.4167, -3.0333),
  AgroWeatherCity("Mahapleu", "Tonkpi", 7.1167, -7.8333),
  AgroWeatherCity("Morokro", "Agnéby-Tiassa", 5.9500, -4.6000),
  AgroWeatherCity("N'Douci", "Agnéby-Tiassa", 5.8628, -4.7603),
  AgroWeatherCity("Niablé", "Indénié-Djuablin", 6.6667, -3.2667),
  AgroWeatherCity("Ouragahio", "Gôh", 6.3167, -5.9333),
  AgroWeatherCity("Oupoyo", "Nawa", 5.6667, -6.4833),
  AgroWeatherCity("Pakouabo", "Marahoué", 7.1333, -5.7500),
  AgroWeatherCity("Pinhou", "Cavally", 6.5333, -7.4000),
  AgroWeatherCity("Raviart", "Bélier", 7.2500, -4.8333),
  AgroWeatherCity("Sangouiné", "Tonkpi", 7.3000, -7.8000),
  AgroWeatherCity("Séitifla", "Haut-Sassandra", 7.2000, -6.4667),
  AgroWeatherCity("Sifié", "Worodougou", 7.8667, -6.9167),
  AgroWeatherCity("Sirasso", "Poro", 9.2167, -5.7833),
  AgroWeatherCity("Tanguélan", "Indénié-Djuablin", 7.3500, -3.2500),
  AgroWeatherCity("Tié-N'Diékro", "Bélier", 7.3833, -4.7500),
  AgroWeatherCity("Tiémé", "Kabadougou", 9.4833, -7.2333),
  AgroWeatherCity("Tioroniaradougou", "Poro", 9.3333, -5.7167),
  AgroWeatherCity("Toupah", "Grands-Ponts", 5.3333, -4.5500),
  AgroWeatherCity("Yabayo", "Nawa", 5.9500, -6.6167),
  AgroWeatherCity("Yéalé", "Tonkpi", 7.5167, -8.4333),
  AgroWeatherCity("Zagne", "Cavally", 6.2333, -7.5000),
  AgroWeatherCity("Zikisso", "Lôh-Djiboua", 6.0833, -5.5833),
  AgroWeatherCity("Zou", "Guémon", 6.9500, -7.2833),
).distinctBy { normalizeCityText(it.name) }

val IVORIAN_CITY_REGIONS: List<String> by lazy {
  ALL_IVORIAN_CITIES.map { it.region }.distinct().sorted()
}

fun normalizeCityText(input: String): String {
  val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
  return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    .replace("'", "")
    .replace("-", " ")
    .replace(Regex("\\s+"), " ")
    .trim()
}
