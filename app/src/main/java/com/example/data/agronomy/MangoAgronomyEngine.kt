package com.example.data.agronomy

import com.example.data.model.AppLanguage
import com.example.data.model.MangoWeatherData
import com.example.data.model.NashikTaluka
import kotlin.math.roundToInt

data class FertilizerRecommendationOutput(
    val nutrientSummary: String,
    val fertilizerOptions: String,
    val applicationTiming: String,
    val applicationMethod: String,
    val precautions: String
)

data class MangoPesticideProduct(
    val id: String,
    val pestOrDiseaseEn: String,
    val pestOrDiseaseMr: String,
    val pestOrDiseaseHi: String,
    val productName: String,
    val labelDosage: Double,
    val dosageUnit: String,
    val minSafeDosage: Double,
    val maxSafeDosage: Double,
    val precautionsEn: String,
    val precautionsMr: String,
    val precautionsHi: String,
    val ppeEn: String,
    val ppeMr: String,
    val ppeHi: String
) {
    fun pestName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> pestOrDiseaseEn
        AppLanguage.MARATHI -> pestOrDiseaseMr
        AppLanguage.HINDI -> pestOrDiseaseHi
    }

    fun precautions(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> precautionsEn
        AppLanguage.MARATHI -> precautionsMr
        AppLanguage.HINDI -> precautionsHi
    }

    fun ppe(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> ppeEn
        AppLanguage.MARATHI -> ppeMr
        AppLanguage.HINDI -> ppeHi
    }
}

data class PesticideCalculationOutput(
    val requiredPesticideAmount: Double,
    val requiredPesticideUnit: String,
    val requiredWaterLiters: Double,
    val explanation: String,
    val precautions: String,
    val ppe: String,
    val dosageWarning: String?
)

data class MangoWeatherAlert(
    val title: String,
    val detail: String,
    val isHighRisk: Boolean
)

object MangoAgronomyEngine {

    val nashikTalukas: List<NashikTaluka> = listOf(
        NashikTaluka("Nashik", "नाशिक", "नासिक", 19.9975, 73.7898),
        NashikTaluka("Niphad", "निफाड", "निफाड", 20.0771, 74.1046),
        NashikTaluka("Dindori", "दिंडोरी", "दिंडोरी", 20.2036, 73.8396),
        NashikTaluka("Sinnar", "सिन्नर", "सिन्नर", 19.8450, 73.9985),
        NashikTaluka("Igatpuri", "इगतपुरी", "इगतपुरी", 19.6967, 73.5626),
        NashikTaluka("Malegaon", "मालेगाव", "मालेगांव", 20.5579, 74.5089),
        NashikTaluka("Satana (Baglan)", "सटाणा (बागलाण)", "सटाणा (बागलाण)", 20.5944, 74.2055),
        NashikTaluka("Yeola", "येवला", "येवला", 20.0422, 74.4892)
    )

    val mangoVarieties: List<String> = listOf(
        "Kesar",
        "Alphonso (Hapus)",
        "Rajapuri",
        "Totapuri",
        "Dasheri",
        "Langra",
        "Ratna"
    )

    val soilTypes: List<String> = listOf(
        "Medium Black",
        "Red Lateritic",
        "Alluvial Loam",
        "Shallow Basaltic"
    )

    val growthStages: List<String> = listOf(
        "Vegetative growth",
        "Flowering",
        "Fruit setting",
        "Fruit development",
        "Harvesting",
        "Post-harvest"
    )

    val soilTestOptions: List<String> = listOf(
        "Not Tested",
        "Low NPK",
        "Medium NPK (Balanced)",
        "High Nitrogen / Low Potash"
    )

    val verifiedPesticideProducts: List<MangoPesticideProduct> = listOf(
        MangoPesticideProduct(
            id = "coc_anthracnose",
            pestOrDiseaseEn = "Mango Anthracnose / Dieback",
            pestOrDiseaseMr = "करपा (Anthracnose) / फांदी मर",
            pestOrDiseaseHi = "एंथ्रेक्नोज / डाईबैक",
            productName = "Copper Oxychloride 50% WP",
            labelDosage = 2.5,
            dosageUnit = "g/L",
            minSafeDosage = 2.0,
            maxSafeDosage = 3.0,
            precautionsEn = "Spray uniformly on leaves and twigs during dry weather. Do not mix with alkaline solutions or unverified pesticides. Observe 14-day pre-harvest interval.",
            precautionsMr = "कोरड्या हवामानात पाने आणि फांद्यांवर समप्रमाणात फवारणी करा. इतर अनावश्यक रसायनांत मिसळू नका. काढणीपूर्वी १४ दिवस फवारणी थांबवा.",
            precautionsHi = "सूखे मौसम में पत्तियों और टहनियों पर समान रूप से छिड़काव करें। अवांछित रसायनों में न मिलाएं। तुड़ाई से 14 दिन पहले छिड़काव बंद करें।",
            ppeEn = "Nitrile gloves, N95/dust respirator mask, protective goggles, full-sleeve shirt, waterproof boots.",
            ppeMr = "रबरचे हातमोजे, मास्क, संरक्षण चष्मा, पूर्ण बाह्यांचे कपडे आणि बूट वापरा.",
            ppeHi = "रबर के दस्ताने, मास्क, सुरक्षा चश्मा, पूरी बाजू के कपड़े और जूते पहनें।"
        ),
        MangoPesticideProduct(
            id = "carbendazim_anthracnose",
            pestOrDiseaseEn = "Mango Anthracnose",
            pestOrDiseaseMr = "आंबा करपा (Anthracnose)",
            pestOrDiseaseHi = "आम एंथ्रेक्नोज",
            productName = "Carbendazim 50% WP",
            labelDosage = 1.0,
            dosageUnit = "g/L",
            minSafeDosage = 1.0,
            maxSafeDosage = 1.0,
            precautionsEn = "Apply preventively at panicle emergence or post-rain. Avoid repeated consecutive sprays of same mode of action; rotate with Copper Oxychloride.",
            precautionsMr = "मोहोर फुटताना किंवा पावसानंतर प्रतिबंधात्मक फवारणी करा. सतत एकच बुरशीनाशक वापरू नका; आलटून पालटून वापरा.",
            precautionsHi = "बौर निकलते समय या बारिश के बाद छिड़काव करें। लगातार एक ही फफूंदनाशी न दोहराएं।",
            ppeEn = "Chemical-resistant gloves, respirator mask, eye protection, apron.",
            ppeMr = "रासायनिक हातमोजे, मास्क, चष्मा व अ‍ॅप्रन वापरा.",
            ppeHi = "रासायनिक दस्ताने, मास्क, चश्मा और एप्रन का उपयोग करें।"
        ),
        MangoPesticideProduct(
            id = "sulphur_mildew",
            pestOrDiseaseEn = "Powdery Mildew",
            pestOrDiseaseMr = "भुरी रोग (Powdery Mildew)",
            pestOrDiseaseHi = "चूर्णिल आसिता (पाउडरी मिल्ड्यू)",
            productName = "Wettable Sulphur 80% WP",
            labelDosage = 2.0,
            dosageUnit = "g/L",
            minSafeDosage = 2.0,
            maxSafeDosage = 2.5,
            precautionsEn = "Do NOT spray when ambient temperature exceeds 32°C to avoid leaf/blossom scorching. Spray early morning or late afternoon.",
            precautionsMr = "तापमान ३२°C पेक्षा जास्त असताना फवारणी टाळा (पाने/मोहोर करपू शकतात). सकाळी लवकर किंवा संध्याकाळी फवारणी करा.",
            precautionsHi = "32°C से अधिक तापमान में छिड़काव न करें अन्यथा बौर झुलस सकता है। सुबह या शाम छिड़काव करें।",
            ppeEn = "Dust mask, eye goggles, full sleeves, gloves.",
            ppeMr = "मास्क, डोळ्यांचा चष्मा, पूर्ण बाह्यांचे कपडे व हातमोजे.",
            ppeHi = "मास्क, चश्मा, पूरी बाजू के कपड़े और दस्ताने।"
        ),
        MangoPesticideProduct(
            id = "hexaconazole_mildew",
            pestOrDiseaseEn = "Powdery Mildew",
            pestOrDiseaseMr = "भुरी रोग (Powdery Mildew)",
            pestOrDiseaseHi = "चूर्णिल आसिता (पाउडरी मिल्ड्यू)",
            productName = "Hexaconazole 5% EC",
            labelDosage = 1.0,
            dosageUnit = "ml/L",
            minSafeDosage = 0.5,
            maxSafeDosage = 1.0,
            precautionsEn = "Spray at first sign of white powdery coating on panicles. Avoid spraying during peak honeybee foraging hours (9 AM - 2 PM).",
            precautionsMr = "मोहोरावर पांढरी भुकटी दिसताच फवारणी करा. मधमाश्यांच्या कार्यकाळात (सकाळी ९ ते दुपारी २) फवारणी टाळा.",
            precautionsHi = "बौर पर सफेद पाउडर दिखते ही छिड़काव करें। मधुमक्खियों के समय (सुबह 9 से दोपहर 2 बजे) छिड़काव न करें।",
            ppeEn = "Nitrile gloves, mask, safety goggles, protective clothing.",
            ppeMr = "हातमोजे, मास्क, चष्मा व संरक्षक कपडे.",
            ppeHi = "दस्ताने, मास्क, चश्मा और सुरक्षात्मक कपड़े।"
        ),
        MangoPesticideProduct(
            id = "imidacloprid_hopper",
            pestOrDiseaseEn = "Mango Hopper / Thrips",
            pestOrDiseaseMr = "आंबा तुडतुडे / फुलकिडे",
            pestOrDiseaseHi = "आम का फुदका (हॉपर) / थ्रिप्स",
            productName = "Imidacloprid 17.8% SL",
            labelDosage = 0.3,
            dosageUnit = "ml/L",
            minSafeDosage = 0.25,
            maxSafeDosage = 0.4,
            precautionsEn = "CRITICAL: Avoid spraying during full bloom to protect pollinators (honeybees). Target tree trunk bark & young shoots before flower opening or after fruit set.",
            precautionsMr = "महत्त्वाचे: मधमाश्यांच्या संरक्षणासाठी पूर्ण फुलोऱ्यात फवारणी करू नका. कळी अवस्थेत किंवा फळधारणेनंतरच फवारणी करा.",
            precautionsHi = "महत्वपूर्ण: मधुमक्खियों की सुरक्षा के लिए पूर्ण खिले बौर पर छिड़काव न करें। कली अवस्था या फल बनने के बाद ही छिड़काव करें।",
            ppeEn = "Gloves, respirator mask, goggles, wash hands & face thoroughly after spraying.",
            ppeMr = "हातमोजे, मास्क, चष्मा वापरा आणि फवारणीनंतर हात-तोंड साबणाने धुवा.",
            ppeHi = "दस्ताने, मास्क, चश्मा पहनें और छिड़काव के बाद हाथ-मुंह अच्छी तरह धोएं।"
        ),
        MangoPesticideProduct(
            id = "buprofezin_mealy",
            pestOrDiseaseEn = "Mango Mealy Bug / Scale",
            pestOrDiseaseMr = "पिठ्या ढेकूण (Mealy Bug)",
            pestOrDiseaseHi = "आम का मिलीबग",
            productName = "Buprofezin 25% SC",
            labelDosage = 1.5,
            dosageUnit = "ml/L",
            minSafeDosage = 1.0,
            maxSafeDosage = 2.0,
            precautionsEn = "Combine with 30 cm polythene tree trunk banding to stop crawlers ascending. Do not mix with strong alkaline sprays.",
            precautionsMr = "खोडाला ३० सेमी प्लास्टिक पट्टी बांधा जेणेकरून कीड वर चढणार नाही. क्षारीय द्रावणात मिसळू नका.",
            precautionsHi = "तना पर 30 सेमी पॉलिथीन पट्टी बांधें ताकि कीट ऊपर न चढ़ें। क्षारीय घोल में न मिलाएं।",
            ppeEn = "Waterproof gloves, respirator, goggles, full-length clothing.",
            ppeMr = "जलरोधक हातमोजे, मास्क, चष्मा व पूर्ण कपडे.",
            ppeHi = "दस्ताने, मास्क, चश्मा और पूरे कपड़े।"
        )
    )

    /**
     * Generates mango fertilizer plan strictly grounded in ICAR-CISH / MPKV Rahuri (Maharashtra) guidelines.
     * Standard MPKV/ICAR per-tree annual dose: 100g N : 50g P2O5 : 100g K2O per year of age up to 10 years,
     * plateauing at 1000g N : 500g P2O5 : 1000g K2O + 50-100 kg FYM per bearing tree per year.
     */
    fun calculateFertilizerPlan(
        orchardAgeYears: Long,
        variety: String,
        soilType: String,
        soilPh: Double?,
        orchardAreaAcres: Double,
        growthStage: String,
        soilTestStatus: String,
        language: AppLanguage
    ): FertilizerRecommendationOutput {
        val effectiveYear = orchardAgeYears.coerceIn(1L, 10L).toInt()
        var nPerTreeG = effectiveYear * 100.0
        var pPerTreeG = effectiveYear * 50.0
        var kPerTreeG = effectiveYear * 100.0
        val fymPerTreeKg = (effectiveYear * 5).coerceIn(10, 50)

        // Soil test adjustment (+/- 25% per ICAR Soil Test Crop Response practice)
        when {
            soilTestStatus.contains("Low", ignoreCase = true) -> {
                nPerTreeG *= 1.25
                pPerTreeG *= 1.25
                kPerTreeG *= 1.25
            }
            soilTestStatus.contains("High Nitrogen", ignoreCase = true) -> {
                nPerTreeG *= 0.75
                kPerTreeG *= 1.20
            }
        }

        // Stage split ratios (Post-harvest gets basal 50-100%, Fruit development gets balance N+K)
        val (nFactor, pFactor, kFactor) = when (growthStage) {
            "Post-harvest" -> Triple(0.50, 1.00, 0.50)
            "Vegetative growth" -> Triple(0.50, 0.50, 0.50)
            "Flowering" -> Triple(0.00, 0.00, 0.25) // Avoid heavy N at flowering to prevent vegetative flush!
            "Fruit setting" -> Triple(0.25, 0.00, 0.25)
            "Fruit development" -> Triple(0.25, 0.00, 0.50)
            else -> Triple(0.00, 0.00, 0.00) // Harvesting: withhold soil NPK
        }

        val stageN = (nPerTreeG * nFactor).roundToInt()
        val stageP = (pPerTreeG * pFactor).roundToInt()
        val stageK = (kPerTreeG * kFactor).roundToInt()

        // Convert pure nutrients to standard fertilizers: Urea (46% N), SSP (16% P2O5), MOP (60% K2O)
        val ureaTreeG = (stageN / 0.46).roundToInt()
        val sspTreeG = (stageP / 0.16).roundToInt()
        val mopTreeG = (stageK / 0.60).roundToInt()

        // Standard 10m x 10m Nashik spacing = ~40 trees/acre
        val approxTrees = (orchardAreaAcres * 40.0).roundToInt().coerceAtLeast(1)
        val ureaTotalKg = ((ureaTreeG * approxTrees) / 1000.0 * 10).roundToInt() / 10.0
        val sspTotalKg = ((sspTreeG * approxTrees) / 1000.0 * 10).roundToInt() / 10.0
        val mopTotalKg = ((mopTreeG * approxTrees) / 1000.0 * 10).roundToInt() / 10.0

        val phNote = when {
            soilPh == null -> ""
            soilPh < 5.5 -> " Acidic soil (pH $soilPh): add agricultural lime/dolomite per KVK test."
            soilPh > 7.8 -> " Alkaline soil (pH $soilPh): apply extra well-decomposed FYM/gypsum and chelated micronutrients."
            else -> " Soil pH ($soilPh) is in favorable range (5.5–7.5) for mango."
        }

        return when (language) {
            AppLanguage.MARATHI -> FertilizerRecommendationOutput(
                nutrientSummary = "झाडाचे वय: $orchardAgeYears वर्षे ($variety) | क्षेत्र: $orchardAreaAcres एकर (~$approxTrees झाडे @10x10 मी).\n" +
                    "वाढीच्या '$growthStage' अवस्थेसाठी प्रति झाड गरज: नत्र (N) ${stageN}g, स्फुरद (P2O5) ${stageP}g, पालाश (K2O) ${stageK}g.$phNote",
                fertilizerOptions = if (growthStage == "Harvesting") {
                    "काढणीच्या काळात जमिनीतून रासायनिक खते देणे बंद करा. फळांचा दर्जा टिकवण्यासाठी फक्त हलकी गरजेपुरती सिंचन व्यवस्था ठेवा."
                } else {
                    "• शेणखत (FYM): $fymPerTreeKg किलो/झाड (पावसाळ्याच्या सुरुवातीस)\n" +
                    "• युरिया (46% N): ${ureaTreeG}g/झाड (एकूण ~$ureaTotalKg किलो)\n" +
                    "• सिंगल सुपर फॉस्फेट (SSP 16%): ${sspTreeG}g/झाड (एकूण ~$sspTotalKg किलो)\n" +
                    "• म्युरेट ऑफ पोटॅश (MOP 60%): ${mopTreeG}g/झाड (एकूण ~$mopTotalKg किलो)\n" +
                    "• फळधारणा व मोहोर अवस्थेत: बोरॉन (0.1%) व झिंक सल्फेट (0.2%) फवारणी सल्ल्याने वापरता येते."
                },
                applicationTiming = when (growthStage) {
                    "Post-harvest" -> "जून–जुलै (पहिल्या चांगल्या पावसानंतर) मुख्य डोस द्या."
                    "Flowering" -> "मोहोर अवस्थेत जास्त नत्र टाळा; फक्त पालाश (SOP/MOP) व सूक्ष्मअन्नद्रव्ये मर्यादित ठेवा."
                    "Fruit setting", "Fruit development" -> "फळ वाटाणा/लिंबू आकाराचे झाल्यावर उर्वरित नत्र व पालाश दोन हप्त्यांत द्या."
                    "Harvesting" -> "काढणीच्या ३० दिवस आधी सर्व खते व सिंचन मर्यादित करा."
                    else -> "पावसाच्या ओलाव्यावर आधारित जुलै आणि सप्टेंबरमध्ये विभागून द्या."
                },
                applicationMethod = "झाडाच्या बुंध्यापासून १.५ ते २ मीटर अंतरावर गोल रिंग पद्धतीने किंवा १५ सेमी खोल चरात खत मातीत मिसळा व लगेच पाणी द्या ($soilType मातीसाठी योग्य).",
                precautions = "• मोहोर फुटण्यापूर्वी अतिरिक्त युरिया देऊ नका (नवीन पालवी येऊन मोहोर कमी होतो).\n" +
                    "• कोरड्या मातीत खत टाकू नका.\n" +
                    "• माती परीक्षणानुसार (KVK नाशिक) अंतिम मात्रा तपासा."
            )

            AppLanguage.HINDI -> FertilizerRecommendationOutput(
                nutrientSummary = "पेड़ की आयु: $orchardAgeYears वर्ष ($variety) | क्षेत्र: $orchardAreaAcres एकड़ (~$approxTrees पेड़ @10x10 मी).\n" +
                    "'$growthStage' अवस्था हेतु प्रति पेड़ आवश्यकता: नाइट्रोजन ${stageN}g, फॉस्फोरस ${stageP}g, पोटाश ${stageK}g.$phNote",
                fertilizerOptions = if (growthStage == "Harvesting") {
                    "तुड़ाई के समय मिट्टी में रासायनिक खाद देना बंद रखें ताकि फलों की गुणवत्ता और भंडारण क्षमता बनी रहे।"
                } else {
                    "• सड़ी गोबर की खाद (FYM): $fymPerTreeKg किग्रा/पेड़ (मानसून की शुरुआत में)\n" +
                    "• यूरिया (46% N): ${ureaTreeG}g/पेड़ (कुल ~$ureaTotalKg किग्रा)\n" +
                    "• एसएसपी (SSP 16%): ${sspTreeG}g/पेड़ (कुल ~$sspTotalKg किग्रा)\n" +
                    "• एमओपी (MOP 60%): ${mopTreeG}g/पेड़ (कुल ~$mopTotalKg किग्रा)\n" +
                    "• बौर/फल बनने पर: विशेषज्ञ सलाह से बोरॉन (0.1%) व जिंक सल्फेट का उपयोग करें।"
                },
                applicationTiming = when (growthStage) {
                    "Post-harvest" -> "जून–जुलाई (पहली अच्छी बारिश के बाद) मुख्य खाद दें।"
                    "Flowering" -> "बौर के समय अधिक यूरिया न दें; केवल संतुलित पोटाश/सूक्ष्म पोषक तत्व दें।"
                    "Fruit setting", "Fruit development" -> "फल मटर/नींबू आकार के होने पर शेष नाइट्रोजन और पोटाश दें।"
                    "Harvesting" -> "तुड़ाई से 30 दिन पहले उर्वरक बंद करें।"
                    else -> "जुलाई और सितंबर में नमी की स्थिति देखकर दो भागों में दें।"
                },
                applicationMethod = "तने से 1.5–2 मीटर दूर 15 सेमी गहरे रिंग बेसिन में खाद मिलाकर मिट्टी से ढकें और हल्की सिंचाई करें ($soilType मिट्टी के लिए उपयुक्त)।",
                precautions = "• बौर आने से ठीक पहले अधिक यूरिया न डालें।\n• सूखी मिट्टी में खाद न दें।\n• KVK नासिक की मिट्टी जांच रिपोर्ट से पुष्टि करें।"
            )

            AppLanguage.ENGLISH -> FertilizerRecommendationOutput(
                nutrientSummary = "Orchard Age: $orchardAgeYears yrs ($variety) | Area: $orchardAreaAcres acres (~$approxTrees trees at 10x10m).\n" +
                    "For '$growthStage' stage (ICAR/MPKV Rahuri schedule): N ${stageN}g, P2O5 ${stageP}g, K2O ${stageK}g per tree.$phNote",
                fertilizerOptions = if (growthStage == "Harvesting") {
                    "Withhold soil chemical fertilizers during harvesting to protect fruit sweetness, TSS, and shelf life."
                } else {
                    "• Well-decomposed FYM: $fymPerTreeKg kg/tree (basal monsoon dose)\n" +
                    "• Urea (46% N): ${ureaTreeG}g/tree (~$ureaTotalKg kg total)\n" +
                    "• Single Super Phosphate (16% P2O5): ${sspTreeG}g/tree (~$sspTotalKg kg total)\n" +
                    "• Muriate of Potash (60% K2O): ${mopTreeG}g/tree (~$mopTotalKg kg total)\n" +
                    "• Micronutrients (Flowering/Fruit-set): Foliar Solubor/Boron (0.1%) + ZnSO4 (0.2%) if deficiency appears."
                },
                applicationTiming = when (growthStage) {
                    "Post-harvest" -> "Apply basal dose in June–July after onset of monsoon rains."
                    "Flowering" -> "Avoid excess Nitrogen during flowering; focus only on Potash & Boron if deficient."
                    "Fruit setting", "Fruit development" -> "Apply split N & K2O at pea-to-marble fruit size with irrigation."
                    "Harvesting" -> "Stop fertilizer application 30 days prior to harvest."
                    else -> "Split across July and September while soil moisture is adequate."
                },
                applicationMethod = "Apply in a 15 cm deep circular ring trench 1.5–2.0 m away from the trunk under the drip line, mix into $soilType soil, and irrigate lightly.",
                precautions = "• Never apply heavy Nitrogen just before flowering (triggers vegetative flush instead of mohar).\n" +
                    "• Do not broadcast on dry soil.\n" +
                    "• Verify against your KVK Nashik soil test report before bulk application."
            )
        }
    }

    fun calculatePesticideDosage(
        product: MangoPesticideProduct,
        customDosage: Double,
        isTankMode: Boolean,
        inputQuantity: Double,
        language: AppLanguage
    ): PesticideCalculationOutput {
        // Standard mature Nashik mango orchard spray volume: 400 L water per acre
        val waterLiters = if (isTankMode) inputQuantity else inputQuantity * 400.0
        val totalPesticideRaw = customDosage * waterLiters

        val (finalAmount, finalUnit) = when {
            product.dosageUnit.startsWith("g") && totalPesticideRaw >= 1000.0 ->
                ((totalPesticideRaw / 1000.0) * 100).roundToInt() / 100.0 to "kg"
            product.dosageUnit.startsWith("g") ->
                (totalPesticideRaw * 10).roundToInt() / 10.0 to "g"
            product.dosageUnit.startsWith("ml") && totalPesticideRaw >= 1000.0 ->
                ((totalPesticideRaw / 1000.0) * 100).roundToInt() / 100.0 to "L"
            else ->
                (totalPesticideRaw * 10).roundToInt() / 10.0 to "ml"
        }

        val dosageWarning = if (customDosage < product.minSafeDosage || customDosage > product.maxSafeDosage) {
            when (language) {
                AppLanguage.MARATHI -> "चेतावणी: दिलेले प्रमाण (${customDosage} ${product.dosageUnit}) शिफारस केलेल्या लेबल मर्यादेबाहेर (${product.minSafeDosage}–${product.maxSafeDosage} ${product.dosageUnit}) आहे."
                AppLanguage.HINDI -> "चेतावनी: दर्ज की गई मात्रा (${customDosage} ${product.dosageUnit}) लेबल सीमा (${product.minSafeDosage}–${product.maxSafeDosage} ${product.dosageUnit}) से बाहर है।"
                AppLanguage.ENGLISH -> "Warning: Entered dosage (${customDosage} ${product.dosageUnit}) is outside the standard label range (${product.minSafeDosage}–${product.maxSafeDosage} ${product.dosageUnit})."
            }
        } else null

        val explanation = when (language) {
            AppLanguage.MARATHI -> if (isTankMode) {
                "$customDosage ${product.dosageUnit} × $waterLiters लिटर पाणी = $finalAmount $finalUnit ${product.productName}."
            } else {
                "$inputQuantity एकर × 400 लिटर/एकर = $waterLiters लिटर पाणी. $waterLiters लि × $customDosage ${product.dosageUnit} = $finalAmount $finalUnit."
            }
            AppLanguage.HINDI -> if (isTankMode) {
                "$customDosage ${product.dosageUnit} × $waterLiters लीटर पानी = $finalAmount $finalUnit ${product.productName}."
            } else {
                "$inputQuantity एकड़ × 400 लीटर/एकड़ = $waterLiters लीटर पानी। $waterLiters ली × $customDosage ${product.dosageUnit} = $finalAmount $finalUnit."
            }
            AppLanguage.ENGLISH -> if (isTankMode) {
                "$customDosage ${product.dosageUnit} × $waterLiters L tank water = $finalAmount $finalUnit of ${product.productName}."
            } else {
                "$inputQuantity acres × 400 L/acre standard mango spray volume = $waterLiters L water. $waterLiters L × $customDosage ${product.dosageUnit} = $finalAmount $finalUnit."
            }
        }

        return PesticideCalculationOutput(
            requiredPesticideAmount = finalAmount,
            requiredPesticideUnit = finalUnit,
            requiredWaterLiters = (waterLiters * 10).roundToInt() / 10.0,
            explanation = explanation,
            precautions = product.precautions(language),
            ppe = product.ppe(language),
            dosageWarning = dosageWarning
        )
    }

    fun evaluateMangoWeatherAlerts(
        weather: MangoWeatherData,
        language: AppLanguage
    ): List<MangoWeatherAlert> {
        val alerts = mutableListOf<MangoWeatherAlert>()

        // 1. High Humidity & Cool/Moderate Temp -> Powdery Mildew / Hopper
        if (weather.humidityPercent >= 70 && weather.currentTempC in 18.0..30.0) {
            alerts.add(
                when (language) {
                    AppLanguage.MARATHI -> MangoWeatherAlert(
                        "भुरी आणि तुडतुडे धोका",
                        "आर्द्रता ${weather.humidityPercent}% आणि तापमान ${weather.currentTempC}°C असल्याने मोहोरावर भुरी व तुडतुड्यांचा प्रादुर्भाव वाढू शकतो. बागेची नियमित पाहणी करा.",
                        isHighRisk = true
                    )
                    AppLanguage.HINDI -> MangoWeatherAlert(
                        "चूर्णिल आसिता व फुदका जोखिम",
                        "नमी ${weather.humidityPercent}% और तापमान ${weather.currentTempC}°C होने से बौर पर रोग व कीट बढ़ सकते हैं। नियमित निगरानी करें।",
                        isHighRisk = true
                    )
                    AppLanguage.ENGLISH -> MangoWeatherAlert(
                        "Powdery Mildew & Hopper Watch",
                        "Humidity is ${weather.humidityPercent}% at ${weather.currentTempC}°C—conditions that can favor Powdery Mildew on panicles and mango hoppers. Inspect orchards early.",
                        isHighRisk = true
                    )
                }
            )
        }

        // 2. Rain Probability >= 40% -> Anthracnose & Spray Wash-off
        if (weather.rainProbabilityPercent >= 40) {
            alerts.add(
                when (language) {
                    AppLanguage.MARATHI -> MangoWeatherAlert(
                        "पाऊस व करपा (Anthracnose) सूचना",
                        "पावसाची शक्यता ${weather.rainProbabilityPercent}% आहे. पावसापूर्वी फवारणी टाळा आणि पाणथळ जागी पाण्याचा निचरा करा.",
                        isHighRisk = true
                    )
                    AppLanguage.HINDI -> MangoWeatherAlert(
                        "बारिश व एंथ्रेक्नोज चेतावनी",
                        "बारिश की संभावना ${weather.rainProbabilityPercent}% है। बारिश से पहले छिड़काव टालें और जल निकासी की व्यवस्था रखें।",
                        isHighRisk = true
                    )
                    AppLanguage.ENGLISH -> MangoWeatherAlert(
                        "Rain & Anthracnose Advisory",
                        "Rain probability is ${weather.rainProbabilityPercent}%. Avoid foliar sprays before expected rain and monitor young leaves/fruits for Anthracnose.",
                        isHighRisk = true
                    )
                }
            )
        }

        // 3. High Wind > 20 km/h -> Spray drift / Fruit drop
        if (weather.windSpeedKmh >= 20.0) {
            alerts.add(
                when (language) {
                    AppLanguage.MARATHI -> MangoWeatherAlert(
                        "वेगवान वारा — फवारणी टाळा",
                        "वाऱ्याचा वेग ${weather.windSpeedKmh} km/h आहे. फवारणी वाया जाऊ शकते व लहान फळे गळू शकतात; आधार व हलके सिंचन ठेवा.",
                        isHighRisk = true
                    )
                    AppLanguage.HINDI -> MangoWeatherAlert(
                        "तेज हवा — छिड़काव टालें",
                        "हवा की गति ${weather.windSpeedKmh} km/h है। तेज हवा में छिड़काव न करें और छोटे फलों को गिरने से बचाने हेतु हल्की सिंचाई रखें।",
                        isHighRisk = true
                    )
                    AppLanguage.ENGLISH -> MangoWeatherAlert(
                        "High Wind Drift Alert",
                        "Wind speed is ${weather.windSpeedKmh} km/h. Postpone pesticide spraying to avoid drift and inspect young fruit-bearing branches.",
                        isHighRisk = true
                    )
                }
            )
        }

        // 4. High Heat > 35°C -> Fruit drop & Irrigation
        if (weather.currentTempC >= 35.0) {
            alerts.add(
                when (language) {
                    AppLanguage.MARATHI -> MangoWeatherAlert(
                        "उष्णतेचा ताण व फळगळ नियंत्रण",
                        "तापमान ${weather.currentTempC}°C आहे. फळवाढीच्या अवस्थेत ठिबक सिंचन व आच्छादन (Mulching) वापरून ओलावा टिकवा.",
                        isHighRisk = false
                    )
                    AppLanguage.HINDI -> MangoWeatherAlert(
                        "गर्मी का तनाव व फल झड़न प्रबंधन",
                        "तापमान ${weather.currentTempC}°C है। ड्रिप सिंचाई व मल्चिंग से जड़ों में नमी बनाए रखें और दोपहर में सल्फर छिड़काव से बचें।",
                        isHighRisk = false
                    )
                    AppLanguage.ENGLISH -> MangoWeatherAlert(
                        "Heat Stress & Irrigation Care",
                        "Temperature is ${weather.currentTempC}°C. Maintain steady drip irrigation and organic mulching around basins to reduce marble-stage fruit drop.",
                        isHighRisk = false
                    )
                }
            )
        }

        if (alerts.isEmpty()) {
            alerts.add(
                when (language) {
                    AppLanguage.MARATHI -> MangoWeatherAlert(
                        "अनुकूल आंबा बाग हवामान",
                        "सध्याचे हवामान (${weather.currentTempC}°C, आर्द्रता ${weather.humidityPercent}%) सामान्य बाग व्यवस्थापनासाठी अनुकूल आहे.",
                        isHighRisk = false
                    )
                    AppLanguage.HINDI -> MangoWeatherAlert(
                        "अनुकूल आम बाग मौसम",
                        "वर्तमान मौसम (${weather.currentTempC}°C, नमी ${weather.humidityPercent}%) सामान्य बाग प्रबंधन के लिए अनुकूल है।",
                        isHighRisk = false
                    )
                    AppLanguage.ENGLISH -> MangoWeatherAlert(
                        "Favorable Orchard Conditions",
                        "Current conditions (${weather.currentTempC}°C, ${weather.humidityPercent}% humidity) are generally favorable for routine mango orchard care.",
                        isHighRisk = false
                    )
                }
            )
        }

        return alerts
    }
}
